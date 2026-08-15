package com.erpagua.api.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Objeto de valor embutido (não possui tabela própria); seus campos
 * são mapeados como colunas na tabela da entidade que o utiliza
 * (atualmente apenas {@link Cliente}).
 *
 * Endereço não possui ciclo de vida independente do cliente ao qual
 * pertence, portanto não há necessidade de uma entidade própria com
 * relacionamento {@code @OneToMany}. Caso o domínio evolua para
 * suportar múltiplos endereços por cliente (ex: cobrança e entrega),
 * esse é o ponto de extração natural.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Endereco {

    private String logradouro;
    private String numero;
    private String bairro;
    private String cidade;
    private String estado; // UF, ex: "RJ"
    private String cep;
}
