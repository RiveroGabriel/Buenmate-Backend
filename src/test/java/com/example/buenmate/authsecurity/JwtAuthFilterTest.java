package com.example.buenmate.authsecurity;

import com.example.buenmate.Enums.Rol;
import com.example.buenmate.Model.Usuario;
import com.example.buenmate.authsecurity.service.JwtService;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Está en el mismo paquete que JwtAuthFilter para poder llamar a doFilterInternal(), que es protected.
@ExtendWith(MockitoExtension.class)
class JwtAuthFilterTest {

    private static final String EMAIL = "gabriel@buenmate.com";
    private static final String TOKEN = "un.token.jwt";

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    private Usuario usuario;
    private StringWriter cuerpoRespuesta;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        usuario = new Usuario();
        usuario.setEmail(EMAIL);
        usuario.setRol(Rol.ADMIN);
        cuerpoRespuesta = new StringWriter();
    }

    @AfterEach
    void limpiarContextoDeSeguridad() {
        // El contexto de seguridad es global al hilo: lo limpiamos para no contaminar otros tests.
        SecurityContextHolder.clearContext();
    }

    private void requestConToken() {
        when(request.getHeader("Authorization")).thenReturn("Bearer " + TOKEN);
    }

    private void capturarCuerpoDeLaRespuesta() throws Exception {
        when(response.getWriter()).thenReturn(new PrintWriter(cuerpoRespuesta));
    }

    private void assertRespondio401(String mensaje) throws Exception {
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(response).setContentType("application/json");
        verify(response).setCharacterEncoding("UTF-8");
        assertEquals("{\"error\":\"" + mensaje + "\"}", cuerpoRespuesta.toString());
        verify(filterChain, never()).doFilter(request, response); // el request NO llega al controller
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"Basic dXNlcjpwYXNz", "Bearer"})
    void sinHeaderBearer_dejaPasarElRequestSinAutenticar(String header) throws Exception {
        when(request.getHeader("Authorization")).thenReturn(header);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userDetailsService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void conTokenValido_autenticaAlUsuarioYSigueLaCadena() throws Exception {
        requestConToken();
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(usuario);
        when(jwtService.isTokenValid(TOKEN, usuario)).thenReturn(true);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertSame(usuario, auth.getPrincipal());
        assertTrue(auth.isAuthenticated());
        assertEquals("ROLE_ADMIN", auth.getAuthorities().iterator().next().getAuthority());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void conTokenQueNoEsValidoParaElUsuario_noAutenticaPeroSigueLaCadena() throws Exception {
        requestConToken();
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(usuario);
        when(jwtService.isTokenValid(TOKEN, usuario)).thenReturn(false);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void conTokenSinUsername_noBuscaAlUsuarioYSigueLaCadena() throws Exception {
        requestConToken();
        when(jwtService.extractUsername(TOKEN)).thenReturn(null);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(userDetailsService);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void siYaHayUnUsuarioAutenticado_noLoVuelveAAutenticar() throws Exception {
        Authentication yaAutenticado = new UsernamePasswordAuthenticationToken("otro", null);
        SecurityContextHolder.getContext().setAuthentication(yaAutenticado);
        requestConToken();
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(userDetailsService);
        assertSame(yaAutenticado, SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void conTokenMalFormadoOVencido_responde401YCortaLaCadena() throws Exception {
        requestConToken();
        capturarCuerpoDeLaRespuesta();
        when(jwtService.extractUsername(TOKEN)).thenThrow(new MalformedJwtException("token roto"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertRespondio401("Token invalido o expirado");
    }

    @Test
    void conTokenQueProvocaIllegalArgument_responde401YCortaLaCadena() throws Exception {
        requestConToken();
        capturarCuerpoDeLaRespuesta();
        when(jwtService.extractUsername(TOKEN)).thenThrow(new IllegalArgumentException("token vacío"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertRespondio401("Token invalido o expirado");
    }

    @Test
    void siElUsuarioDelTokenYaNoExiste_responde401YCortaLaCadena() throws Exception {
        requestConToken();
        capturarCuerpoDeLaRespuesta();
        when(jwtService.extractUsername(TOKEN)).thenReturn(EMAIL);
        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenThrow(new UsernameNotFoundException("Email no encontrado"));

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        assertRespondio401("Usuario no encontrado");
    }
}
