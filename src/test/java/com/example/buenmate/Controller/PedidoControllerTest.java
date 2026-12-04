package com.example.buenmate.Controller;

import com.example.buenmate.Enums.EstadoPedido;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.Service.PedidoService;
import com.example.buenmate.dto.PedidoRequest;
import com.example.buenmate.dto.PedidoResponseDTO;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    private static final String EMAIL = "gabriel@buenmate.com";

    @Mock
    private PedidoService pedidoService;

    @Mock
    private UsuarioRepository usuarioRepository;

    // Simula al usuario logueado (lo que en producción arma el filtro JWT)
    @Mock
    private Authentication authentication;

    @InjectMocks
    private PedidoController pedidoController;

    private Usuario usuarioLogueado() {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setEmail(EMAIL);
        return usuario;
    }

    @Test
    void crearPedido_creaElPedidoANombreDelUsuarioLogueado() {
        PedidoRequest request = new PedidoRequest();
        PedidoResponseDTO creado = new PedidoResponseDTO();
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuarioLogueado()));
        when(pedidoService.crearPedido(42L, request)).thenReturn(creado);

        ResponseEntity<PedidoResponseDTO> respuesta = pedidoController.crearPedido(request, authentication);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertSame(creado, respuesta.getBody());
    }

    @Test
    void crearPedido_fallaSiElUsuarioDelTokenNoExiste() {
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> pedidoController.crearPedido(new PedidoRequest(), authentication));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(pedidoService);
    }

    @Test
    void listarPedidos_sinFiltroDevuelveTodos() {
        List<PedidoResponseDTO> todos = List.of(new PedidoResponseDTO(), new PedidoResponseDTO());
        when(pedidoService.listarPedidos()).thenReturn(todos);

        ResponseEntity<List<PedidoResponseDTO>> respuesta = pedidoController.listarPedidos(null);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(todos, respuesta.getBody());
        verify(pedidoService, never()).obtenerPedidosPorEstado(null);
    }

    @Test
    void listarPedidos_conEstadoFiltraPorEseEstado() {
        List<PedidoResponseDTO> pagados = List.of(new PedidoResponseDTO());
        when(pedidoService.obtenerPedidosPorEstado(EstadoPedido.PAGADO)).thenReturn(pagados);

        ResponseEntity<List<PedidoResponseDTO>> respuesta = pedidoController.listarPedidos(EstadoPedido.PAGADO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(pagados, respuesta.getBody());
        verify(pedidoService, never()).listarPedidos();
    }

    @Test
    void cambiarEstado_delegaEnElServicio() {
        PedidoResponseDTO actualizado = new PedidoResponseDTO();
        when(pedidoService.cambiarEstadoPedido(7L, EstadoPedido.PAGADO)).thenReturn(actualizado);

        ResponseEntity<PedidoResponseDTO> respuesta = pedidoController.cambiarEstado(7L, EstadoPedido.PAGADO);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(actualizado, respuesta.getBody());
    }

    @Test
    void misPedidos_devuelveLosPedidosDelUsuarioLogueado() {
        List<PedidoResponseDTO> pedidos = List.of(new PedidoResponseDTO());
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuarioLogueado()));
        when(pedidoService.obtenerPedidosPorUsuario(42L)).thenReturn(pedidos);

        ResponseEntity<List<PedidoResponseDTO>> respuesta = pedidoController.misPedidos(authentication);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(pedidos, respuesta.getBody());
    }

    @Test
    void misPedidos_fallaSiElUsuarioDelTokenNoExiste() {
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> pedidoController.misPedidos(authentication));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(pedidoService);
    }
}
