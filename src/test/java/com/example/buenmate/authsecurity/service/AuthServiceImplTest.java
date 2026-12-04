package com.example.buenmate.authsecurity.service;

import com.example.buenmate.Enums.Rol;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.authsecurity.dto.AuthRequest;
import com.example.buenmate.authsecurity.dto.AuthResponse;
import com.example.buenmate.exception.RecursoDuplicadoException;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final String EMAIL = "gabriel@buenmate.com";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private AuthRequest request() {
        AuthRequest request = new AuthRequest(EMAIL, "1234");
        request.setNombre("Gabriel");
        return request;
    }

    @Test
    void register_guardaElUsuarioConPasswordEncriptadaYRolUserYDevuelveToken() {
        when(usuarioRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode("1234")).thenReturn("hash-de-1234");
        when(jwtService.generateToken(any(Usuario.class))).thenReturn("token-nuevo");

        AuthResponse respuesta = authService.register(request());

        assertEquals("token-nuevo", respuesta.getToken());
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario guardado = captor.getValue();
        assertEquals(EMAIL, guardado.getEmail());
        assertEquals("Gabriel", guardado.getNombre());
        assertEquals("hash-de-1234", guardado.getPassword()); // nunca la password en texto plano
        assertEquals(Rol.USER, guardado.getRol());
        verify(jwtService).generateToken(guardado);
    }

    @Test
    void register_fallaSiElEmailYaEstaRegistrado() {
        when(usuarioRepository.existsByEmail(EMAIL)).thenReturn(true);

        RecursoDuplicadoException ex = assertThrows(
                RecursoDuplicadoException.class,
                () -> authService.register(request()));

        assertEquals("El usuario ya existe", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void authenticate_validaLasCredencialesYDevuelveToken() {
        Usuario usuario = new Usuario();
        usuario.setEmail(EMAIL);
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(usuario)).thenReturn("token-login");

        AuthResponse respuesta = authService.authenticate(request());

        assertEquals("token-login", respuesta.getToken());
        verify(authenticationManager).authenticate(new UsernamePasswordAuthenticationToken(EMAIL, "1234"));
    }

    @Test
    void authenticate_siLasCredencialesSonInvalidasNoGeneraToken() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        assertThrows(BadCredentialsException.class, () -> authService.authenticate(request()));

        verifyNoInteractions(usuarioRepository, jwtService);
    }

    @Test
    void authenticate_fallaSiElUsuarioNoEstaEnLaBase() {
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(
                RecursoNoEncontradoException.class,
                () -> authService.authenticate(request()));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(jwtService);
    }
}
