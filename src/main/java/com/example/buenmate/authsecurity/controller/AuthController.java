package com.example.buenmate.authsecurity.controller;

import com.example.buenmate.Model.Usuario;
import com.example.buenmate.Repository.UsuarioRepository;
import com.example.buenmate.authsecurity.dto.AuthRequest;
import com.example.buenmate.authsecurity.dto.AuthResponse;
import com.example.buenmate.authsecurity.service.AuthService;
import com.example.buenmate.exception.RecursoNoEncontradoException;
import com.example.buenmate.dto.UsuarioDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
// Expone los endpoints de registro y login
public class AuthController {

    private final AuthService authService; // inyectamos el servicio
    private final UsuarioRepository usuarioRepository;

    // POST /api/v1/auth/register → registra un nuevo usuario y devuelve token
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody AuthRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    // POST /api/v1/auth/login → autentica un usuario y devuelve token
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request){
        return ResponseEntity.ok(authService.authenticate(request));
    }

    // GET /api/v1/auth/me → devuelve los datos del usuario logueado
    @GetMapping("/datosusuario")
    public ResponseEntity<UsuarioDTO> datosusuario(Authentication authentication) {
        String email = authentication.getName();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return ResponseEntity.ok(UsuarioDTO.from(usuario));
    }


}
