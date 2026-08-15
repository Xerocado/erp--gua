package com.erpagua.api.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato padronizado de erro retornado pela API, independentemente
 * da exceção que originou o problema. Garante que qualquer cliente
 * da API (ex: um futuro frontend) trate erros de forma consistente,
 * sem precisar de lógica específica por endpoint.
 */
public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        List<String> detalhes
) {
    public ErroResponse(int status, String erro, String mensagem) {
        this(LocalDateTime.now(), status, erro, mensagem, List.of());
    }

    public ErroResponse(int status, String erro, String mensagem, List<String> detalhes) {
        this(LocalDateTime.now(), status, erro, mensagem, detalhes);
    }
}
