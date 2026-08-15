package com.erpagua.api.exception;

import java.util.UUID;

/**
 * Lançada quando um fechamento mensal não é encontrado pelo
 * identificador informado.
 */
public class FechamentoMensalNaoEncontradoException extends RuntimeException {

    public FechamentoMensalNaoEncontradoException(UUID id) {
        super("Fechamento mensal não encontrado com id: " + id);
    }
}
