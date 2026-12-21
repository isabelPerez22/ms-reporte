package com.onclass.reporte.domain.exception;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class TechnicalExceptionTest {

    @Test
    void shouldExposeTechnicalMessageAndUseItsMessage() {
        TechnicalException ex = new TechnicalException(TechnicalMessage.DATABASE_ERROR);

        assertSame(TechnicalMessage.DATABASE_ERROR, ex.getTechnicalMessage());
        assertEquals("Error al acceder a la base de datos de reportes", ex.getMessage());
    }

    @Test
    void shouldKeepCauseWhenProvided() {
        RuntimeException cause = new RuntimeException("mongo down");
        TechnicalException ex = new TechnicalException(TechnicalMessage.DATABASE_ERROR, cause);

        assertSame(cause, ex.getCause());
        assertSame(TechnicalMessage.DATABASE_ERROR, ex.getTechnicalMessage());
    }

    @Test
    void shouldPropagateThroughReactiveFlow() {
        StepVerifier.create(Mono.error(new TechnicalException(TechnicalMessage.DATABASE_ERROR)))
                .expectErrorSatisfies(error -> {
                    TechnicalException ex = (TechnicalException) error;
                    assertEquals("REP-503", ex.getTechnicalMessage().getCode());
                    assertEquals(503, ex.getTechnicalMessage().getHttpStatus());
                })
                .verify();
    }
}
