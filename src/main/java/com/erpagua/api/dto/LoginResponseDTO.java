package com.erpagua.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payload de saída retornado após autenticação bem-sucedida,
 * contendo o token JWT e informações básicas do usuário.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {

    private String token;
    private String nome;
    private String email;
    private String perfil;
}
