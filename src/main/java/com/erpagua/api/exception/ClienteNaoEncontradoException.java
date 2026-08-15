package com.erpagua.api.exception;

import java.util.UUID;

/**
 * Lançada quando um cliente não é encontrado pelo identificador
 * informado. Estende {@code RuntimeException} (unchecked) para não
 * exigir a declaração de {@code throws} em cada método - padrão
 * comum em aplicações Spring.
 */
public class ClienteNaoEncontradoException extends RuntimeException {

    public ClienteNaoEncontradoException(UUID id) {
        super("Cliente não encontrado com id: " + id);
    }
}
