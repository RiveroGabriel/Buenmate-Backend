package com.example.buenmate.Controller;

import com.example.buenmate.Model.Producto;
import com.example.buenmate.Model.Categoria;
import com.example.buenmate.Service.ProductoService;
import com.example.buenmate.dto.ProductoDTO;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

        ResponseEntity<List<ProductoDTO>> respuesta = productoController.listarTodos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(productos.stream().map(ProductoDTO::from).toList(), respuesta.getBody());
    }

    @Test
    void listarActivos_devuelveSoloLosActivos() {
        List<Producto> activos = List.of(new Producto());
        when(productoService.listarActivos()).thenReturn(activos);

        ResponseEntity<List<ProductoDTO>> respuesta = productoController.listarActivos();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(activos.stream().map(ProductoDTO::from).toList(), respuesta.getBody());
    }

    @Test
    void buscarPorId_devuelveDtoConCategoriaAnidadaYCamposDelFrontend() {
        Producto producto = new Producto();
        producto.setId(7L);
        producto.setNombre("Mate Imperial");
        producto.setDescripcion("Mate de calabaza");
        producto.setPrecio(new BigDecimal("25000.00"));
        producto.setStock(4);
        producto.setImagenUrl("/uploads/mate.webp");
        producto.setActivo(true);
        Categoria categoria = new Categoria();
        categoria.setId(2L);
        categoria.setNombre("Mates");
        producto.setCategoria(categoria);
        when(productoService.buscarPorId(1L)).thenReturn(producto);

        ResponseEntity<ProductoDTO> respuesta = productoController.buscarPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(7L, respuesta.getBody().getId());
        assertEquals("/uploads/mate.webp", respuesta.getBody().getImagenUrl());
        assertEquals(4, respuesta.getBody().getStock());
        assertTrue(respuesta.getBody().getActivo());
        assertEquals(2L, respuesta.getBody().getCategoria().getId());
        assertEquals("Mates", respuesta.getBody().getCategoria().getNombre());
    }

    @Test
    void actualizarProducto_usaElIdDeLaUrlYNoElDelBody() {
        Producto delBody = new Producto();
        delBody.setId(999L);
        when(productoService.actualizar(delBody)).thenReturn(delBody);

        ResponseEntity<ProductoDTO> respuesta = productoController.actualizarProducto(5L, delBody);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(5L, respuesta.getBody().getId());
    }

    @Test
    void guardar_devuelveElProductoGuardado() {
        Producto nuevo = new Producto();
        Producto guardado = new Producto();
        guardado.setId(1L);
        when(productoService.guardar(nuevo)).thenReturn(guardado);

        ResponseEntity<ProductoDTO> respuesta = productoController.guardar(nuevo);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(ProductoDTO.from(guardado), respuesta.getBody());
    }

    @Test
    void activar_marcaElProductoComoActivoYLoActualiza() {
        Producto producto = new Producto();
        producto.setActivo(false);
        when(productoService.buscarPorId(1L)).thenReturn(producto);
        when(productoService.actualizar(producto)).thenReturn(producto);

        ResponseEntity<ProductoDTO> respuesta = productoController.activar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertTrue(respuesta.getBody().getActivo());
    }

    @Test
    void desactivar_marcaElProductoComoInactivoYLoActualiza() {
        Producto producto = new Producto();
        producto.setActivo(true);
        when(productoService.buscarPorId(1L)).thenReturn(producto);
        when(productoService.actualizar(producto)).thenReturn(producto);

        ResponseEntity<ProductoDTO> respuesta = productoController.desactivar(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertFalse(respuesta.getBody().getActivo());
    }

    @Test
    void activar_respondeNotFoundSiElProductoNoExiste() {
        when(productoService.buscarPorId(404L))
                .thenThrow(new RecursoNoEncontradoException("Producto no encontrado"));

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> productoController.activar(404L));

        assertEquals("Producto no encontrado", ex.getMessage());
        verify(productoService, never()).actualizar(any());
    }

    @Test
    void desactivar_respondeNotFoundSiElProductoNoExiste() {
        when(productoService.buscarPorId(404L))
                .thenThrow(new RecursoNoEncontradoException("Producto no encontrado"));

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> productoController.desactivar(404L));

        assertEquals("Producto no encontrado", ex.getMessage());
        verify(productoService, never()).actualizar(any());
    }
}
