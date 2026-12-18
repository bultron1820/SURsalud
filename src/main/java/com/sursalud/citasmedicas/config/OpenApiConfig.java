
package com.sursalud.citasmedicas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI surSaludOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SURSalud - API REST")
                        .description("API REST para la gestion de pacientes, "
                                + "medicos y citas medicas del sistema SURSalud.")
                        .version("1.0.0"));
    }
}

