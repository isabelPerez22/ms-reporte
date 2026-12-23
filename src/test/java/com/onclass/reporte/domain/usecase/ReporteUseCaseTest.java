package com.onclass.reporte.domain.usecase;

import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.domain.exception.BusinessException;
import com.onclass.reporte.domain.exception.TechnicalException;
import com.onclass.reporte.domain.model.Capacidad;
import com.onclass.reporte.domain.model.Reporte;
import com.onclass.reporte.domain.model.Tecnologia;
import com.onclass.reporte.domain.spi.ReportePersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteUseCaseTest {

    private static final Long BOOTCAMP_ID = 1L;
    private static final Instant AHORA = Instant.parse("2027-01-11T02:30:15.987Z");
    private static final LocalDate LANZAMIENTO = LocalDate.of(2027, 2, 1);
    private static final Tecnologia JAVA = new Tecnologia(10L, "Java");
    private static final List<Capacidad> CAPACIDADES = List.of(new Capacidad(1L, "Backend", List.of(JAVA)));

    @Mock
    private ReportePersistencePort reportePersistencePort;

    private ReporteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ReporteUseCase(reportePersistencePort, Clock.fixed(AHORA, ZoneOffset.UTC));
    }

    @Test
    void registrarReporte_conDatosValidos_guardaConLaFechaDelReloj() {
        // Given
        Reporte reporte = crear("Java", "Backend", LANZAMIENTO, 12, CAPACIDADES);
        when(reportePersistencePort.guardarDatos(reporte, AHORA)).thenReturn(Mono.empty());

        // When
        StepVerifier.create(useCase.registrarReporte(reporte)).verifyComplete();

        // Then
        verify(reportePersistencePort).guardarDatos(reporte, AHORA);
    }

    @ParameterizedTest
    @MethodSource("reportesInvalidos")
    void registrarReporte_conDatosInvalidos_fallaSinGuardar(Reporte reporte) {
        // When / Then
        verificarRechazo(useCase.registrarReporte(reporte), TechnicalMessage.INVALID_REPORTE);
    }

    @Test
    void registrarReporte_siFallaLaPersistencia_propagaElError() {
        // Given
        Reporte reporte = crear("Java", "Backend", LANZAMIENTO, 12, CAPACIDADES);
        when(reportePersistencePort.guardarDatos(reporte, AHORA))
                .thenReturn(Mono.error(new TechnicalException(TechnicalMessage.DATABASE_ERROR)));

        // When / Then
        StepVerifier.create(useCase.registrarReporte(reporte)).verifyError(TechnicalException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 25})
    void registrarInscritos_conCantidadValida_laGuarda(int cantidad) {
        // Given
        when(reportePersistencePort.guardarInscritos(BOOTCAMP_ID, cantidad)).thenReturn(Mono.empty());

        // When
        StepVerifier.create(useCase.registrarInscritos(BOOTCAMP_ID, cantidad)).verifyComplete();

        // Then
        verify(reportePersistencePort).guardarInscritos(BOOTCAMP_ID, cantidad);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = -1)
    void registrarInscritos_conCantidadInvalida_fallaSinGuardar(Integer cantidad) {
        // When / Then
        verificarRechazo(useCase.registrarInscritos(BOOTCAMP_ID, cantidad),
                TechnicalMessage.INVALID_CANTIDAD_PERSONAS);
    }

    private static Stream<Reporte> reportesInvalidos() {
        return Stream.of(
                crear(null, "Backend", LANZAMIENTO, 12, CAPACIDADES),
                crear(" ", "Backend", LANZAMIENTO, 12, CAPACIDADES),
                crear("Java", null, LANZAMIENTO, 12, CAPACIDADES),
                crear("Java", "Backend", null, 12, CAPACIDADES),
                crear("Java", "Backend", LANZAMIENTO, null, CAPACIDADES),
                crear("Java", "Backend", LANZAMIENTO, 0, CAPACIDADES),
                crear("Java", "Backend", LANZAMIENTO, 12, null),
                crear("Java", "Backend", LANZAMIENTO, 12, List.of()),
                crear("Java", "Backend", LANZAMIENTO, 12, Collections.singletonList(null)),
                conCapacidad(null, "Backend", List.of(JAVA)),
                conCapacidad(1L, "", List.of(JAVA)),
                conCapacidad(1L, "Backend", null),
                conCapacidad(1L, "Backend", Collections.singletonList(null)),
                conCapacidad(1L, "Backend", List.of(new Tecnologia(null, "Java"))),
                conCapacidad(1L, "Backend", List.of(new Tecnologia(10L, null))));
    }

    private static Reporte conCapacidad(Long id, String nombre, List<Tecnologia> tecnologias) {
        return crear("Java", "Backend", LANZAMIENTO, 12, List.of(new Capacidad(id, nombre, tecnologias)));
    }

    private static Reporte crear(String nombre, String descripcion, LocalDate fechaLanzamiento,
                                 Integer duracionSemanas, List<Capacidad> capacidades) {
        return new Reporte(BOOTCAMP_ID, nombre, descripcion, fechaLanzamiento, duracionSemanas, capacidades);
    }

    private void verificarRechazo(Mono<Void> resultado, TechnicalMessage esperado) {
        StepVerifier.create(resultado)
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOfSatisfying(BusinessException.class,
                                rechazo -> assertThat(rechazo.getTechnicalMessage()).isEqualTo(esperado)))
                .verify();
        verifyNoInteractions(reportePersistencePort);
    }
}
