package com.onclass.reporte.infrastructure.entrypoints.dto;

import com.onclass.reporte.domain.model.Reporte;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Datos del bootcamp para su reporte")
public record ReporteRequest(
        @Schema(description = "Nombre del bootcamp", example = "Bootcamp Java",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,
        @Schema(description = "Descripción del bootcamp", example = "Desarrollo backend con Spring",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String descripcion,
        @Schema(description = "Fecha de lanzamiento", example = "2027-02-01",
                requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate fechaLanzamiento,
        @Schema(description = "Duración en semanas", example = "12", minimum = "" + Reporte.MINIMO_SEMANAS,
                requiredMode = Schema.RequiredMode.REQUIRED)
        Integer duracionSemanas,
        @Schema(description = "Capacidades del bootcamp, al menos una", requiredMode = Schema.RequiredMode.REQUIRED)
        List<CapacidadRequest> capacidades) {
}
