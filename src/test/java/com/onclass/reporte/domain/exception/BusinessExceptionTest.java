package com.onclass.reporte.domain.exception;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class BusinessExceptionTest {

    @Test
    void shouldExposeTechnicalMessageAndUseItsMessage() {
        BusinessException ex = new BusinessException(TechnicalMessage.REPORTE_NOT_FOUND);

        assertSame(TechnicalMessage.REPORTE_NOT_FOUND, ex.getTechnicalMessage());
        assertEquals("Reporte no encontrado", ex.getMessage());
    }

    @Test
    void shouldPropagateThroughReactiveFlow() {
        StepVerifier.create(Mono.error(new BusinessException(TechnicalMessage.SIN_INSCRIPCIONES)))
                .expectErrorSatisfies(error -> {
                    BusinessException ex = (BusinessException) error;
                    assertEquals("REP-404-2", ex.getTechnicalMessage().getCode());
                    assertEquals(404, ex.getTechnicalMessage().getHttpStatus());
                    assertEquals("No hay bootcamps con inscripciones registradas", ex.getMessage());
                })
                .verify();
    }
}
