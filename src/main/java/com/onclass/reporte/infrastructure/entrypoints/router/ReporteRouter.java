package com.onclass.reporte.infrastructure.entrypoints.router;

import com.onclass.reporte.infrastructure.entrypoints.dto.ErrorResponse;
import com.onclass.reporte.infrastructure.entrypoints.dto.InscritosRequest;
import com.onclass.reporte.infrastructure.entrypoints.dto.ReporteRequest;
import com.onclass.reporte.infrastructure.entrypoints.handler.ReporteHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * Rutas funcionales del microservicio. Cada ruta necesita su @RouterOperation para aparecer en Swagger.
 */
@Configuration
public class ReporteRouter {

    public static final String REPORTE_PATH =
            "/api/reportes/bootcamps/{" + ReporteHandler.VARIABLE_BOOTCAMP_ID + "}";
    public static final String INSCRITOS_PATH = REPORTE_PATH + "/inscritos";
    private static final String TAG_REPORTES = "Reportes (uso interno)";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = REPORTE_PATH,
                    method = RequestMethod.PUT,
                    beanClass = ReporteHandler.class,
                    beanMethod = "registrarReporte",
                    operation = @Operation(
                            operationId = "registrarReporte",
                            summary = "Registrar los datos de un bootcamp (uso interno)",
                            description = "Uso interno: lo llama ms-bootcamp. Crea o actualiza el reporte y calcula sus cantidades "
                                    + "de capacidades y tecnologías. Es idempotente y no modifica la cantidad de personas.",
                            tags = {TAG_REPORTES},
                            parameters = @Parameter(
                                    name = ReporteHandler.VARIABLE_BOOTCAMP_ID,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Id del bootcamp",
                                    example = "1",
                                    schema = @Schema(type = "integer", format = "int64")),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ReporteRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Reporte registrado",
                                            content = @Content),
                                    @ApiResponse(responseCode = "400", description = "Datos incompletos o id no numérico",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "503", description = "La base de datos no responde",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(
                    path = INSCRITOS_PATH,
                    method = RequestMethod.PUT,
                    beanClass = ReporteHandler.class,
                    beanMethod = "registrarInscritos",
                    operation = @Operation(
                            operationId = "registrarInscritos",
                            summary = "Registrar las personas inscritas en un bootcamp (uso interno)",
                            description = "Uso interno: lo llama ms-persona. Es idempotente y conserva la mayor cantidad recibida. "
                                    + "Si el reporte no existe, lo crea y se completa al registrar los datos del bootcamp.",
                            tags = {TAG_REPORTES},
                            parameters = @Parameter(
                                    name = ReporteHandler.VARIABLE_BOOTCAMP_ID,
                                    in = ParameterIn.PATH,
                                    required = true,
                                    description = "Id del bootcamp",
                                    example = "1",
                                    schema = @Schema(type = "integer", format = "int64")),
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = InscritosRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Cantidad registrada",
                                            content = @Content),
                                    @ApiResponse(responseCode = "400", description = "Cantidad ausente o negativa, o id no numérico",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "503", description = "La base de datos no responde",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }))
    })
    public RouterFunction<ServerResponse> reporteRoutes(ReporteHandler reporteHandler) {
        return RouterFunctions.route()
                .PUT(REPORTE_PATH, reporteHandler::registrarReporte)
                .PUT(INSCRITOS_PATH, reporteHandler::registrarInscritos)
                .build();
    }
}
