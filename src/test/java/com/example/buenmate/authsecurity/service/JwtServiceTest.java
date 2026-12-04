package com.example.buenmate.authsecurity.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static final String EMAIL = "gabriel@buenmate.com";
    private static final byte[] CLAVE = "clave-secreta-solo-para-tests-0123456789".getBytes(StandardCharsets.UTF_8);
    private static final String CLAVE_BASE64 = Base64.getEncoder().encodeToString(CLAVE);
    private static final long UNA_HORA = 3_600_000L;

    @Mock
    private UserDetails user;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // En producción estos campos los llena Spring con @Value desde application.properties.
        // Acá no hay Spring, así que los cargamos a mano por reflexión.
        ReflectionTestUtils.setField(jwtService, "secretKey", CLAVE_BASE64);
        ReflectionTestUtils.setField(jwtService, "expirationTime", UNA_HORA);
    }

    private void usuarioConRoles(String... roles) {
        when(user.getUsername()).thenReturn(EMAIL);
        // doReturn en vez de when().thenReturn() porque getAuthorities() devuelve Collection<? extends ...>
        doReturn(List.of(roles).stream().map(SimpleGrantedAuthority::new).toList())
                .when(user).getAuthorities();
    }

    // Lee el token con la misma clave, sin pasar por JwtService, para verificar qué se guardó adentro.
    private Claims leer(String token) {
        return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(CLAVE)).build()
                .parseSignedClaims(token).getPayload();
    }

    @Test
    void generateToken_guardaElEmailElRolSinPrefijoYElVencimiento() {
        usuarioConRoles("ROLE_ADMIN");
        long antes = System.currentTimeMillis();

        Claims claims = leer(jwtService.generateToken(user));

        assertEquals(EMAIL, claims.getSubject());
        assertEquals("ADMIN", claims.get("rol"));
        long duracion = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(UNA_HORA, duracion, 1000);
        assertTrue(claims.getExpiration().getTime() >= antes + UNA_HORA - 1000);
    }

    @Test
    void generateToken_dejaElRolComoEstaSiNoTienePrefijo() {
        usuarioConRoles("VENDEDOR");

        assertEquals("VENDEDOR", leer(jwtService.generateToken(user)).get("rol"));
    }

    @Test
    void generateToken_usaUserSiElUsuarioNoTieneRoles() {
        usuarioConRoles();

        assertEquals("USER", leer(jwtService.generateToken(user)).get("rol"));
    }

    @Test
    void extractUsername_devuelveElEmailGuardadoEnElToken() {
        usuarioConRoles("ROLE_USER");

        assertEquals(EMAIL, jwtService.extractUsername(jwtService.generateToken(user)));
    }

    @Test
    void isTokenValid_esVerdaderoParaElDuenioDelTokenSiNoVencio() {
        usuarioConRoles("ROLE_USER");
        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void isTokenValid_esFalsoSiElTokenEsDeOtroUsuario() {
        usuarioConRoles("ROLE_USER");
        String token = jwtService.generateToken(user);
        when(user.getUsername()).thenReturn("otro@buenmate.com");

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void unTokenVencidoEsRechazadoConExpiredJwtException() {
        ReflectionTestUtils.setField(jwtService, "expirationTime", -UNA_HORA); // vence "hace una hora"
        usuarioConRoles("ROLE_USER");
        String vencido = jwtService.generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractUsername(vencido));
        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(vencido, user));
    }

    @Test
    void unTokenFirmadoConOtraClaveEsRechazado() {
        usuarioConRoles("ROLE_USER");
        String token = jwtService.generateToken(user);
        String otraClave = Base64.getEncoder()
                .encodeToString("otra-clave-distinta-para-tests-9876543210".getBytes(StandardCharsets.UTF_8));
        ReflectionTestUtils.setField(jwtService, "secretKey", otraClave);

        assertThrows(JwtException.class, () -> jwtService.extractUsername(token));
    }

    @Test
    void unTokenMalFormadoEsRechazado() {
        assertThrows(JwtException.class, () -> jwtService.extractUsername("esto-no-es-un-jwt"));
    }

    @Test
    void isTokenValid_esFalsoSiElTokenVenceJustoDespuesDeLeerlo() {
        // Caso borde: la librería ya rechaza los tokens vencidos al leerlos (test de arriba), así que
        // "isTokenExpired() == true" sólo pasa si el token vence entre la lectura y la comparación.
        // Para forzarlo de forma determinista, mockConstruction hace que toda fecha creada dentro del
        // bloque responda "sí, soy anterior a ahora" (before() == true).
        usuarioConRoles("ROLE_USER");
        String token = jwtService.generateToken(user);

        try (MockedConstruction<Date> fechas = mockConstruction(Date.class,
                (fecha, contexto) -> when(fecha.before(any())).thenReturn(true))) {

            assertFalse(jwtService.isTokenValid(token, user));
        }
    }
}
