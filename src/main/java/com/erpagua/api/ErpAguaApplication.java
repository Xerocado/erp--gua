package com.erpagua.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação.
 *
 * A anotação {@code @SpringBootApplication} combina três anotações:
 * <ul>
 *   <li>{@code @Configuration} - permite que esta classe defina beans</li>
 *   <li>{@code @EnableAutoConfiguration} - configura automaticamente
 *       componentes com base no classpath (ex: datasource ao detectar
 *       o driver do PostgreSQL)</li>
 *   <li>{@code @ComponentScan} - varre o pacote {@code com.erpagua.api}
 *       e subpacotes em busca de {@code @Component}, {@code @Service},
 *       {@code @Repository}, {@code @Controller} etc.</li>
 * </ul>
 * Por isso toda a estrutura de código-fonte fica sob o pacote raiz
 * {@code com.erpagua.api}; classes fora dele não são detectadas
 * automaticamente pelo component scan.
 */
@SpringBootApplication
public class ErpAguaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ErpAguaApplication.class, args);
    }

}
