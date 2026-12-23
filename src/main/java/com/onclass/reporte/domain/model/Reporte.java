package com.onclass.reporte.domain.model;

import java.time.LocalDate;
import java.util.List;

/** Datos de un bootcamp para sus métricas. Las cantidades se calculan a partir de sus capacidades. */
public record Reporte(Long bootcampId, String nombre, String descripcion, LocalDate fechaLanzamiento,
                      Integer duracionSemanas, List<Capacidad> capacidades) {

    public static final int MINIMO_SEMANAS = 1;

    public Reporte {
        // toList() copia sin rechazar nulos: un elemento nulo se reporta al validar, no al construir
        capacidades = capacidades == null ? List.of() : capacidades.stream().toList();
    }

    public int cantidadCapacidades() {
        return capacidades.size();
    }

    /** Una tecnología repetida en varias capacidades cuenta una sola vez. */
    public int cantidadTecnologias() {
        return (int) capacidades.stream()
                .flatMap(capacidad -> capacidad.tecnologias().stream())
                .map(Tecnologia::id)
                .distinct()
                .count();
    }
}
