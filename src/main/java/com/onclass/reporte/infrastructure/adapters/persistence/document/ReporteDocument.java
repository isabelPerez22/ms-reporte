package com.onclass.reporte.infrastructure.adapters.persistence.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "reportes")
public class ReporteDocument {

    @Id
    private String id;
}
