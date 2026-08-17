# ERP Agua API

API REST para gestao operacional e financeira de uma empresa MEI de
fornecimento recorrente de agua. O sistema registra entregas diarias,
consolida cobrancas mensais por cliente e prepara a base de dados para uma
futura integracao fiscal.

> Status: projeto em desenvolvimento, com os modulos principais de cadastro,
> entregas, fechamento mensal, contas a receber e autenticacao ja
> implementados.

## Objetivo

O projeto modela um fluxo de negocio em que as entregas de agua acontecem em
dias especificos do mes e, no mes seguinte, sao consolidadas em uma cobranca
mensal unica por cliente. A nota fiscal futura devera usar o fechamento mensal
como origem dos dados, incluindo as datas das entregas em informacoes
complementares.

O emitente fiscal deve permanecer configuravel. Dados fiscais, regras
tributarias e credenciais de emissao nao devem ser fixados no codigo-fonte.

## Stack Tecnica

- Java 21
- Spring Boot 3.3.4
- Spring Web
- Spring Data JPA / Hibernate
- Spring Security + JWT
- PostgreSQL via Docker Compose
- Bean Validation
- Lombok
- Maven

## Arquitetura

Organizacao em camadas, com separacao clara de responsabilidades:

```text
com.erpagua.api
|-- controller   -> endpoints REST e entrada/saida HTTP
|-- service      -> regras de negocio, transacoes e conversoes Entity/DTO
|-- repository   -> acesso a dados com Spring Data JPA
|-- entity       -> entidades JPA e modelo persistente
|-- dto          -> contratos publicos de request/response
|-- exception    -> excecoes customizadas e tratamento global de erros
|-- security     -> autenticacao JWT e configuracao do Spring Security
`-- config       -> inicializacoes da aplicacao
```

Principais decisoes tecnicas:

- UUID como chave primaria nas entidades.
- DTOs separados para entrada e saida; entidades nao sao expostas diretamente.
- BigDecimal para valores monetarios.
- Soft delete em registros com historico associado.
- Injecao de dependencia via construtor.
- Transacoes explicitas em operacoes com multiplas escritas relacionadas.
- Tratamento global de erros com `@RestControllerAdvice`.
- Autenticacao stateless com JWT.

## Dominio

| Entidade | Responsabilidade |
|---|---|
| `Cliente` | Cadastro de clientes Pessoa Fisica ou Juridica |
| `Entrega` | Registro individual de uma entrega de agua |
| `FechamentoMensal` | Consolidacao mensal das entregas em uma cobranca |
| `Usuario` | Autenticacao e base para controle de acesso |

## Funcionalidades

### Clientes

- Criacao, consulta, listagem, atualizacao e inativacao.
- Reativacao de clientes inativos.
- Validacao condicional de CPF/CNPJ por tipo de pessoa.
- Bloqueio de duplicidade de CPF/CNPJ.

### Entregas

- Registro individual de entregas.
- Uso de valor unitario informado na entrega ou valor padrao do cliente.
- Consulta de entregas pendentes de fechamento por cliente.

### Fechamento Mensal

- Consolidacao das entregas pendentes por cliente, mes e ano.
- Calculo de quantidade de entregas e valor total.
- Bloqueio de fechamento duplicado para o mesmo cliente e periodo.
- Vinculo transacional das entregas ao fechamento gerado.

### Financeiro

- Listagem de contas a receber.
- Registro de pagamento de fechamento mensal.
- Bloqueio de pagamento duplicado.

### Seguranca

- Login com JWT.
- Filtro JWT para autenticacao stateless.
- Usuario administrador criado automaticamente na primeira execucao.
- Estrutura preparada para autorizacao por perfil.

## Fronteira Fiscal

O projeto ainda nao emite NF-e ou NFS-e. O modulo fiscal deve ser tratado como
uma integracao futura baseada em documentacao oficial, ambiente de homologacao
e validacao contabil.

Regras tributarias como CFOP, CST, aliquotas, enquadramento fiscal, tipo de
nota e obrigatoriedade de certificado digital nao devem ser inferidas no codigo.
Qualquer decisao fiscal deve ser validada com contador ou documentacao oficial
da SEFAZ/municipio aplicavel.

## Endpoints Principais

Todas as rotas abaixo, exceto login, exigem o header:

```http
Authorization: Bearer <token>
```

| Metodo | Rota | Descricao |
|---|---|---|
| `POST` | `/api/auth/login` | Autentica usuario e retorna JWT |
| `POST` | `/api/clientes` | Cria cliente |
| `GET` | `/api/clientes` | Lista clientes ativos |
| `GET` | `/api/clientes/{id}` | Busca cliente por ID |
| `PUT` | `/api/clientes/{id}` | Atualiza cliente |
| `DELETE` | `/api/clientes/{id}` | Inativa cliente |
| `PATCH` | `/api/clientes/{id}/ativar` | Reativa cliente |
| `POST` | `/api/entregas` | Registra entrega |
| `GET` | `/api/entregas/pendentes?clienteId={id}` | Lista entregas pendentes |
| `POST` | `/api/fechamentos` | Gera fechamento mensal |
| `GET` | `/api/fechamentos?clienteId={id}` | Lista fechamentos por cliente |
| `GET` | `/api/fechamentos/contas-a-receber` | Lista fechamentos pendentes |
| `PATCH` | `/api/fechamentos/{id}/pagar` | Registra pagamento |

## Execucao Local

### Pre-requisitos

- JDK 21
- Maven
- Docker

### Banco de Dados

```bash
docker compose up -d
```

### Aplicacao

```bash
mvn spring-boot:run
```

A API fica disponivel em:

```text
http://localhost:8080
```

Na primeira execucao, um usuario administrador e criado automaticamente com as
credenciais configuradas em `application.yml` ou por variaveis de ambiente.

### Variaveis de Ambiente

| Variavel | Descricao | Padrao de desenvolvimento |
|---|---|---|
| `DB_USER` | Usuario do PostgreSQL | `postgres` |
| `DB_PASSWORD` | Senha do PostgreSQL | `postgres` |
| `JWT_SECRET` | Chave de assinatura dos tokens JWT | valor local de desenvolvimento |
| `JWT_EXPIRATION_MS` | Validade do token em milissegundos | `86400000` |
| `ADMIN_EMAIL` | E-mail do administrador inicial | `admin@erpagua.com` |
| `ADMIN_SENHA` | Senha do administrador inicial | `admin123` |

## Exemplo de Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@erpagua.com",
    "senha": "admin123"
  }'
```

## Roadmap

- [ ] Testes automatizados com JUnit e Mockito.
- [ ] OpenAPI/Swagger para documentacao interativa da API.
- [ ] Flyway para migrations versionadas.
- [ ] Regras de autorizacao com `@PreAuthorize`.
- [ ] Dockerfile da aplicacao e Compose completo.
- [ ] Modulo fiscal com entidade propria para nota fiscal.
- [ ] Integracao fiscal em ambiente de homologacao.
- [ ] Dashboard e relatorios operacionais.

## Documentacao Tecnica

- [Contexto do projeto](docs/PROJECT_CONTEXT.md)

## Licenca

Distribuido sob a licenca MIT. Consulte [LICENSE](LICENSE).
