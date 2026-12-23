package com.onclass.reporte.infrastructure.adapters.persistence.adapter;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.spi.ReportePersistencePort;
import com.onclass.reporte.infrastructure.adapters.persistence.document.ReporteDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.mapper.ReporteDocumentMapper;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationUpdate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ReportePersistenceAdapter implements ReportePersistencePort {

    private static final String ID = "_id";
    private static final Set<String> CAMPOS_NO_ACTUALIZABLES = Set.of(ID, "_class");
    /** Campos que solo se escriben si el reporte aún no los tiene. */
    private static final Set<String> CAMPOS_INICIALES =
            Set.of(ReporteDocument.CANTIDAD_PERSONAS, ReporteDocument.FECHA_REGISTRO);

    private final ReactiveMongoTemplate mongoTemplate;
    private final ReporteDocumentMapper reporteDocumentMapper;

    @Override
    public Mono<Void> guardarDatos(Reporte reporte, Instant fechaRegistro) {
        return Mono.fromSupplier(() -> crearActualizacion(reporteDocumentMapper.toDocument(reporte, fechaRegistro)))
                .flatMap(actualizacion -> upsert(reporte.bootcampId(), actualizacion));
    }

    @Override
    public Mono<Void> guardarInscritos(Long bootcampId, int cantidadPersonas) {
        return upsert(bootcampId, new Update().max(ReporteDocument.CANTIDAD_PERSONAS, cantidadPersonas));
    }

    // $setOnInsert no sirve para los campos iniciales: el PUT de inscritos pudo haber creado antes el documento.
    private AggregationUpdate crearActualizacion(ReporteDocument reporte) {
        Document valores = new Document();
        mongoTemplate.getConverter().write(reporte, valores);
        valores.keySet().removeAll(CAMPOS_NO_ACTUALIZABLES);
        valores.replaceAll(ReportePersistenceAdapter::crearExpresion);
        return AggregationUpdate.from(List.of(Aggregation.stage(new Document("$set", valores))));
    }

    // $literal evita que un texto que empiece por "$" se interprete como el nombre de un campo.
    private static Document crearExpresion(String campo, Object valor) {
        Document literal = new Document("$literal", valor);
        return CAMPOS_INICIALES.contains(campo)
                ? new Document("$ifNull", List.of("$" + campo, literal))
                : literal;
    }

    // Dos upsert simultáneos pueden intentar insertar el mismo _id: al reintentar, el documento ya existe.
    private Mono<Void> upsert(Long bootcampId, UpdateDefinition actualizacion) {
        return mongoTemplate.upsert(Query.query(Criteria.where(ID).is(bootcampId)), actualizacion, ReporteDocument.class)
                .retryWhen(Retry.max(1)
                        .filter(DuplicateKeyException.class::isInstance)
                        .onRetryExhaustedThrow((reintento, senal) -> senal.failure()))
                .onErrorMap(DataAccessException.class,
                        error -> new TechnicalException(TechnicalMessage.DATABASE_ERROR, error))
                .then();
    }
}
