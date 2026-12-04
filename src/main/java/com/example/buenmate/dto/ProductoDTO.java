package com.example.buenmate.dto;

import com.example.buenmate.Model.Producto;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductoDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String imagenUrl;
    private Boolean activo;
    private CategoriaDTO categoria;

    public static ProductoDTO from(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecio(producto.getPrecio());
        dto.setStock(producto.getStock());
        dto.setImagenUrl(producto.getImagenUrl());
        dto.setActivo(producto.getActivo());
        dto.setCategoria(producto.getCategoria() == null
                ? null
                : CategoriaDTO.from(producto.getCategoria()));
        return dto;
    }

}
