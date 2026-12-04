package com.example.buenmate.authsecurity.controller;

import com.example.buenmate.Enums.Rol;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.authsecurity.dto.AuthRequest;
import com.example.buenmate.authsecurity.dto.AuthResponse;
import com.example.buenmate.authsecurity.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String EMAIL = "gabriel@buenmate.com";

    @Mock
    private AuthService authService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_respondeOkConElToken() {
        AuthRequest request = new AuthRequest(EMAIL, "1234");
        AuthResponse token = AuthResponse.builder().token("token-registro").build();
        when(authService.register(request)).thenReturn(token);

        ResponseEntity<AuthResponse> respuesta = authController.register(request);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(token, respuesta.getBody());
    }

    @Test
    void login_respondeOkConElToken() {
        AuthRequest request = new AuthRequest(EMAIL, "1234");
        AuthResponse token = AuthResponse.builder().token("token-login").build();
        when(authService.authenticate(request)).thenReturn(token);

        ResponseEntity<AuthResponse> respuesta = authController.login(request);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(token, respuesta.getBody());
    }

    @Test
    void datosusuario_devuelveLosDatosDelUsuarioLogueadoSinLaPassword() {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setNombre("Gabriel");
        usuario.setEmail(EMAIL);
        usuario.setPassword("hash-secreto");
        usuario.setRol(Rol.ADMIN);
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuario));

        ResponseEntity<Map<String, Object>> respuesta = authController.datosusuario(authentication);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(Map.of("id", 42L, "nombre", "Gabriel", "email", EMAIL, "rol", "ADMIN"),
                respuesta.getBody());
    }

    @Test
    void datosusuario_fallaSiElUsuarioDelTokenNoExiste() {
        when(authentication.getName()).thenReturn(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authController.datosusuario(authentication));

        assertEquals("Usuario no encontrado", ex.getMessage());
    }
}
