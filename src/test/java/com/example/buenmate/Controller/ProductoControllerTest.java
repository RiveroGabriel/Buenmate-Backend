package com.example.buenmate.Controller;

import com.example.buenmate.Model.Producto;
import com.example.buenmate.Service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    @Test
    void listarTodos_devuelveTodosLosProductos() {
        List<Producto> productos = List.of(new Producto(), new Producto());
        when(productoService.listarTodos()).thenReturn(productos);

        assertEquals(productos, productoController.listarTodos());
    }

    @Test
    void listarActivos_devuelveSoloLosActivos() {
        List<Producto> activos = List.of(new Producto());
        when(productoService.listarActivos()).thenReturn(activos);

        assertEquals(activos, productoController.listarActivos());
    }

    @Test
    void buscarPorId_devuelveElProductoDelServicio() {
        Producto producto = new Producto();
        when(productoService.buscarPorId(1L)).thenReturn(producto);

        assertSame(producto, productoController.buscarPorId(1L));
    }

    @Test
    void actualizarProducto_usaElIdDeLaUrlYNoElDelBody() {
        Producto delBody = new Producto();
        delBody.setId(999L);
        when(productoService.actualizar(delBody)).thenReturn(delBody);

        Producto resultado = productoController.actualizarProducto(5L, delBody);

        assertEquals(5L, resultado.getId());
    }

    @Test
    void guardar_devuelveElProductoGuardado() {
        Producto nuevo = new Producto();
        Producto guardado = new Producto();
        guardado.setId(1L);
        when(productoService.guardar(nuevo)).thenReturn(guardado);

        assertSame(guardado, productoController.guardar(nuevo));
    }

    @Test
    void activar_marcaElProductoComoActivoYLoActualiza() {
        Producto producto = new Producto();
        producto.setActivo(false);
        when(productoService.buscarPorId(1L)).thenReturn(producto);
        when(productoService.actualizar(producto)).thenReturn(producto);

        ResponseEntity<Producto> respuesta = productoController.activar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().getActivo());
    }

    @Test
    void desactivar_marcaElProductoComoInactivoYLoActualiza() {
        Producto producto = new Producto();
        producto.setActivo(true);
        when(productoService.buscarPorId(1L)).thenReturn(producto);
        when(productoService.actualizar(producto)).thenReturn(producto);

        ResponseEntity<Producto> respuesta = productoController.desactivar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().getActivo());
    }

    @Test
    void activar_respondeNotFoundSiElProductoNoExiste() {
        when(productoService.buscarPorId(404L)).thenReturn(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> productoController.activar(404L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Producto no encontrado", ex.getReason());
        verify(productoService, never()).actualizar(any());
    }

    @Test
    void desactivar_respondeNotFoundSiElProductoNoExiste() {
        when(productoService.buscarPorId(404L)).thenReturn(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> productoController.desactivar(404L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("Producto no encontrado", ex.getReason());
        verify(productoService, never()).actualizar(any());
    }
}
