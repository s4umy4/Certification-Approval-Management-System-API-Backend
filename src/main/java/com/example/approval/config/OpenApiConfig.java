package com.example.approval.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Adds the "Authorize" button in Swagger UI: paste the accessToken returned by /api/auth/login. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Certification Approval Management System API",
        version = "1.0",
        description = "APPLICANTs submit certification requests; VERIFIERs verify or reject each request exactly once."))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
