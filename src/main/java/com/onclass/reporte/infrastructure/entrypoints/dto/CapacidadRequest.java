package com.onclass.reporte.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Capacidad del bootcamp, con al menos una tecnología")
public record CapacidadRequest(
        @Schema(description = "Id de la capacidad", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "Nombre de la capacidad", example = "Backend", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,
        @Schema(description = "Tecnologías de la capacidad", requiredMode = Schema.RequiredMode.REQUIRED)
        List<TecnologiaRequest> tecnologias) {
}
