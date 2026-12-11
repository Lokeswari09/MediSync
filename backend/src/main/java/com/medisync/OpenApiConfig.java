package com.medisync;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import org.springframework.context.annotation.Configuration;

/**
 * Publishes an OpenAPI description at {@code /v3/api-docs} and Swagger UI at
 * {@code /swagger-ui.html}.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
    title = "MediSync API",
    version = "0.1.0",
    description = "Hospital administration API. Synthetic data only."))
@SecurityScheme(
    name = "basicAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "basic")
public class OpenApiConfig {
}
