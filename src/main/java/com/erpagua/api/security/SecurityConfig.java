package com.erpagua.api.security;

import com.erpagua.api.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuração central de autenticação e autorização com Spring
 * Security. As principais decisões de cada bean estão documentadas
 * individualmente.
 *
 * {@code @EnableMethodSecurity} habilita o uso de anotações como
 * {@code @PreAuthorize("hasRole('ADMINISTRADOR')")} diretamente em
 * métodos de controllers e services, para autorização granular.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UsuarioRepository usuarioRepository;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, UsuarioRepository usuarioRepository) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Define como o Spring Security localiza um usuário pelo
     * "username" (o e-mail, nesta aplicação). Como {@code Usuario}
     * já implementa {@code UserDetails} diretamente, nenhuma
     * conversão adicional é necessária.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
    }

    /**
     * BCrypt: algoritmo de hash de senha padrão do mercado para esse
     * tipo de uso - inclui "salt" automático (evita que senhas iguais
     * gerem o mesmo hash) e é propositalmente lento, dificultando
     * ataques de força bruta.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Define QUAIS rotas exigem autenticação e como a aplicação lida
     * com sessão (ou a falta dela).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protege contra ataques que exploram cookies de sessão
                // de navegador. APIs stateless que usam token no header não
                // dependem dessa proteção.
                .csrf(csrf -> csrf.disable())

                // STATELESS: o Spring nunca cria nem usa HttpSession. Cada
                // requisição precisa se autenticar sozinha via o token JWT.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // Login precisa ser público para permitir a emissão
                        // inicial do token JWT.
                        .requestMatchers("/api/auth/**").permitAll()
                        // Rotas reservadas para documentação OpenAPI/Swagger.
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Todo o resto exige autenticação
                        .anyRequest().authenticated()
                )

                .authenticationProvider(authenticationProvider())

                // O filtro de JWT roda antes do filtro padrão de
                // usuário/senha do Spring Security, já que a aplicação
                // não utiliza o fluxo tradicional de login por formulário.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
