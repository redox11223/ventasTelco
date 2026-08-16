package com.miguelAngel.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

  public static final String SECURITY_SCHEME = "bearerAuth";

  @Bean
  public OpenAPI telcoOpenApi() {
    return new OpenAPI()
            .info(new Info()
                    .title("Telco Ventas API")
                    .description("API REST para registrar, validar, supervisar y auditar ventas de servicios Telco Fija Hogar.")
                    .version("1.0.0")
                    .license(new License()
                            .name("Uso para evaluación técnica")
                            .identifier("LicenseRef-Evaluation-Only")))
            .servers(List.of(new Server()
                    .url("/")
                    .description("Servidor actual")))
            .components(new Components()
                    .addSecuritySchemes(SECURITY_SCHEME, new SecurityScheme()
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("bearer")
                            .bearerFormat("JWT")
                            .description("JWT obtenido mediante POST /api/v1/auth/login")));
  }
}
