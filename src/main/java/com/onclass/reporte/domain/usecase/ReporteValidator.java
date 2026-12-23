package com.onclass.reporte.domain.usecase;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.BusinessException;
import com.onclass.reporte.domain.model.Capacidad;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.model.Tecnologia;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Predicate;

final class ReporteValidator {

    private ReporteValidator() {
    }

    static Mono<Reporte> validar(Reporte reporte) {
        return esValido(reporte)
                ? Mono.just(reporte)
                : Mono.error(new BusinessException(TechnicalMessage.INVALID_REPORTE));
    }

    static Mono<Integer> validarCantidadPersonas(Integer cantidadPersonas) {
        return cantidadPersonas != null && cantidadPersonas >= 0
                ? Mono.just(cantidadPersonas)
                : Mono.error(new BusinessException(TechnicalMessage.INVALID_CANTIDAD_PERSONAS));
    }

    private static boolean esValido(Reporte reporte) {
        return tieneTexto(reporte.nombre())
                && tieneTexto(reporte.descripcion())
                && reporte.fechaLanzamiento() != null
                && reporte.duracionSemanas() != null
                && reporte.duracionSemanas() >= Reporte.MINIMO_SEMANAS
                && todosValidos(reporte.capacidades(), ReporteValidator::esCapacidadValida);
    }

    private static boolean esCapacidadValida(Capacidad capacidad) {
        return capacidad != null
                && capacidad.id() != null
                && tieneTexto(capacidad.nombre())
                && todosValidos(capacidad.tecnologias(), ReporteValidator::esTecnologiaValida);
    }

    private static boolean esTecnologiaValida(Tecnologia tecnologia) {
        return tecnologia != null && tecnologia.id() != null && tieneTexto(tecnologia.nombre());
    }

    private static <T> boolean todosValidos(List<T> elementos, Predicate<T> esValido) {
        return !elementos.isEmpty() && elementos.stream().allMatch(esValido);
    }

    private static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
