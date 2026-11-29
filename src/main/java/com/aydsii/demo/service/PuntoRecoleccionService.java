package com.aydsii.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aydsii.demo.dto.PuntoRecoleccionRequestDTO;
import com.aydsii.demo.dto.PuntoRecoleccionResponseDTO;
import com.aydsii.demo.exception.AccesoDenegadoException;
import com.aydsii.demo.exception.PuntoDuplicadoException;
import com.aydsii.demo.model.PuntoRecoleccion;
import com.aydsii.demo.model.Usuario;
import com.aydsii.demo.repository.PuntoRecoleccionRepository;
import com.aydsii.demo.repository.UsuarioRepository;
import com.aydsii.demo.util.ReglasUsuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PuntoRecoleccionService {

    private static final Logger log = LoggerFactory.getLogger(PuntoRecoleccionService.class);
    private final ReglasUsuario reglasUsuario = ReglasUsuario.getInstance();

    private final PuntoRecoleccionRepository puntoRecoleccionRepository;
    private final UsuarioRepository usuarioRepository;


    @Transactional
    public PuntoRecoleccionResponseDTO registrarPunto(PuntoRecoleccionRequestDTO dto) {

        log.info("Registrando punto de recolección: nombre={}, direccion={}",
                dto.getNombre(), dto.getDireccion());

        // Solo un administrador habilitado puede registrar puntos
        Usuario admin = usuarioRepository.findById(dto.getAdministradorId())
                .orElseThrow(() -> new AccesoDenegadoException("Usuario no autorizado"));
        if (!reglasUsuario.puedeRealizar(admin, ReglasUsuario.Accion.REGISTRAR_PUNTO)) {
            throw new AccesoDenegadoException("Solo un administrador habilitado puede registrar puntos de recolección");
        }

        // Nombre y dirección no deben estar repetidos
        String nombre = dto.getNombre().trim();
        String direccion = dto.getDireccion().trim();

        if (puntoRecoleccionRepository.existsByNombreIgnoreCase(nombre)) {
            throw new PuntoDuplicadoException("Ya existe un punto de recolección con ese nombre");
        }
        if (puntoRecoleccionRepository.existsByDireccionIgnoreCase(direccion)) {
            throw new PuntoDuplicadoException("Ya existe un punto de recolección en esa dirección");
        }

        // Creamos el punto y lo guardamos
        PuntoRecoleccion punto = new PuntoRecoleccion();
        punto.setNombre(nombre);
        punto.setDireccion(direccion);
        punto.setActivo(true);
        PuntoRecoleccion guardado = puntoRecoleccionRepository.save(punto);

        log.info("Punto de recolección registrado: id={}", guardado.getIdPuntoRecoleccion());

        // Retornamos el DTO de respuesta
        return PuntoRecoleccionResponseDTO.builder()
                .idPuntoRecoleccion(guardado.getIdPuntoRecoleccion())
                .nombre(guardado.getNombre())
                .direccion(guardado.getDireccion())
                .activo(guardado.getActivo())
                .build();
    }
}