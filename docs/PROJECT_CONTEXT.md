# Contexto Tecnico do Projeto

Este documento registra decisoes de produto, arquitetura e evolucao do ERP
Agua. O objetivo e preservar contexto para continuidade do desenvolvimento sem
depender de conhecimento informal.

## Modelo de Negocio

O sistema atende um fluxo recorrente de fornecimento de agua. As entregas sao
registradas individualmente durante o mes e consolidadas posteriormente em uma
cobranca mensal por cliente.

O fechamento mensal e a entidade operacional que representa a cobranca do
periodo. Em uma futura integracao fiscal, esse fechamento devera ser a base para
geracao da nota fiscal, com as datas das entregas incluidas em informacoes
complementares.

## Emitente Fiscal

O emitente da nota fiscal deve ser dado configuravel, nunca fixo no codigo. Essa
decisao evita acoplamento entre a aplicacao e uma pessoa juridica especifica,
permitindo alteracoes futuras de titularidade, regime ou credenciais fiscais.

## Fronteira de Responsabilidade Fiscal

O sistema nao deve inferir regras tributarias. Campos como CFOP, CST, aliquotas,
regime tributario, tipo de nota, obrigatoriedade de certificado digital e
demais dados fiscais dependem de validacao contabil ou documentacao oficial.

Qualquer regra fiscal nova deve ser implementada somente depois de validacao com
contador ou fonte oficial aplicavel.

## Convencoes de Codigo

- Manter Java 21 e Spring Boot 3.3.x.
- Usar UUID como chave primaria.
- Usar BigDecimal para valores monetarios.
- Manter DTOs de request e response separados.
- Nao expor entidades JPA diretamente pela API.
- Concentrar regras de negocio em services.
- Usar repositories apenas para acesso a dados.
- Usar injecao de dependencia via construtor.
- Usar `@Transactional` em operacoes com multiplas escritas relacionadas.
- Usar comentarios em portugues com tom de documentacao tecnica.
- Evitar comentarios em tom de tutorial ou conversa.

## Estado Atual

Modulos implementados:

- Cadastro de clientes PF/PJ.
- Soft delete e reativacao de clientes.
- Registro de entregas.
- Listagem de entregas pendentes.
- Fechamento mensal transacional.
- Contas a receber.
- Registro de pagamento.
- Autenticacao stateless com JWT.
- Seed automatico de usuario administrador.

Pendencias conhecidas:

- Testes automatizados.
- OpenAPI/Swagger.
- Flyway.
- Regras de autorizacao por endpoint.
- Dockerfile da aplicacao.
- Modulo fiscal.

## Ordem Sugerida de Evolucao

1. Base profissional do repositorio.
2. Testes automatizados dos services principais.
3. Documentacao interativa com OpenAPI.
4. Containerizacao completa da API.
5. Flyway e revisao de configuracao de banco.
6. Regras de autorizacao por perfil.
7. Modelagem inicial do modulo fiscal sem integracao externa.
8. Integracao fiscal em ambiente de homologacao.
