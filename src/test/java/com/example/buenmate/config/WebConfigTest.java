package com.example.buenmate.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebConfigTest {

    @Mock
    private ResourceHandlerRegistry registry;

    @Mock
    private ResourceHandlerRegistration registration;

    @Test
    void addResourceHandlers_sirveLaCarpetaUploadsEnLaRutaUploads() {
        when(registry.addResourceHandler("/uploads/**")).thenReturn(registration);

        new WebConfig().addResourceHandlers(registry);

        ArgumentCaptor<String> ubicacion = ArgumentCaptor.forClass(String.class);
        verify(registration).addResourceLocations(ubicacion.capture());
        String esperado = "file:" + Paths.get("uploads").toFile().getAbsolutePath() + "/";
        assertEquals(esperado, ubicacion.getValue());
    }
}
