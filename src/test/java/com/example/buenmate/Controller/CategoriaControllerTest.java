package com.example.buenmate.Controller;

import com.example.buenmate.Model.Categoria;
import com.example.buenmate.Service.CategoriaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaControllerTest {

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController categoriaController;

    @Test
    void listarTodas_devuelveLasCategoriasDelServicio() {
        List<Categoria> categorias = List.of(new Categoria(), new Categoria());
        when(categoriaService.listarTodas()).thenReturn(categorias);

        assertEquals(categorias, categoriaController.litarTodas());
    }

    @Test
    void buscarPorId_devuelveLaCategoriaDelServicio() {
        Categoria categoria = new Categoria();
        when(categoriaService.buscarPorId(1L)).thenReturn(categoria);

        assertSame(categoria, categoriaController.buscarPorId(1L));
    }

    @Test
    void guardar_devuelveLaCategoriaGuardada() {
        Categoria nueva = new Categoria();
        Categoria guardada = new Categoria();
        guardada.setId(1L);
        when(categoriaService.guardar(nueva)).thenReturn(guardada);

        assertSame(guardada, categoriaController.gurdar(nueva));
    }

    @Test
    void eliminar_delegaEnElServicio() {
        categoriaController.eliminar(3L);

        verify(categoriaService).eliminar(3L);
    }
}
