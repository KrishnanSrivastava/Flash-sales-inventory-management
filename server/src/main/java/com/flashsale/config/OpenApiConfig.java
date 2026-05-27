// server/src/main/java/com/flashsale/config/OpenApiConfig.java

package com.flashsale.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI Configuration.
 * Access the UI at: http://localhost:8080/swagger-ui/index.html
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Flash Sale API",
                version = "1.0",
                description = "High-concurrency inventory management system endpoints.",
                contact = @Contact(name = "Backend Team")
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT authentication. Login via /api/auth/login to get your token, then paste it here.",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}