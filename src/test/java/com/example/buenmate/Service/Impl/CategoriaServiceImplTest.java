package com.example.buenmate.Service.Impl;

import com.example.buenmate.Model.Categoria;
import com.example.buenmate.Repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria(Long id, String nombre) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    @Test
    void listarTodas_devuelveLoQueHayEnElRepositorio() {
        List<Categoria> categorias = List.of(categoria(1L, "mates"), categoria(2L, "yerbas"));
        when(categoriaRepository.findAll()).thenReturn(categorias);

        assertEquals(categorias, categoriaService.listarTodas());
    }

    @Test
    void guardar_delegaEnElRepositorioYDevuelveLaCategoriaGuardada() {
        Categoria nueva = categoria(null, "termos");
        Categoria guardada = categoria(3L, "termos");
        when(categoriaRepository.save(nueva)).thenReturn(guardada);

        assertSame(guardada, categoriaService.guardar(nueva));
    }

    @Test
    void buscarPorId_devuelveLaCategoriaSiExiste() {
        Categoria mates = categoria(1L, "mates");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(mates));

        assertSame(mates, categoriaService.buscarPorId(1L));
    }

    @Test
    void buscarPorId_devuelveNullSiNoExiste() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(categoriaService.buscarPorId(99L));
    }

    @Test
    void eliminar_borraPorIdEnElRepositorio() {
        categoriaService.eliminar(5L);

        verify(categoriaRepository).deleteById(5L);
    }
}
