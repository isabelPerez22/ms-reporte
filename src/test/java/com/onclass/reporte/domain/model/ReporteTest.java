package com.onclass.reporte.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReporteTest {

    private static final Tecnologia JAVA = new Tecnologia(10L, "Java");
    private static final Tecnologia SQL = new Tecnologia(11L, "SQL");
    private static final Tecnologia PYTHON = new Tecnologia(12L, "Python");

    @Test
    void cantidades_sinTecnologiasRepetidas_cuentaTodas() {
        // Given
        Reporte reporte = crearReporte(List.of(
                new Capacidad(1L, "Backend", List.of(JAVA, SQL)),
                new Capacidad(2L, "Datos", List.of(PYTHON))));

        // When / Then
        assertThat(reporte.cantidadCapacidades()).isEqualTo(2);
        assertThat(reporte.cantidadTecnologias()).isEqualTo(3);
    }

    @Test
    void cantidadTecnologias_conUnaRepetidaEnVariasCapacidades_laCuentaUnaVez() {
        // Given
        Reporte reporte = crearReporte(List.of(
                new Capacidad(1L, "Backend", List.of(JAVA, SQL)),
                new Capacidad(2L, "Datos", List.of(PYTHON, SQL))));

        // When / Then
        assertThat(reporte.cantidadTecnologias()).isEqualTo(3);
    }

    @Test
    void cantidades_sinCapacidades_sonCero() {
        // Given
        Reporte reporte = crearReporte(null);

        // When / Then
        assertThat(reporte.cantidadCapacidades()).isZero();
        assertThat(reporte.cantidadTecnologias()).isZero();
    }

    private static Reporte crearReporte(List<Capacidad> capacidades) {
        return new Reporte(1L, "Bootcamp Java", "Backend con Spring", LocalDate.of(2027, 2, 1), 12, capacidades);
    }
}
