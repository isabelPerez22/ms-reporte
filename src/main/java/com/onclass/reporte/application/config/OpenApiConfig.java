package com.onclass.reporte.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ms-reporte")
                        .description("Microservicio de reportes: API reactiva (Spring WebFlux) con rutas funcionales")
                        .version("1.0.0"));
    }
}
