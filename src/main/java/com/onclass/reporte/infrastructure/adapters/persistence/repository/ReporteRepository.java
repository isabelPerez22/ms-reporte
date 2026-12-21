package com.onclass.reporte.infrastructure.adapters.persistence.repository;

import com.onclass.reporte.infrastructure.adapters.persistence.document.ReporteDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ReporteRepository extends ReactiveMongoRepository<ReporteDocument, String> {
}
