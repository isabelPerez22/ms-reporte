package com.onclass.reporte.infrastructure.entrypoints.mapper;

import com.onclass.reporte.domain.model.Capacidad;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.model.Tecnologia;
import com.onclass.reporte.infrastructure.entrypoints.dto.CapacidadRequest;
import com.onclass.reporte.infrastructure.entrypoints.dto.ReporteRequest;
import com.onclass.reporte.infrastructure.entrypoints.dto.TecnologiaRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class ReporteDtoMapper {

    public Reporte toModel(Long bootcampId, ReporteRequest request) {
        return new Reporte(bootcampId, request.nombre(), request.descripcion(), request.fechaLanzamiento(),
                request.duracionSemanas(), convertir(request.capacidades(), ReporteDtoMapper::toModel));
    }

    private static Capacidad toModel(CapacidadRequest request) {
        return new Capacidad(request.id(), request.nombre(),
                convertir(request.tecnologias(), ReporteDtoMapper::toModel));
    }

    private static Tecnologia toModel(TecnologiaRequest request) {
        return new Tecnologia(request.id(), request.nombre());
    }

    /** Conserva los nulos recibidos para que el dominio los rechace. */
    private static <T, R> List<R> convertir(List<T> elementos, Function<T, R> conversion) {
        return elementos == null ? null : elementos.stream()
                .map(elemento -> elemento == null ? null : conversion.apply(elemento))
                .toList();
    }
}
