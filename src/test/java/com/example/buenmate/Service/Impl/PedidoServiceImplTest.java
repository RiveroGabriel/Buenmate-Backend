package com.example.buenmate.Service.Impl;

import com.example.buenmate.Enums.EstadoPedido;
import com.example.buenmate.Model.ItemPedido;
import com.example.buenmate.Model.Pedido;
import com.example.buenmate.Model.Producto;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.PedidoRepository;
import com.example.buenmate.Repository.ProductoRepository;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.dto.ItemPedidoRequest;
import com.example.buenmate.dto.PedidoRequest;
import com.example.buenmate.dto.PedidoResponseDTO;
import com.example.buenmate.exception.ProductoNoDisponibleException;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import com.example.buenmate.exception.SolicitudInvalidaException;
import com.example.buenmate.exception.StockInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Usuario usuario;
    private Producto mate;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Gabriel");
        usuario.setEmail("gabriel@buenmate.com");

        mate = new Producto();
        mate.setId(10L);
        mate.setNombre("Mate imperial");
        mate.setPrecio(new BigDecimal("1500.50"));
        mate.setStock(5);
    }

    private PedidoRequest pedidoDe(Long productoId, int cantidad) {
        ItemPedidoRequest item = new ItemPedidoRequest();
        item.setProductoId(productoId);
        item.setCantidad(cantidad);
        PedidoRequest request = new PedidoRequest();
        request.setItems(List.of(item));
        return request;
    }

    @Test
    void crearPedido_calculaTotalYDescuentaStock() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(mate));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        PedidoResponseDTO respuesta = pedidoService.crearPedido(1L, pedidoDe(10L, 2));

        assertEquals(99L, respuesta.getId());
        assertEquals("PENDIENTE", respuesta.getEstado());
        assertEquals(new BigDecimal("3001.00"), respuesta.getTotal());
        assertEquals("Gabriel", respuesta.getUsuarioNombre());
        assertEquals("gabriel@buenmate.com", respuesta.getUsuarioEmail());
        assertEquals(1, respuesta.getItems().size());
        assertEquals(10L, respuesta.getItems().get(0).getProductoId());
        assertEquals("Mate imperial", respuesta.getItems().get(0).getProductoNombre());
        assertEquals(2, respuesta.getItems().get(0).getCantidad());
        assertEquals(new BigDecimal("1500.50"), respuesta.getItems().get(0).getPrecioUnitario());
        assertEquals(new BigDecimal("3001.00"), respuesta.getItems().get(0).getSubtotal());

        assertEquals(3, mate.getStock());
        verify(productoRepository).findByIdForUpdate(10L);
        verify(productoRepository).save(mate);
    }

    @Test
    void crearPedido_fallaSiNoHayStockSuficiente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(mate));

        StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
                () -> pedidoService.crearPedido(1L, pedidoDe(10L, 6)));

        assertEquals("No hay stock suficiente para Mate imperial", ex.getMessage());
        assertEquals(5, mate.getStock());
        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearPedido_fallaSiElUsuarioNoExiste() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> pedidoService.crearPedido(1L, pedidoDe(10L, 1)));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void crearPedido_fallaSiElProductoNoExiste() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> pedidoService.crearPedido(1L, pedidoDe(10L, 1)));

        assertEquals("Producto no encontrado", ex.getMessage());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void cambiarEstadoPedido_actualizaElEstadoYDevuelveElPedidoMapeado() {
        Pedido pedido = new Pedido();
        pedido.setId(7L);
        pedido.setUsuario(usuario);
        pedido.setTotal(BigDecimal.TEN);
        pedido.setItems(List.of());
        EstadoPedido nuevoEstado = EstadoPedido.PAGADO;
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);

        PedidoResponseDTO respuesta = pedidoService.cambiarEstadoPedido(7L, nuevoEstado);

        assertEquals(nuevoEstado, pedido.getEstado());
        assertEquals(nuevoEstado.name(), respuesta.getEstado());
        assertEquals(7L, respuesta.getId());
        assertEquals("Gabriel", respuesta.getUsuarioNombre());
    }

    private Pedido pedidoGuardado(Long id, EstadoPedido estado) {
        ItemPedido item = new ItemPedido();
        item.setProducto(mate);
        item.setCantidad(2);
        item.setPrecioUnitario(new BigDecimal("1500.50"));

        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setUsuario(usuario);
        pedido.setEstado(estado);
        pedido.setTotal(new BigDecimal("3001.00"));
        pedido.setItems(List.of(item));
        return pedido;
    }

    private void assertPedidoMapeado(PedidoResponseDTO dto, Long id, String estado) {
        assertEquals(id, dto.getId());
        assertEquals(estado, dto.getEstado());
        assertEquals(new BigDecimal("3001.00"), dto.getTotal());
        assertEquals("Gabriel", dto.getUsuarioNombre());
        assertEquals("gabriel@buenmate.com", dto.getUsuarioEmail());
        assertEquals(1, dto.getItems().size());
        assertEquals(10L, dto.getItems().get(0).getProductoId());
        assertEquals("Mate imperial", dto.getItems().get(0).getProductoNombre());
        assertEquals(2, dto.getItems().get(0).getCantidad());
        assertEquals(new BigDecimal("1500.50"), dto.getItems().get(0).getPrecioUnitario());
        assertEquals(new BigDecimal("3001.00"), dto.getItems().get(0).getSubtotal());
    }

    @Test
    void crearPedido_conVariosItemsSumaElTotalDeTodos() {
        Producto bombilla = new Producto();
        bombilla.setId(11L);
        bombilla.setNombre("Bombilla");
        bombilla.setPrecio(new BigDecimal("200.00"));
        bombilla.setStock(10);
        ItemPedidoRequest itemMate = new ItemPedidoRequest();
        itemMate.setProductoId(10L);
        itemMate.setCantidad(1);
        ItemPedidoRequest itemBombilla = new ItemPedidoRequest();
        itemBombilla.setProductoId(11L);
        itemBombilla.setCantidad(3);
        PedidoRequest request = new PedidoRequest();
        request.setItems(List.of(itemMate, itemBombilla));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(mate));
        when(productoRepository.findByIdForUpdate(11L)).thenReturn(Optional.of(bombilla));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponseDTO respuesta = pedidoService.crearPedido(1L, request);

        assertEquals(new BigDecimal("2100.50"), respuesta.getTotal());
        assertEquals(2, respuesta.getItems().size());
        assertEquals(4, mate.getStock());
        assertEquals(7, bombilla.getStock());
    }

    @Test
    void crearPedido_permiteComprarExactamenteTodoElStock() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(mate));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        pedidoService.crearPedido(1L, pedidoDe(10L, 5));

        assertEquals(0, mate.getStock());
    }

    @Test
    void listarPedidos_mapeaTodosLosPedidosADto() {
        when(pedidoRepository.findAll()).thenReturn(List.of(
                pedidoGuardado(1L, EstadoPedido.PENDIENTE),
                pedidoGuardado(2L, EstadoPedido.PAGADO)));

        List<PedidoResponseDTO> pedidos = pedidoService.listarPedidos();

        assertEquals(2, pedidos.size());
        assertPedidoMapeado(pedidos.get(0), 1L, "PENDIENTE");
        assertPedidoMapeado(pedidos.get(1), 2L, "PAGADO");
    }

    @Test
    void obtenerPedidosPorEstado_filtraPorElEstadoPedido() {
        when(pedidoRepository.findByEstado(EstadoPedido.PAGADO))
                .thenReturn(List.of(pedidoGuardado(2L, EstadoPedido.PAGADO)));

        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorEstado(EstadoPedido.PAGADO);

        assertEquals(1, pedidos.size());
        assertPedidoMapeado(pedidos.get(0), 2L, "PAGADO");
    }

    @Test
    void obtenerPedidosPorUsuario_buscaPorElIdDelUsuario() {
        when(pedidoRepository.findByUsuarioId(1L))
                .thenReturn(List.of(pedidoGuardado(3L, EstadoPedido.PENDIENTE)));

        List<PedidoResponseDTO> pedidos = pedidoService.obtenerPedidosPorUsuario(1L);

        assertEquals(1, pedidos.size());
        assertPedidoMapeado(pedidos.get(0), 3L, "PENDIENTE");
    }

    @Test
    void cambiarEstadoPedido_fallaSiElPedidoNoExiste() {
        when(pedidoRepository.findById(404L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> pedidoService.cambiarEstadoPedido(404L, EstadoPedido.PAGADO));

        assertEquals("Pedido no encontrado", ex.getMessage());
        verify(pedidoRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1, -3})
    void crearPedido_rechazaCantidadesQueNoSonPositivas(Integer cantidad) {
        ItemPedidoRequest item = new ItemPedidoRequest();
        item.setProductoId(10L);
        item.setCantidad(cantidad);
        PedidoRequest request = new PedidoRequest();
        request.setItems(List.of(item));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                () -> pedidoService.crearPedido(1L, request));

        assertEquals("La cantidad debe ser mayor que cero", ex.getMessage());
        // Ni se consulta el producto: el stock no se toca y el pedido no se guarda
        verifyNoInteractions(productoRepository, pedidoRepository);
        assertEquals(5, mate.getStock());
    }

    @Test
    void crearPedido_rechazaUnPedidoSinItems() {
        PedidoRequest request = new PedidoRequest();
        request.setItems(List.of());

        SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                () -> pedidoService.crearPedido(1L, request));

        assertEquals("El pedido debe incluir al menos un producto", ex.getMessage());
        verifyNoInteractions(usuarioRepository, productoRepository, pedidoRepository);
    }

    @Test
    void crearPedido_rechazaUnProductoInactivo() {
        mate.setActivo(false);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(mate));

        ProductoNoDisponibleException ex = assertThrows(ProductoNoDisponibleException.class,
                () -> pedidoService.crearPedido(1L, pedidoDe(10L, 1)));

        assertEquals("El producto ya no está disponible: Mate imperial", ex.getMessage());
        assertEquals(5, mate.getStock());
        verify(productoRepository, never()).save(any());
        verify(pedidoRepository, never()).save(any());
    }
}
