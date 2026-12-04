package com.example.buenmate.Service.Impl;

import com.example.buenmate.Model.Producto;
import com.example.buenmate.Repository.ProductoRepository;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto(Long id, String nombre) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        return p;
    }

    @Test
    void listarTodos_devuelveTodosLosProductos() {
        List<Producto> productos = List.of(producto(1L, "Mate"), producto(2L, "Bombilla"));
        when(productoRepository.findAll()).thenReturn(productos);

        assertEquals(productos, productoService.listarTodos());
    }

    @Test
    void listarActivos_usaLaConsultaDeActivos() {
        List<Producto> activos = List.of(producto(1L, "Mate"));
        when(productoRepository.findByActivoTrue()).thenReturn(activos);

        assertEquals(activos, productoService.listarActivos());
    }

    @Test
    void guardar_borraElIdParaQueSiempreSeCreeUnProductoNuevo() {
        Producto conId = producto(50L, "Termo");
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        productoService.guardar(conId);

        // ArgumentCaptor: capturamos lo que realmente llegó al repositorio
        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Termo", captor.getValue().getNombre());
    }

    @Test
    void actualizar_conservaElIdYGuarda() {
        Producto existente = producto(50L, "Termo");
        when(productoRepository.save(existente)).thenReturn(existente);

        Producto resultado = productoService.actualizar(existente);

        assertSame(existente, resultado);
        assertEquals(50L, resultado.getId());
    }

    @Test
    void buscarPorId_devuelveElProductoSiExiste() {
        Producto mate = producto(1L, "Mate");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(mate));

        assertSame(mate, productoService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_lanzaNotFoundSiNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(
                RecursoNoEncontradoException.class,
                () -> productoService.buscarPorId(99L));

        assertEquals("Producto no encontrado", ex.getMessage());
    }

    @Test
    void eliminar_borraPorIdEnElRepositorio() {
        productoService.eliminar(7L);

        verify(productoRepository).deleteById(7L);
    }
}
