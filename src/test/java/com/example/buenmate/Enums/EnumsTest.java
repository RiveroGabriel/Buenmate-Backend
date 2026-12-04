package com.example.buenmate.Enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Los nombres de los enums se guardan como texto en la base y viajan en el JWT (claim "rol"):
// si alguien los renombra, estos tests avisan.
class EnumsTest {

    @Test
    void rol_tieneAdminYUser() {
        assertArrayEquals(new Rol[]{Rol.ADMIN, Rol.USER}, Rol.values());
        assertEquals(Rol.ADMIN, Rol.valueOf("ADMIN"));
    }

    @Test
    void estadoPedido_tienePagadoYPendiente() {
        assertArrayEquals(new EstadoPedido[]{EstadoPedido.PAGADO, EstadoPedido.PENDIENTE}, EstadoPedido.values());
        assertEquals(EstadoPedido.PENDIENTE, EstadoPedido.valueOf("PENDIENTE"));
    }
}
