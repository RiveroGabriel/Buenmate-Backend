package com.example.buenmate.Controller;

import com.example.buenmate.Enums.EstadoPedido;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.Service.PedidoService;
import com.example.buenmate.dto.PedidoRequest;
import com.example.buenmate.dto.PedidoResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

        assertSame(creado, pedidoController.crearPedido(request, authentication));
    }

    @Test
    void crearPedido_fallaSiElUsuarioDelTokenNoExiste() {
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> pedidoController.crearPedido(new PedidoRequest(), authentication));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(pedidoService);
    }

    @Test
    void listarPedidos_sinFiltroDevuelveTodos() {
        List<PedidoResponseDTO> todos = List.of(new PedidoResponseDTO(), new PedidoResponseDTO());
        when(pedidoService.listarPedidos()).thenReturn(todos);

        assertEquals(todos, pedidoController.listarPedidos(null));
        verify(pedidoService, never()).obtenerPedidosPorEstado(null);
    }

    @Test
    void listarPedidos_conEstadoFiltraPorEseEstado() {
        List<PedidoResponseDTO> pagados = List.of(new PedidoResponseDTO());
        when(pedidoService.obtenerPedidosPorEstado(EstadoPedido.PAGADO)).thenReturn(pagados);

        assertEquals(pagados, pedidoController.listarPedidos(EstadoPedido.PAGADO));
        verify(pedidoService, never()).listarPedidos();
    }

    @Test
    void cambiarEstado_delegaEnElServicio() {
        PedidoResponseDTO actualizado = new PedidoResponseDTO();
        when(pedidoService.cambiarEstadoPedido(7L, EstadoPedido.PAGADO)).thenReturn(actualizado);

        assertSame(actualizado, pedidoController.cambiarEstado(7L, EstadoPedido.PAGADO));
    }

    @Test
    void misPedidos_devuelveLosPedidosDelUsuarioLogueado() {
        List<PedidoResponseDTO> pedidos = List.of(new PedidoResponseDTO());
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuarioLogueado()));
        when(pedidoService.obtenerPedidosPorUsuario(42L)).thenReturn(pedidos);

        assertEquals(pedidos, pedidoController.misPedidos(authentication));
    }

    @Test
    void misPedidos_fallaSiElUsuarioDelTokenNoExiste() {
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> pedidoController.misPedidos(authentication));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(pedidoService);
    }
}
