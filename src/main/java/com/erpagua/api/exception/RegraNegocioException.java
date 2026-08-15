package com.erpagua.api.exception;

/**
 * Lançada quando uma regra de negócio é violada (ex: documento
 * obrigatório ausente, cadastro duplicado). Genérica o suficiente
 * para ser reutilizada por qualquer módulo da aplicação.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
