package com.example.buenmate.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemPedidoRequest {
    @NotNull
    @Positive
    private Long productoId;

    @NotNull
    @Positive
    private Integer cantidad;
}
