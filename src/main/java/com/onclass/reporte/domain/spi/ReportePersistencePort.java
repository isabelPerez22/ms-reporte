package com.onclass.reporte.domain.spi;

import com.onclass.reporte.domain.model.Reporte;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface ReportePersistencePort {

    /**
     * Crea o reemplaza los datos del bootcamp en una sola operación atómica.
     *
     * @param fechaRegistro se guarda solo si el reporte todavía no tiene una
     */
    Mono<Void> guardarDatos(Reporte reporte, Instant fechaRegistro);

    /** Guarda la cantidad solo si supera a la registrada; crea el reporte si no existe. */
    Mono<Void> guardarInscritos(Long bootcampId, int cantidadPersonas);
}
