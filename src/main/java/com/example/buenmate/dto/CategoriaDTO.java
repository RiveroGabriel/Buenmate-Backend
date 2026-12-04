package com.example.buenmate.dto;

import com.example.buenmate.Model.Categoria;
import lombok.Data;

@Data
public class CategoriaDTO {
    private Long id;
    private String nombre;

    public static CategoriaDTO from(Categoria categoria) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.setId(categoria.getId());
        dto.setNombre(categoria.getNombre());
        return dto;
    }
}
