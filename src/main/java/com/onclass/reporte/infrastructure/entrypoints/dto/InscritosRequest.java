package com.onclass.reporte.infrastructure.entrypoints.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Cantidad de personas inscritas en el bootcamp")
public record InscritosRequest(
        @Schema(description = "Total de personas inscritas", example = "25", minimum = "0",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Integer cantidadPersonas) {
}
