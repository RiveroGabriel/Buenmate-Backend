package com.example.buenmate.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// OpenApiConfig no tiene lógica: toda su configuración son anotaciones, así que eso es lo que verificamos.
class OpenApiConfigTest {

    @Test
    void declaraLaApiYElEsquemaDeSeguridadBearerJwt() {
        assertNotNull(new OpenApiConfig());

        OpenAPIDefinition api = OpenApiConfig.class.getAnnotation(OpenAPIDefinition.class);
        SecurityScheme esquema = OpenApiConfig.class.getAnnotation(SecurityScheme.class);

        assertEquals("BuenMate API", api.info().title());
        assertEquals("1.0", api.info().version());
        assertEquals("bearerAuth", esquema.name());
        assertEquals(SecuritySchemeType.HTTP, esquema.type());
        assertEquals("bearer", esquema.scheme());
        assertEquals("JWT", esquema.bearerFormat());
    }
}
