package com.example.buenmate.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PedidoRequest {
   @NotEmpty(message = "El pedido debe incluir al menos un producto")
   private List<@NotNull @Valid ItemPedidoRequest> items;
}
