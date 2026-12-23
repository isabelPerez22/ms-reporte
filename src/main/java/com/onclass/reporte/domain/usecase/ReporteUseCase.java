package com.onclass.reporte.domain.usecase;

import com.onclass.reporte.domain.api.ReporteServicePort;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.spi.ReportePersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.Clock;

@RequiredArgsConstructor
public class ReporteUseCase implements ReporteServicePort {

    private final ReportePersistencePort reportePersistencePort;
    private final Clock clock;

    @Override
    public Mono<Void> registrarReporte(Reporte reporte) {
        return ReporteValidator.validar(reporte)
                .flatMap(valido -> reportePersistencePort.guardarDatos(valido, clock.instant()));
    }

    @Override
    public Mono<Void> registrarInscritos(Long bootcampId, Integer cantidadPersonas) {
        return ReporteValidator.validarCantidadPersonas(cantidadPersonas)
                .flatMap(cantidad -> reportePersistencePort.guardarInscritos(bootcampId, cantidad));
    }
}
