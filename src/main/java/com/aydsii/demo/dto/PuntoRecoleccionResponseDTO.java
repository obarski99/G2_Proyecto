package com.aydsii.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Datos del punto de recolección registrado")
public class PuntoRecoleccionResponseDTO {

    @Schema(description = "ID del punto registrado", example = "7")
    private Integer idPuntoRecoleccion;

    @Schema(description = "Nombre del punto", example = "Punto Limpio Plaza Central")
    private String nombre;

    @Schema(description = "Dirección del punto", example = "Av. San Martín 123")
    private String direccion;

    @Schema(description = "Estado del punto", example = "true")
    private Boolean activo;
}
