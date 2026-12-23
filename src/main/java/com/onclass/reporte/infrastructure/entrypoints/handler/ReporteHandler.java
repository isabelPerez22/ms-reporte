package com.onclass.reporte.infrastructure.entrypoints.handler;

import com.onclass.reporte.domain.api.ReporteServicePort;
import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.BusinessException;
import com.onclass.reporte.infrastructure.entrypoints.dto.InscritosRequest;
import com.onclass.reporte.infrastructure.entrypoints.dto.ReporteRequest;
import com.onclass.reporte.infrastructure.entrypoints.mapper.ReporteDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReporteHandler {

    public static final String VARIABLE_BOOTCAMP_ID = "bootcampId";

    private final ReporteServicePort reporteServicePort;
    private final ReporteDtoMapper reporteDtoMapper;
    private final ErrorHandlerUtil errorHandlerUtil;

    public Mono<ServerResponse> registrarReporte(ServerRequest request) {
        return leerBootcampId(request)
                .flatMap(bootcampId -> leerCuerpo(request, ReporteRequest.class)
                        .map(cuerpo -> reporteDtoMapper.toModel(bootcampId, cuerpo)))
                .flatMap(reporteServicePort::registrarReporte)
                .then(ServerResponse.noContent().build())
                .onErrorResume(errorHandlerUtil::handle);
    }

    public Mono<ServerResponse> registrarInscritos(ServerRequest request) {
        return leerBootcampId(request)
                .flatMap(bootcampId -> leerCuerpo(request, InscritosRequest.class)
                        .flatMap(cuerpo -> reporteServicePort.registrarInscritos(bootcampId, cuerpo.cantidadPersonas())))
                .then(ServerResponse.noContent().build())
                .onErrorResume(errorHandlerUtil::handle);
    }

    private static Mono<Long> leerBootcampId(ServerRequest request) {
        return Mono.fromSupplier(() -> Long.valueOf(request.pathVariable(VARIABLE_BOOTCAMP_ID)))
                .onErrorMap(NumberFormatException.class,
                        error -> new BusinessException(TechnicalMessage.INVALID_BOOTCAMP_ID));
    }

    private static <T> Mono<T> leerCuerpo(ServerRequest request, Class<T> tipo) {
        return request.bodyToMono(tipo)
                .switchIfEmpty(Mono.error(() -> new BusinessException(TechnicalMessage.INVALID_REPORTE)));
    }
}
