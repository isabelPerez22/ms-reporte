package com.onclass.reporte.infrastructure.adapters.persistence.adapter;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.domain.spi.ReportePersistencePort;
import com.onclass.reporte.infrastructure.adapters.persistence.repository.ReporteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReportePersistenceAdapter implements ReportePersistencePort {

    private final ReporteRepository reporteRepository;

    /**
     * Envuelve cualquier operación Mono del repositorio: los errores de acceso a datos
     * de Mongo se traducen a TechnicalException(DATABASE_ERROR).
     */
    <T> Mono<T> withDbErrorHandling(Mono<T> operation) {
        return operation.onErrorMap(DataAccessException.class, ReportePersistenceAdapter::toTechnicalException);
    }

    <T> Flux<T> withDbErrorHandling(Flux<T> operation) {
        return operation.onErrorMap(DataAccessException.class, ReportePersistenceAdapter::toTechnicalException);
    }

    private static TechnicalException toTechnicalException(DataAccessException ex) {
        return new TechnicalException(TechnicalMessage.DATABASE_ERROR, ex);
    }
}
