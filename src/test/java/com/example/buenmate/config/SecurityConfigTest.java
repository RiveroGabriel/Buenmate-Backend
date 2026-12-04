package com.example.buenmate.config;

import com.example.buenmate.authsecurity.JwtAuthFilter;
import com.example.buenmate.authsecurity.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtAuthFilter jwtAuthFilter;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private SecurityConfig securityConfig;

    // --- mocks de las piezas de Spring Security que usa securityFilterChain() ---
    @Mock
    private HttpSecurity http;
    @Mock
    private CsrfConfigurer<HttpSecurity> csrf;
    @Mock
    private CorsConfigurer<HttpSecurity> cors;
    @Mock
    private SessionManagementConfigurer<HttpSecurity> sesiones;
    @Mock
    private AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry reglas;
    @Mock
    private AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizedUrl url;
    @Mock
    private DefaultSecurityFilterChain cadenaConstruida;

    /**
     * HttpSecurity recibe lambdas ("customizers"): csrf(csrf -> csrf.disable()), etc.
     * Un mock común las ignoraría y el código de adentro de la lambda nunca correría.
     * Esta Answer hace que el mock EJECUTE la lambda pasándole nuestro configurador mockeado,
     * y devuelva el mismo HttpSecurity para poder seguir encadenando.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Answer<HttpSecurity> ejecutarLambdaCon(Object configurador) {
        return invocacion -> {
            ((Customizer) invocacion.getArgument(0)).customize(configurador);
            return (HttpSecurity) invocacion.getMock();
        };
    }

    @Test
    void securityFilterChain_configuraLasReglasDeAccesoEnElOrdenEsperado() throws Exception {
        // Vamos anotando cada regla como texto: "METODO [rutas] -> permiso"
        List<String> reglasRegistradas = new ArrayList<>();
        StringBuilder reglaActual = new StringBuilder();

        when(http.csrf(any())).thenAnswer(ejecutarLambdaCon(csrf));
        when(http.cors(any())).thenAnswer(ejecutarLambdaCon(cors));
        when(http.sessionManagement(any())).thenAnswer(ejecutarLambdaCon(sesiones));
        when(http.authorizeHttpRequests(any())).thenAnswer(ejecutarLambdaCon(reglas));
        when(http.authenticationProvider(any())).thenReturn(http);
        when(http.addFilterBefore(any(), any())).thenReturn(http);
        when(http.build()).thenReturn(cadenaConstruida);

        when(reglas.requestMatchers(any(HttpMethod.class), any(String[].class))).thenAnswer(inv -> {
            reglaActual.append(inv.getArgument(0, HttpMethod.class)).append(' ')
                    .append(List.of(inv.getRawArguments()[1] instanceof String[] rutas ? rutas : new String[0]));
            return url;
        });
        when(reglas.requestMatchers(any(String[].class))).thenAnswer(inv -> {
            reglaActual.append("* ").append(List.of((String[]) inv.getRawArguments()[0]));
            return url;
        });
        when(reglas.anyRequest()).thenAnswer(inv -> {
            reglaActual.append("cualquier otro request");
            return url;
        });
        Answer<Object> cerrarRegla = inv -> {
            String permiso = inv.getMethod().getName()
                    + (inv.getArguments().length > 0 ? "(" + inv.getArgument(0) + ")" : "");
            reglasRegistradas.add(reglaActual + " -> " + permiso);
            reglaActual.setLength(0);
            return reglas;
        };
        when(url.permitAll()).thenAnswer(cerrarRegla);
        when(url.hasRole(anyString())).thenAnswer(cerrarRegla);
        when(url.authenticated()).thenAnswer(cerrarRegla);

        SecurityFilterChain cadena = securityConfig.securityFilterChain(http);

        assertSame(cadenaConstruida, cadena);
        assertEquals(List.of(
                "POST [/api/v1/auth/register, /api/v1/auth/login] -> permitAll",
                "* [/swagger-ui/**, /swagger-ui.html, /v3/api-docs/**] -> permitAll",
                "GET [/api/productos/activos, /api/datos-transferencia, /uploads/**] -> permitAll",
                "POST [/api/productos/**, /api/categorias/**] -> hasRole(ADMIN)",
                "PUT [/api/productos/**, /api/categorias/**] -> hasRole(ADMIN)",
                "DELETE [/api/productos/**, /api/categorias/**] -> hasRole(ADMIN)",
                "PUT [/api/admin/datos-transferencia] -> hasRole(ADMIN)",
                "GET [/api/admin/pedidos] -> hasRole(ADMIN)",
                "PATCH [/api/admin/pedidos/**, /api/productos/**] -> hasRole(ADMIN)",
                "cualquier otro request -> authenticated"
        ), reglasRegistradas);

        verify(csrf).disable();
        verify(cors).configurationSource(any(CorsConfigurationSource.class));
        verify(sesiones).sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        verify(http).authenticationProvider(any(DaoAuthenticationProvider.class));
        // El filtro JWT tiene que correr antes que el filtro de login por usuario/contraseña
        verify(http).addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    }

    @Test
    void authenticationManager_devuelveElQueArmaSpring() throws Exception {
        AuthenticationConfiguration configuracion = mock(AuthenticationConfiguration.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(configuracion.getAuthenticationManager()).thenReturn(manager);

        assertSame(manager, securityConfig.authenticationManager(configuracion));
    }

    @Test
    void authenticationProvider_esUnDaoAuthenticationProvider() {
        assertNotNull(securityConfig.authenticationProvider());
    }

    @Test
    void passwordEncoder_esBCryptYNoGuardaLaPasswordEnTextoPlano() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();

        String hash = encoder.encode("1234");

        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
        assertNotEquals("1234", hash);
        assertTrue(encoder.matches("1234", hash));
    }

    @Test
    void corsConfig_soloPermiteAlFrontendLocal() {
        // MockHttpServletRequest es el request "de mentira" que trae spring-test, listo para usar
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/pedidos/mis-pedidos");

        CorsConfiguration cors = securityConfig.corsConfig().getCorsConfiguration(request);

        assertNotNull(cors);
        assertEquals(List.of("http://localhost:4200"), cors.getAllowedOrigins());
        assertEquals(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"), cors.getAllowedMethods());
        assertEquals(List.of("*"), cors.getAllowedHeaders());
        assertEquals(Boolean.TRUE, cors.getAllowCredentials());
    }
}
