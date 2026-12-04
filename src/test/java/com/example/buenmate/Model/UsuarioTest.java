package com.example.buenmate.Model;

import com.example.buenmate.Enums.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Usuario no tiene dependencias, así que acá no hace falta Mockito: es JUnit puro.
class UsuarioTest {

    private Usuario usuario(Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setEmail("gabriel@buenmate.com");
        usuario.setRol(rol);
        return usuario;
    }

    @Test
    void getAuthorities_devuelveElRolConElPrefijoQueEsperaSpringSecurity() {
        List<String> deAdmin = usuario(Rol.ADMIN).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();
        List<String> deUser = usuario(Rol.USER).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();

        assertEquals(List.of("ROLE_ADMIN"), deAdmin);
        assertEquals(List.of("ROLE_USER"), deUser);
    }

    @Test
    void getUsername_esElEmail() {
        assertEquals("gabriel@buenmate.com", usuario(Rol.USER).getUsername());
    }

    @Test
    void laCuentaSiempreEstaHabilitadaYVigente() {
        Usuario usuario = usuario(Rol.USER);

        assertTrue(usuario.isAccountNonExpired());
        assertTrue(usuario.isAccountNonLocked());
        assertTrue(usuario.isCredentialsNonExpired());
        assertTrue(usuario.isEnabled());
    }
}
