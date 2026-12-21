package com.onclass.reporte.infrastructure.entrypoints.handler;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.BusinessException;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.infrastructure.entrypoints.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ErrorHandlerUtilTest {

    private final ErrorHandlerUtil errorHandlerUtil = new ErrorHandlerUtil();

    @Test
    void shouldMapBusinessExceptionToItsStatusAndCode() {
        StepVerifier.create(errorHandlerUtil.handle(new BusinessException(TechnicalMessage.REPORTE_NOT_FOUND)))
                .assertNext(response -> assertErrorResponse(response, TechnicalMessage.REPORTE_NOT_FOUND))
                .verifyComplete();
    }

    @Test
    void shouldMapTechnicalExceptionToItsStatusAndCode() {
        StepVerifier.create(errorHandlerUtil.handle(new TechnicalException(TechnicalMessage.DATABASE_ERROR)))
                .assertNext(response -> assertErrorResponse(response, TechnicalMessage.DATABASE_ERROR))
                .verifyComplete();
    }

    @Test
    void shouldMapUnknownExceptionToInternalError() {
        StepVerifier.create(errorHandlerUtil.handle(new IllegalStateException("boom")))
                .assertNext(response -> assertErrorResponse(response, TechnicalMessage.INTERNAL_ERROR))
                .verifyComplete();
    }

    private static void assertErrorResponse(ServerResponse response, TechnicalMessage expected) {
        assertEquals(expected.getHttpStatus(), response.statusCode().value());
        assertEquals(MediaType.APPLICATION_JSON, response.headers().getContentType());

        EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
        ErrorResponse body = assertInstanceOf(ErrorResponse.class, entityResponse.entity());
        assertEquals(expected.getCode(), body.code());
        assertEquals(expected.getMessage(), body.message());
        assertNotNull(body.timestamp());
    }
}
