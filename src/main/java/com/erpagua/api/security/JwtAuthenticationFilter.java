package com.erpagua.api.security;

import com.erpagua.api.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import com.erpagua.api.entity.Usuario;

/**
 * Filtro executado uma única vez por requisição, antes de qualquer
 * controller, responsável por verificar a presença de um token JWT
 * válido no header {@code Authorization}.
 *
 * Quando o token é válido, o usuário é marcado como autenticado no
 * contexto de segurança do Spring, servindo de base para checagens
 * de autorização (ex: {@code @PreAuthorize}). Na ausência ou
 * invalidade do token, a requisição segue sem autenticação; a
 * decisão de bloqueá-la cabe à configuração de rotas em
 * {@link SecurityConfig}.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Sem header, ou não é do formato "Bearer <token>" -> segue
        // sem autenticar. Não é erro aqui; a decisão de bloquear
        // acontece depois, na configuração de rotas.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7); // remove o prefixo "Bearer "
        String email = jwtService.extrairEmail(token);

        // Só autentica se ainda não houver ninguém autenticado nesse
        // contexto (evita reprocessar à toa).
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                if (jwtService.tokenValido(token, usuario)) {
                    autenticarNoContexto(usuario, request);
                }
            });
        }

        filterChain.doFilter(request, response);
    }

    private void autenticarNoContexto(Usuario usuario, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                usuario, null, usuario.getAuthorities()
        );
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}
