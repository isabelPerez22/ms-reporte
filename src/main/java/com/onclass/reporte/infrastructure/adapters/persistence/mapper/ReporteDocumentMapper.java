package com.onclass.reporte.infrastructure.adapters.persistence.mapper;

import com.onclass.reporte.domain.model.Capacidad;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.model.Tecnologia;
import com.onclass.reporte.infrastructure.adapters.persistence.document.CapacidadDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.document.ReporteDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.document.TecnologiaDocument;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ReporteDocumentMapper {

    private static final int SIN_INSCRITOS = 0;

    /** Documento de un reporte nuevo, todavía sin personas inscritas. */
    public ReporteDocument toDocument(Reporte reporte, Instant fechaRegistro) {
        return new ReporteDocument(
                reporte.bootcampId(),
                reporte.nombre(),
                reporte.descripcion(),
                reporte.fechaLanzamiento(),
                reporte.duracionSemanas(),
                reporte.capacidades().stream().map(ReporteDocumentMapper::toDocument).toList(),
                reporte.cantidadCapacidades(),
                reporte.cantidadTecnologias(),
                SIN_INSCRITOS,
                fechaRegistro);
    }

    private static CapacidadDocument toDocument(Capacidad capacidad) {
        return new CapacidadDocument(capacidad.id(), capacidad.nombre(),
                capacidad.tecnologias().stream().map(ReporteDocumentMapper::toDocument).toList());
    }

    private static TecnologiaDocument toDocument(Tecnologia tecnologia) {
        return new TecnologiaDocument(tecnologia.id(), tecnologia.nombre());
    }
}
