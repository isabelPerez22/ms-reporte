package com.onclass.reporte.infrastructure.adapters.persistence.adapter;

import com.mongodb.client.result.UpdateResult;
import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.infrastructure.adapters.persistence.document.ReporteDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.mapper.ReporteDocumentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/** Errores difíciles de provocar con una base real; el resto se prueba en ReporteRouterIntegrationTest. */
@ExtendWith(MockitoExtension.class)
class ReportePersistenceAdapterTest {

    private static final DataAccessException CLAVE_DUPLICADA = new DuplicateKeyException("E11000");

    @Mock
    private ReactiveMongoTemplate mongoTemplate;

    private final AtomicInteger intentos = new AtomicInteger();
    private ReportePersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ReportePersistenceAdapter(mongoTemplate, new ReporteDocumentMapper());
    }

    @Test
    void guardar_siChocaUnaVezPorClaveDuplicada_reintentaYTermina() {
        // Given
        fallarLosPrimeros(1, CLAVE_DUPLICADA);

        // When
        StepVerifier.create(adapter.guardarInscritos(1L, 5)).verifyComplete();

        // Then
        assertThat(intentos).hasValue(2);
    }

    @Test
    void guardar_siVuelveAChocar_noReintentaMasYFalla() {
        // Given
        fallarLosPrimeros(2, CLAVE_DUPLICADA);

        // When / Then
        verificarErrorDeBaseDeDatos(CLAVE_DUPLICADA);
        assertThat(intentos).hasValue(2);
    }

    @Test
    void guardar_conOtroError_noReintenta() {
        // Given
        DataAccessException sinConexion = new DataAccessResourceFailureException("sin conexión");
        fallarLosPrimeros(1, sinConexion);

        // When / Then
        verificarErrorDeBaseDeDatos(sinConexion);
        assertThat(intentos).hasValue(1);
    }

    private void fallarLosPrimeros(int fallos, DataAccessException error) {
        when(mongoTemplate.upsert(any(Query.class), any(UpdateDefinition.class), eq(ReporteDocument.class)))
                .thenReturn(Mono.defer(() -> intentos.incrementAndGet() <= fallos
                        ? Mono.error(error)
                        : Mono.just(UpdateResult.acknowledged(1, 1L, null))));
    }

    private void verificarErrorDeBaseDeDatos(DataAccessException causa) {
        StepVerifier.create(adapter.guardarInscritos(1L, 5))
                .expectErrorSatisfies(error -> assertThat(error)
                        .hasCause(causa)
                        .isInstanceOfSatisfying(TechnicalException.class, fallo ->
                                assertThat(fallo.getTechnicalMessage()).isEqualTo(TechnicalMessage.DATABASE_ERROR)))
                .verify();
    }
}
