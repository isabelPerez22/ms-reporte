package com.onclass.reporte.infrastructure.entrypoints.router;

import org.springframework.context.annotation.Configuration;

@Configuration
public class ReporteRouter {

    /*
     * Ejemplo de cómo exponer y documentar rutas funcionales en Swagger.
     * Al crear los endpoints reales:
     *   1. Anotar ReporteHandler con @Component y crear sus métodos (ServerRequest -> Mono<ServerResponse>).
     *   2. Descomentar este bean y sustituir "/api/ejemplo" y "metodoEjemplo" por los reales.
     *   (RouterFunctions.route().build() sin rutas lanza IllegalStateException, por eso no hay bean vacío.)
     *
     * Imports necesarios:
     *   import com.onclass.reporte.infrastructure.entrypoints.handler.ReporteHandler;
     *   import org.springdoc.core.annotations.RouterOperation;
     *   import org.springdoc.core.annotations.RouterOperations;
     *   import org.springframework.context.annotation.Bean;
     *   import org.springframework.web.bind.annotation.RequestMethod;
     *   import org.springframework.web.reactive.function.server.RouterFunction;
     *   import org.springframework.web.reactive.function.server.RouterFunctions;
     *   import org.springframework.web.reactive.function.server.ServerResponse;
     *   import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
     *
     * @RouterOperations({
     *         @RouterOperation(
     *                 path = "/api/ejemplo",
     *                 method = RequestMethod.GET,
     *                 beanClass = ReporteHandler.class,
     *                 beanMethod = "metodoEjemplo"
     *         )
     * })
     * @Bean
     * public RouterFunction<ServerResponse> reporteRoutes(ReporteHandler handler) {
     *     return RouterFunctions.route(GET("/api/ejemplo"), handler::metodoEjemplo);
     * }
     */
}
