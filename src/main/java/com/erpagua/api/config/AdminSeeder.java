package com.erpagua.api.config;

import com.erpagua.api.entity.PerfilUsuario;
import com.erpagua.api.entity.Usuario;
import com.erpagua.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Executado automaticamente uma única vez após a inicialização da
 * aplicação, criando um usuário administrador padrão caso ainda não
 * exista nenhum usuário cadastrado.
 *
 * Resolve a dependência circular entre autenticação obrigatória e a
 * necessidade de pelo menos um usuário para realizar o primeiro
 * login. Execuções subsequentes não duplicam nem recriam o usuário,
 * já que a criação só ocorre quando a tabela está vazia.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.seed.email}")
    private String adminEmail;

    @Value("${admin.seed.senha}")
    private String adminSenha;

    public AdminSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return; // já existe ao menos um usuário cadastrado
        }

        Usuario admin = Usuario.builder()
                .email(adminEmail)
                .senha(passwordEncoder.encode(adminSenha))
                .nome("Administrador")
                .perfil(PerfilUsuario.ADMINISTRADOR)
                .build();

        usuarioRepository.save(admin);

        System.out.println("========================================");
        System.out.println("Usuário administrador criado automaticamente:");
        System.out.println("Email: " + adminEmail);
        System.out.println("IMPORTANTE: a senha padrão deve ser substituída em ambientes reais.");
        System.out.println("========================================");
    }
}
