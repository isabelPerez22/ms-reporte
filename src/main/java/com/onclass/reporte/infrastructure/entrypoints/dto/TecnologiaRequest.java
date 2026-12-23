package com.onclass.reporte.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tecnología de una capacidad")
public record TecnologiaRequest(
        @Schema(description = "Id de la tecnología", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,
        @Schema(description = "Nombre de la tecnología", example = "Java", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre) {
}
