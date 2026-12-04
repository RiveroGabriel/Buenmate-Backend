package com.example.buenmate.Controller;


import com.example.buenmate.Model.Producto;
import com.example.buenmate.Service.ProductoService;
import com.example.buenmate.dto.ProductoDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarTodos(){
        List<ProductoDTO> productos = productoService.listarTodos().stream()
                .map(ProductoDTO::from)
                .toList();
        return ResponseEntity.ok(productos);
    }

    // Listar productos activos
    @GetMapping("/activos")
    public ResponseEntity<List<ProductoDTO>> listarActivos(){
        List<ProductoDTO> productos = productoService.listarActivos().stream()
                .map(ProductoDTO::from)
                .toList();
        return ResponseEntity.ok(productos);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> buscarPorId(@PathVariable Long id){
        return ResponseEntity.ok(ProductoDTO.from(productoService.buscarPorId(id)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> actualizarProducto(@PathVariable Long id, @Valid @RequestBody Producto producto){
        producto.setId(id);
        return ResponseEntity.ok(ProductoDTO.from(productoService.actualizar(producto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductoDTO> guardar(@Valid @RequestBody Producto producto){
        Producto guardado = productoService.guardar(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductoDTO.from(guardado));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<ProductoDTO> activar(@PathVariable Long id){
        Producto producto = productoService.buscarPorId(id);
        producto.setActivo(true);
        return ResponseEntity.ok(ProductoDTO.from(productoService.actualizar(producto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ProductoDTO> desactivar(@PathVariable Long id){
        Producto producto = productoService.buscarPorId(id);
        producto.setActivo(false);
        return ResponseEntity.ok(ProductoDTO.from(productoService.actualizar(producto)));
    }

}
