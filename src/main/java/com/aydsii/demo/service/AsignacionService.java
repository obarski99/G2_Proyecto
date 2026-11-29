package com.aydsii.demo.service;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aydsii.demo.dto.AccionAsignacion;
import com.aydsii.demo.dto.AsignacionRequestDTO;
import com.aydsii.demo.dto.AsignacionResponseDTO;
import com.aydsii.demo.exception.AccesoDenegadoException;
import com.aydsii.demo.exception.AsignacionInvalidaException;
import com.aydsii.demo.exception.RecursoNoEncontradoException;
import com.aydsii.demo.model.Asignacion;
import com.aydsii.demo.model.PuntoRecoleccion;
import com.aydsii.demo.model.Usuario;
import com.aydsii.demo.repository.AsignacionRepository;
import com.aydsii.demo.repository.PuntoRecoleccionRepository;
import com.aydsii.demo.repository.UsuarioRepository;
import com.aydsii.demo.util.ReglasUsuario;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AsignacionService {

        private static final Logger log = LoggerFactory.getLogger(AsignacionService.class);

        private final AsignacionRepository asignacionRepository;
        private final UsuarioRepository usuarioRepository;
        private final PuntoRecoleccionRepository puntoRecoleccionRepository;

        private final ReglasUsuario reglasUsuario = ReglasUsuario.getInstance();

        @Transactional
        public AsignacionResponseDTO gestionarAsignacion(AsignacionRequestDTO dto) {

                log.info("Gestionando asignación: accion={}, recolectorId={}, puntoId={}",
                                dto.getAccion(), dto.getRecolectorId(), dto.getPuntoRecoleccionId());

                // Solo un administrador activo puede gestionar asignaciones
                Usuario admin = usuarioRepository.findById(dto.getAdministradorId())
                                .orElseThrow(() -> {
                                        log.warn("Administrador inexistente: id={}", dto.getAdministradorId());
                                        return new AccesoDenegadoException("Usuario no autorizado");
                                });
                if (!reglasUsuario.puedeRealizar(admin, ReglasUsuario.Accion.GESTIONAR_ASIGNACION)) {
                        log.warn("Usuario sin permisos para gestionar asignaciones: id={}", dto.getAdministradorId());
                        throw new AccesoDenegadoException(
                                        "Solo un administrador habilitado puede gestionar asignaciones");
                }

                // Solo se le puede asignar un punto a un recolector
                Usuario recolector = usuarioRepository.findById(dto.getRecolectorId())
                                .filter(r -> reglasUsuario.puedeRealizar(r, ReglasUsuario.Accion.REGISTRAR_RECOLECCION))
                                .orElseThrow(() -> {
                                        log.warn("Recolector inexistente o inhabilitado: id={}", dto.getRecolectorId());
                                        return new RecursoNoEncontradoException(
                                                        "El recolector no existe o no se encuentra habilitado");
                                });

                // Solo se realizan acciones a puntos existentes y activos
                PuntoRecoleccion punto = puntoRecoleccionRepository.findById(dto.getPuntoRecoleccionId())
                                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                                .orElseThrow(() -> {
                                        log.warn("Punto de recolección inexistente o inactivo: id={}",
                                                        dto.getPuntoRecoleccionId());
                                        return new RecursoNoEncontradoException(
                                                        "El punto de recolección no existe o no se encuentra habilitado");
                                });

                // Buscamos una asignación existente que colisione con la nueva asignación
                Optional<Asignacion> existente = asignacionRepository
                                .buscarVigente(recolector.getIdUsuario(), punto.getIdPuntoRecoleccion());

                LocalDate hoy = LocalDate.now();

                // No se pueden repetir asignaciones
                if (dto.getAccion() == AccionAsignacion.ASIGNAR) {
                        if (existente.isPresent()) {
                                log.warn("Asignación ya existente: recolectorId={}, puntoId={}",
                                                recolector.getIdUsuario(), punto.getIdPuntoRecoleccion());
                                throw new AsignacionInvalidaException(
                                                "El recolector ya tiene asignado ese punto de recolección");
                        }
                        Asignacion nueva = new Asignacion();
                        nueva.setUsuario(recolector);
                        nueva.setPuntoRecoleccion(punto);
                        nueva.setFechaDesde(hoy);
                        asignacionRepository.save(nueva);
                } else {
                        Asignacion asignacion = existente.orElseThrow(() -> {
                                log.warn("Asignación inexistente: recolectorId={}, puntoId={}",
                                                recolector.getIdUsuario(), punto.getIdPuntoRecoleccion());
                                return new AsignacionInvalidaException(
                                                "El recolector no tiene asignado ese punto de recolección");
                        });
                        asignacion.setFechaHasta(hoy);
                        asignacionRepository.save(asignacion);
                }

                log.info("Asignación {} realizada correctamente: recolectorId={}, puntoId={}",
                                dto.getAccion(), recolector.getIdUsuario(), punto.getIdPuntoRecoleccion());

                return AsignacionResponseDTO.builder()
                                .recolectorId(recolector.getIdUsuario())
                                .puntoRecoleccionId(punto.getIdPuntoRecoleccion())
                                .accion(dto.getAccion())
                                .fecha(hoy)
                                .build();
        }
}