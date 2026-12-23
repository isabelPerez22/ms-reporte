package com.onclass.reporte.infrastructure.entrypoints.router;

import com.onclass.reporte.TestcontainersConfiguration;
import com.onclass.reporte.domain.enums.TechnicalMessage;
import com.onclass.reporte.infrastructure.adapters.persistence.document.CapacidadDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.document.ReporteDocument;
import com.onclass.reporte.infrastructure.adapters.persistence.document.TecnologiaDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.onclass.reporte.infrastructure.entrypoints.router.ReporteRouter.INSCRITOS_PATH;
import static com.onclass.reporte.infrastructure.entrypoints.router.ReporteRouter.REPORTE_PATH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/** Contexto completo con MongoDB en Testcontainers y la colección vacía en cada test. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ReporteRouterIntegrationTest {

    private static final long BOOTCAMP_ID = 1L;
    private static final Instant PRIMERA_VEZ = Instant.parse("2027-01-11T02:30:15.987Z");
    private static final String NOMBRE = "Bootcamp Java";
    /** Dos capacidades que comparten SQL: tres tecnologías distintas. */
    private static final String CUERPO = """
            {"nombre": "Bootcamp Java", "descripcion": "Backend con Spring", "fechaLanzamiento": "2027-02-01",
             "duracionSemanas": 12, "capacidades": [
               {"id": 1, "nombre": "Backend", "tecnologias": [{"id": 10, "nombre": "Java"}, {"id": 11, "nombre": "SQL"}]},
               {"id": 2, "nombre": "Datos", "tecnologias": [{"id": 12, "nombre": "Python"}, {"id": 11, "nombre": "SQL"}]}]}
            """;

    @Autowired
    private ReactiveMongoTemplate mongoTemplate;

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private Clock clock;

    private WebTestClient webTestClient;

    @BeforeEach
    void prepararEscenario() {
        webTestClient = WebTestClient.bindToApplicationContext(applicationContext).build();
        when(clock.instant()).thenReturn(PRIMERA_VEZ);
        StepVerifier.create(mongoTemplate.remove(new Query(), ReporteDocument.class))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void registrarReporte_nuevo_responde204YGuardaTodoConCeroPersonas() {
        // When
        registrarDatos(CUERPO);

        // Then
        assertThat(buscarUnico()).isEqualTo(crearEsperado(0));
    }

    @Test
    void registrarReporte_repetido_noDuplica() {
        // When
        registrarDatos(CUERPO);
        registrarDatos(CUERPO);

        // Then
        assertThat(buscarUnico()).isEqualTo(crearEsperado(0));
    }

    @Test
    void registrarReporte_conDatosNuevos_actualizaSinTocarPersonasNiFechaDeRegistro() {
        // Given
        registrarDatos(CUERPO);
        registrarInscritos(7);

        // When
        when(clock.instant()).thenReturn(PRIMERA_VEZ.plusSeconds(60));
        registrarDatos(CUERPO.replace(NOMBRE, "Otro nombre"));

        // Then
        ReporteDocument guardado = buscarUnico();
        assertThat(guardado.nombre()).isEqualTo("Otro nombre");
        assertThat(guardado.cantidadPersonas()).isEqualTo(7);
        assertThat(guardado.fechaRegistro()).isEqualTo(PRIMERA_VEZ);
    }

    @Test
    void registrarReporte_despuesDeInscritos_fijaLaFechaSoloLaPrimeraVez() {
        // Given
        registrarInscritos(7);
        assertThat(buscarUnico()).isEqualTo(new ReporteDocument(
                BOOTCAMP_ID, null, null, null, null, null, null, null, 7, null));

        // When
        registrarDatos(CUERPO);

        // Then
        assertThat(buscarUnico()).isEqualTo(crearEsperado(7));

        // When: ni un reloj adelantado ni uno atrasado cambian la fecha
        for (long segundos : new long[]{60, -60}) {
            when(clock.instant()).thenReturn(PRIMERA_VEZ.plusSeconds(segundos));
            registrarDatos(CUERPO);
        }

        // Then
        assertThat(buscarUnico().fechaRegistro()).isEqualTo(PRIMERA_VEZ);
    }

    @Test
    void registrar_enCualquierOrden_dejaElMismoResultado() {
        // Given
        registrarDatos(CUERPO);
        registrarInscritos(7);
        ReporteDocument datosPrimero = buscarUnico();
        prepararEscenario();

        // When
        registrarInscritos(7);
        registrarDatos(CUERPO);

        // Then
        assertThat(buscarUnico()).isEqualTo(datosPrimero).isEqualTo(crearEsperado(7));
    }

    @Test
    void registrarInscritos_conCantidadMenor_conservaLaMayor() {
        // Given
        registrarInscritos(7);

        // When / Then
        registrarInscritos(3);
        assertThat(buscarUnico().cantidadPersonas()).isEqualTo(7);
        registrarInscritos(9);
        assertThat(buscarUnico().cantidadPersonas()).isEqualTo(9);
    }

    @Test
    void registrarReporte_conTextoQueEmpiezaPorDolar_loGuardaLiteral() {
        // When
        registrarDatos(CUERPO.replace(NOMBRE, "$descripcion"));

        // Then
        assertThat(buscarUnico().nombre()).isEqualTo("$descripcion");
    }

    @Test
    void registrar_enSimultaneo_dejaUnSoloReporteCompleto() {
        // Given
        Flux<Runnable> peticiones = Flux.range(1, 20).map(numero -> numero % 2 == 0
                ? () -> registrarInscritos(numero)
                : () -> registrarDatos(CUERPO));

        // When
        StepVerifier.create(peticiones.flatMap(peticion ->
                        Mono.fromRunnable(peticion).subscribeOn(Schedulers.boundedElastic()), 20))
                .verifyComplete();

        // Then
        assertThat(buscarUnico()).isEqualTo(crearEsperado(20));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", "{", "{}",
            "{\"nombre\": \"Java\", \"capacidades\": [null]}",
            "{\"nombre\": \"Java\", \"fechaLanzamiento\": \"no-es-fecha\"}"})
    void registrarReporte_conCuerpoInvalido_responde400(String cuerpo) {
        verificarError(enviar(REPORTE_PATH, BOOTCAMP_ID, cuerpo), TechnicalMessage.INVALID_REPORTE);
    }

    @Test
    void registrarReporte_sinTecnologiasOConDuracionDecimal_responde400() {
        verificarError(enviar(REPORTE_PATH, BOOTCAMP_ID, CUERPO.replaceAll("\"tecnologias\": \\[[^]]*]",
                "\"tecnologias\": []")), TechnicalMessage.INVALID_REPORTE);
        verificarError(enviar(REPORTE_PATH, BOOTCAMP_ID, CUERPO.replace("12, \"capacidades\"",
                "12.5, \"capacidades\"")), TechnicalMessage.INVALID_REPORTE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"cantidadPersonas\": -1}"})
    void registrarInscritos_conCantidadInvalida_responde400(String cuerpo) {
        verificarError(enviar(INSCRITOS_PATH, BOOTCAMP_ID, cuerpo), TechnicalMessage.INVALID_CANTIDAD_PERSONAS);
    }

    @Test
    void registrar_conIdNoNumerico_responde400() {
        verificarError(enviar(REPORTE_PATH, "abc", CUERPO), TechnicalMessage.INVALID_BOOTCAMP_ID);
        verificarError(enviar(INSCRITOS_PATH, "abc", "{\"cantidadPersonas\": 1}"),
                TechnicalMessage.INVALID_BOOTCAMP_ID);
    }

    @Test
    void documentacion_incluyeLosDosEndpointsComoUsoInterno() {
        webTestClient.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['" + REPORTE_PATH + "'].put.tags[0]").isEqualTo("Reportes (uso interno)")
                .jsonPath("$.paths['" + INSCRITOS_PATH + "'].put.tags[0]").isEqualTo("Reportes (uso interno)");
    }

    private void registrarDatos(String cuerpo) {
        enviar(REPORTE_PATH, BOOTCAMP_ID, cuerpo).expectStatus().isNoContent().expectBody().isEmpty();
    }

    private void registrarInscritos(int cantidad) {
        enviar(INSCRITOS_PATH, BOOTCAMP_ID, "{\"cantidadPersonas\": %d}".formatted(cantidad))
                .expectStatus().isNoContent().expectBody().isEmpty();
    }

    private WebTestClient.ResponseSpec enviar(String ruta, Object bootcampId, String cuerpo) {
        return webTestClient.put().uri(ruta, bootcampId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(cuerpo)
                .exchange();
    }

    private void verificarError(WebTestClient.ResponseSpec respuesta, TechnicalMessage esperado) {
        respuesta.expectStatus().isEqualTo(esperado.getHttpStatus())
                .expectBody()
                .jsonPath("$.code").isEqualTo(esperado.getCode())
                .jsonPath("$.message").isEqualTo(esperado.getMessage())
                .jsonPath("$.timestamp").exists();
        StepVerifier.create(mongoTemplate.count(new Query(), ReporteDocument.class))
                .expectNext(0L)
                .verifyComplete();
    }

    private ReporteDocument buscarUnico() {
        List<ReporteDocument> guardados = new ArrayList<>();
        StepVerifier.create(mongoTemplate.findAll(ReporteDocument.class))
                .recordWith(() -> guardados)
                .expectNextCount(1)
                .verifyComplete();
        return guardados.get(0);
    }

    private static ReporteDocument crearEsperado(int cantidadPersonas) {
        TecnologiaDocument sql = new TecnologiaDocument(11L, "SQL");
        return new ReporteDocument(BOOTCAMP_ID, NOMBRE, "Backend con Spring", LocalDate.of(2027, 2, 1), 12,
                List.of(new CapacidadDocument(1L, "Backend", List.of(new TecnologiaDocument(10L, "Java"), sql)),
                        new CapacidadDocument(2L, "Datos", List.of(new TecnologiaDocument(12L, "Python"), sql))),
                2, 3, cantidadPersonas, PRIMERA_VEZ);
    }
}
