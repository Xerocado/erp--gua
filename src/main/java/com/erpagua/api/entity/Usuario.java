package com.erpagua.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Representa um usuário do sistema, responsável por autenticação.
 *
 * A entidade implementa {@link UserDetails} diretamente, em vez de
 * depender de uma classe adaptadora intermediária entre o modelo de
 * domínio e o contrato exigido pelo Spring Security. Essa escolha
 * reduz uma camada para o volume atual de responsabilidades da
 * entidade; caso o modelo de usuário cresça em complexidade, a
 * separação pode ser reavaliada.
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario implements UserDetails {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Hash da senha, gerado com BCrypt. A senha em texto puro nunca
     * é persistida; ver {@code AdminSeeder} para o ponto de criação
     * do usuário administrador inicial.
     */
    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PerfilUsuario perfil;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.dataCriacao = LocalDateTime.now();
        this.ativo = true;
    }

    // ---------- Métodos exigidos pela interface UserDetails ----------

    /**
     * O Spring Security utiliza "authorities" nas checagens de
     * autorização, como {@code @PreAuthorize("hasRole('ADMINISTRADOR')")}.
     * O prefixo {@code ROLE_} é uma convenção exigida pelo framework
     * para autorização baseada em papel/perfil.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    /**
     * O Spring Security trata "username" como identificador genérico
     * de login; nesta aplicação, esse papel é preenchido pelo e-mail.
     */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }
}
