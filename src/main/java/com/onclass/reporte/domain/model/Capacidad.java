package com.onclass.reporte.domain.model;

import java.util.List;

public record Capacidad(Long id, String nombre, List<Tecnologia> tecnologias) {

    public Capacidad {
        // toList() copia sin rechazar nulos: un elemento nulo se reporta al validar, no al construir
        tecnologias = tecnologias == null ? List.of() : tecnologias.stream().toList();
    }
}
