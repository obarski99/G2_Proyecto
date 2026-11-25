package com.aydsii.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aydsii.demo.dto.PuntoRecoleccionRequestDTO;
import com.aydsii.demo.dto.PuntoRecoleccionResponseDTO;
import com.aydsii.demo.service.PuntoRecoleccionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/puntos-recoleccion")
@RequiredArgsConstructor
@Tag(name = "Puntos de recolección", description = "Alta de puntos de recolección")
public class PuntoRecoleccionController {

    private final PuntoRecoleccionService puntoRecoleccionService;

    @PostMapping
    @Operation(
        summary = "Registrar un punto de recolección",
        description = "Da de alta un nuevo punto de recolección en estado activo, para poder asignarlo luego a un recolector. "
                + "Solo puede ser ejecutado por un administrador habilitado."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201", 
            description = "Punto de recolección registrado correctamente"
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Datos incompletos o inválidos"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "El usuario no es un administrador habilitado"
        ),
        @ApiResponse(
            responseCode = "409", 
            description = "Ya existe un punto con el mismo nombre o dirección"
        ),
        @ApiResponse(
            responseCode = "500", 
            description = "Error al registrar el punto de recolección"
        )
    })
    public ResponseEntity<com.aydsii.demo.dto.ApiResponse<PuntoRecoleccionResponseDTO>> registrarPunto(
            @Valid @RequestBody PuntoRecoleccionRequestDTO request) {

        PuntoRecoleccionResponseDTO resultado = puntoRecoleccionService.registrarPunto(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                com.aydsii.demo.dto.ApiResponse.success(201, "Punto de recolección registrado correctamente", resultado));
    }
}