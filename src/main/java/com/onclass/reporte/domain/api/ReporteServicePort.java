package com.onclass.reporte.domain.api;

import com.onclass.reporte.domain.model.Reporte;
import reactor.core.publisher.Mono;

public interface ReporteServicePort {

    Mono<Void> registrarReporte(Reporte reporte);

    Mono<Void> registrarInscritos(Long bootcampId, Integer cantidadPersonas);
}
