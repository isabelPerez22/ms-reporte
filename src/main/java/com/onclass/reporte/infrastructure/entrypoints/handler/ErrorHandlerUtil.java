package com.onclass.reporte.infrastructure.entrypoints.handler;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.BusinessException;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.infrastructure.entrypoints.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Component
public class ErrorHandlerUtil {

    public Mono<ServerResponse> handle(Throwable error) {
        if (error instanceof BusinessException ex) {
            log.warn("Error de negocio [{}]: {}", ex.getTechnicalMessage().getCode(), ex.getMessage());
            return buildResponse(ex.getTechnicalMessage());
        }
        if (error instanceof TechnicalException ex) {
            log.error("Error técnico [{}]: {}", ex.getTechnicalMessage().getCode(), ex.getMessage(), ex);
            return buildResponse(ex.getTechnicalMessage());
        }
        if (error instanceof ServerWebInputException || error instanceof UnsupportedMediaTypeStatusException) {
            log.warn("Solicitud con cuerpo ilegible: {}", error.getClass().getSimpleName());
            return buildResponse(TechnicalMessage.INVALID_REPORTE);
        }
        log.error("Error inesperado", error);
        return buildResponse(TechnicalMessage.INTERNAL_ERROR);
    }

    private Mono<ServerResponse> buildResponse(TechnicalMessage technicalMessage) {
        return ServerResponse.status(technicalMessage.getHttpStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new ErrorResponse(
                        technicalMessage.getCode(),
                        technicalMessage.getMessage(),
                        Instant.now()));
    }
}
