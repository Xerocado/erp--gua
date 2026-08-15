package com.erpagua.api.controller;

import com.erpagua.api.dto.LoginRequestDTO;
import com.erpagua.api.dto.LoginResponseDTO;
import com.erpagua.api.entity.Usuario;
import com.erpagua.api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Autentica um usuário e retorna um token JWT válido por
     * {@code jwt.expiration-ms}. O {@link AuthenticationManager}
     * localiza o usuário (via {@code UserDetailsService}) e compara a
     * senha informada com o hash armazenado (via {@code PasswordEncoder}),
     * lançando {@code AuthenticationException} automaticamente em caso
     * de falha - tratada de forma centralizada pelo
     * {@code GlobalExceptionHandler}.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha())
        );

        Usuario usuario = (Usuario) authentication.getPrincipal();
        String token = jwtService.gerarToken(usuario);

        LoginResponseDTO response = LoginResponseDTO.builder()
                .token(token)
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .perfil(usuario.getPerfil().name())
                .build();

        return ResponseEntity.ok(response);
    }
}
