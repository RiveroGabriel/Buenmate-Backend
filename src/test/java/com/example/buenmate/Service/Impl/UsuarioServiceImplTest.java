package com.example.buenmate.Service.Impl;

import com.example.buenmate.Enums.Rol;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void registrar_encriptaLaPasswordYFuerzaElRolUser() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Gabriel");
        usuario.setEmail("gabriel@buenmate.com");
        usuario.setPassword("1234");
        usuario.setRol(Rol.ADMIN); // aunque venga como ADMIN, el servicio lo tiene que pisar con USER
        when(passwordEncoder.encode("1234")).thenReturn("hash-de-1234");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario registrado = usuarioService.registrar(usuario);

        assertSame(usuario, registrado);
        assertEquals("hash-de-1234", registrado.getPassword());
        assertEquals(Rol.USER, registrado.getRol());
        verify(usuarioRepository).save(usuario);
    }
}
