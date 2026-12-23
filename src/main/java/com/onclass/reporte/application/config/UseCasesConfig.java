package com.onclass.reporte.application.config;

import com.onclass.reporte.domain.api.ReporteServicePort;
import com.onclass.reporte.domain.spi.ReportePersistencePort;
import com.onclass.reporte.domain.usecase.ReporteUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UseCasesConfig {

    @Bean
    public ReporteServicePort reporteServicePort(ReportePersistencePort reportePersistencePort, Clock clock) {
        return new ReporteUseCase(reportePersistencePort, clock);
    }
}
