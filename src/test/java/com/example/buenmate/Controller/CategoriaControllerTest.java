package com.example.buenmate.Controller;

import com.example.buenmate.Model.Categoria;
import com.example.buenmate.Service.CategoriaService;
import com.example.buenmate.dto.CategoriaDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        Categoria mates = new Categoria();
        mates.setId(1L);
        mates.setNombre("Mates");
        List<Categoria> categorias = List.of(mates);
        when(categoriaService.listarTodas()).thenReturn(categorias);

        ResponseEntity<List<CategoriaDTO>> respuesta = categoriaController.listarTodas();

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(List.of(CategoriaDTO.from(mates)), respuesta.getBody());
    }

    @Test
    void buscarPorId_devuelveLaCategoriaDelServicio() {
        Categoria categoria = new Categoria();
        when(categoriaService.buscarPorId(1L)).thenReturn(categoria);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.buscarPorId(1L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(CategoriaDTO.from(categoria), respuesta.getBody());
    }

    @Test
    void guardar_devuelveLaCategoriaGuardada() {
        Categoria nueva = new Categoria();
        Categoria guardada = new Categoria();
        guardada.setId(1L);
        when(categoriaService.guardar(nueva)).thenReturn(guardada);

        ResponseEntity<CategoriaDTO> respuesta = categoriaController.guardar(nueva);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertEquals(CategoriaDTO.from(guardada), respuesta.getBody());
    }

    @Test
    void eliminar_delegaEnElServicio() {
        ResponseEntity<Void> respuesta = categoriaController.eliminar(3L);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        verify(categoriaService).eliminar(3L);
    }
}
