package com.onclass.reporte.infrastructure.adapters.persistence.document;

import java.util.List;

public record CapacidadDocument(Long id, String nombre, List<TecnologiaDocument> tecnologias) {
}
