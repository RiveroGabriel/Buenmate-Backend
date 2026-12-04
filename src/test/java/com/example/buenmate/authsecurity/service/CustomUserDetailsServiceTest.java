package com.example.buenmate.authsecurity.service;

import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_devuelveElUsuarioBuscandoPorEmail() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findByEmail("gabriel@buenmate.com")).thenReturn(Optional.of(usuario));

        assertSame(usuario, userDetailsService.loadUserByUsername("gabriel@buenmate.com"));
    }

    @Test
    void loadUserByUsername_lanzaUsernameNotFoundSiElEmailNoExiste() {
        when(usuarioRepository.findByEmail("nadie@buenmate.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("nadie@buenmate.com"));
    }
}
