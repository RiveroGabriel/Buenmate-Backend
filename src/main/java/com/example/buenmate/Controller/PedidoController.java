package com.example.buenmate.Controller;


import com.example.buenmate.Enums.EstadoPedido;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.Service.PedidoService;
import com.example.buenmate.dto.PedidoRequest;
import com.example.buenmate.dto.PedidoResponseDTO;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private UsuarioRepository usuarioRepository;


    @PostMapping("/api/pedidos")
    public ResponseEntity<PedidoResponseDTO> crearPedido(
            @Valid @RequestBody PedidoRequest pedidoRequest,
            Authentication authentication) {
        // "authentication.getName()" nos da el email del usuario logueado (viene del token JWT)
        String email = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        PedidoResponseDTO pedido = pedidoService.crearPedido(usuario.getId(), pedidoRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/admin/pedidos")
    public ResponseEntity<List<PedidoResponseDTO>> listarPedidos(
            @RequestParam(required = false) EstadoPedido estado) {

        if(estado != null){
            return ResponseEntity.ok(pedidoService.obtenerPedidosPorEstado(estado));
        }
        return ResponseEntity.ok(pedidoService.listarPedidos());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/api/admin/pedidos/{id}/estado")
    public ResponseEntity<PedidoResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoPedido estadoPedido){
        return ResponseEntity.ok(pedidoService.cambiarEstadoPedido(id, estadoPedido));
    }

    @GetMapping("/api/pedidos/mis-pedidos")
    public ResponseEntity<List<PedidoResponseDTO>> misPedidos(Authentication authentication) {
        String email = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return ResponseEntity.ok(pedidoService.obtenerPedidosPorUsuario(usuario.getId()));
    }

}
