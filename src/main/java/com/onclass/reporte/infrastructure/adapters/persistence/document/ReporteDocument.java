package com.onclass.reporte.infrastructure.adapters.persistence.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Document(collection = "reportes_bootcamp")
public record ReporteDocument(
        @Id Long bootcampId,
        String nombre,
        String descripcion,
        LocalDate fechaLanzamiento,
        Integer duracionSemanas,
        List<CapacidadDocument> capacidades,
        Integer cantidadCapacidades,
        Integer cantidadTecnologias,
        Integer cantidadPersonas,
        Instant fechaRegistro) {

    public static final String CANTIDAD_PERSONAS = "cantidadPersonas";
    public static final String FECHA_REGISTRO = "fechaRegistro";
}
