package com.onclass.reporte.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalMessage {

    INVALID_REPORTE("REP-400", "Los datos del reporte son inválidos o incompletos", 400),
    REPORTE_NOT_FOUND("REP-404-1", "Reporte no encontrado", 404),
    SIN_INSCRIPCIONES("REP-404-2", "No hay bootcamps con inscripciones registradas", 404),
    DATABASE_ERROR("REP-503", "Error al acceder a la base de datos de reportes", 503),
    INTERNAL_ERROR("REP-500", "Error interno del servicio", 500);

    private final String code;
    private final String message;
    private final int httpStatus;
}
