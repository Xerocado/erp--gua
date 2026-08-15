package com.erpagua.api.entity;

/**
 * Diferencia Pessoa Física de Pessoa Jurídica em {@link Cliente}.
 * Um enum simples foi preferido em vez de herança JPA, mantendo o
 * modelo de dados enxuto para o escopo atual do domínio.
 */
public enum TipoPessoa {
    FISICA,
    JURIDICA
}
