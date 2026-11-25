package com.aydsii.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Datos para registrar un nuevo punto de recolección")
public class PuntoRecoleccionRequestDTO {

    @NotNull(message = "El administrador es obligatorio")
    @Schema(description = "ID del administrador que realiza el alta", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer administradorId;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 45, message = "El nombre no puede superar los 100 caracteres")
    @Schema(description = "Nombre del punto de recolección", example = "Punto Limpio Plaza Central", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 45, message = "La dirección no puede superar los 150 caracteres")
    @Schema(description = "Dirección o ubicación del punto", example = "Av. San Martín 123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String direccion;
}
