package com.example.buenmate.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void recursoNoEncontrado_devuelveErrorUniformeConStatus404() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/productos/90");

        ResponseEntity<GlobalExceptionHandler.ApiError> respuesta = handler.handleNoEncontrado(
                new RecursoNoEncontradoException("Producto no encontrado"),
                request
        );

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertNotNull(respuesta.getBody().fecha());
        assertEquals(404, respuesta.getBody().status());
        assertEquals("Producto no encontrado", respuesta.getBody().message());
        assertEquals("/api/productos/90", respuesta.getBody().ruta());
    }

    @Test
    void stockInsuficiente_devuelveErrorUniformeConStatus409() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/pedidos");

        ResponseEntity<GlobalExceptionHandler.ApiError> respuesta = handler.handleConflicto(
                new StockInsuficienteException("No hay stock suficiente para Mate imperial"),
                request
        );

        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(409, respuesta.getBody().status());
        assertEquals("No hay stock suficiente para Mate imperial", respuesta.getBody().message());
        assertEquals("/api/pedidos", respuesta.getBody().ruta());
    }
}
