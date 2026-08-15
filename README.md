# ERP Água — API

API REST para gestão de uma empresa MEI de fornecimento de água, desenvolvida
como projeto de estudo com padrão de qualidade voltado para uso real e
portfólio profissional.

O sistema modela um domínio de negócio específico: entregas de água
registradas dia a dia e consolidadas em fechamentos mensais, que geram
cobranças e, futuramente, notas fiscais eletrônicas (NF-e).

## Stack técnica

- **Java 21** + **Spring Boot 3.3**
- **Spring Data JPA** / Hibernate
- **Spring Security** + **JWT** (autenticação stateless)
- **PostgreSQL** (via Docker Compose em desenvolvimento)
- **Bean Validation**, **Lombok**
- **Maven**

## Arquitetura

Organização em camadas, com separação clara de responsabilidades:

```
com.erpagua.api
├── controller   → expõe a API REST (entrada/saída HTTP)
├── service      → regras de negócio e orquestração
├── repository   → acesso a dados (Spring Data JPA)
├── entity       → mapeamento objeto-relacional (tabelas do banco)
├── dto          → contratos de entrada e saída da API
├── exception    → exceções customizadas e tratamento centralizado de erros
├── security     → autenticação/autorização (JWT, Spring Security)
└── config       → configurações e inicializações da aplicação
```

Principais decisões de design:

- **DTOs de request/response separados por caso de uso** — entidades nunca
  são expostas diretamente pela API.
- **Soft delete** em vez de exclusão física para registros com histórico
  associado (clientes, por exemplo).
- **Injeção de dependência via construtor** em toda a aplicação.
- **Autenticação stateless via JWT**, com filtro de segurança dedicado e
  usuário administrador provisionado automaticamente na primeira execução.
- **Transações explícitas** (`@Transactional`) em operações que envolvem
  múltiplas escritas relacionadas, garantindo atomicidade.

## Domínio modelado

| Entidade | Responsabilidade |
|---|---|
| `Cliente` | Cadastro de clientes (Pessoa Física ou Jurídica) |
| `Entrega` | Registro individual de uma entrega de água |
| `FechamentoMensal` | Consolidação mensal das entregas de um cliente em uma cobrança |
| `Usuario` | Autenticação e controle de acesso |

## Funcionalidades implementadas

- **Clientes**: CRUD completo, com reativação (soft delete)
- **Entregas**: registro individual e consulta de pendências por cliente
- **Fechamento mensal**: consolidação de entregas em cobrança, com bloqueio
  de fechamento duplicado por período
- **Financeiro**: controle de contas a receber, registro de pagamento
- **Autenticação**: login com JWT, autorização baseada em perfil

## Como executar localmente

### Pré-requisitos

- JDK 21
- Maven
- Docker (para o PostgreSQL local)

### Passos

1. Iniciar o banco de dados:
   ```
   docker compose up -d
   ```
2. Executar a aplicação:
   ```
   mvn spring-boot:run
   ```
3. A API sobe em `http://localhost:8080`.

Na primeira execução, um usuário administrador é criado automaticamente
(credenciais configuráveis via variáveis de ambiente `ADMIN_EMAIL` e
`ADMIN_SENHA` — ver `application.yml`). A autenticação ocorre em
`POST /api/auth/login`, retornando um token JWT usado nas demais requisições
via header `Authorization: Bearer <token>`.

### Variáveis de ambiente relevantes

| Variável | Descrição | Padrão (dev) |
|---|---|---|
| `DB_USER` / `DB_PASSWORD` | Credenciais do PostgreSQL | `postgres` / `postgres` |
| `JWT_SECRET` | Chave de assinatura dos tokens JWT | valor de desenvolvimento (não usar em produção) |
| `JWT_EXPIRATION_MS` | Validade do token, em milissegundos | 86400000 (24h) |
| `ADMIN_EMAIL` / `ADMIN_SENHA` | Credenciais do usuário administrador inicial | `admin@erpagua.com` / `admin123` |

## Roadmap

- [ ] Cadastro de produtos/serviços
- [ ] Emissão de NF-e (integração com API fiscal a definir)
- [ ] Testes automatizados (JUnit/Mockito)
- [ ] Migrations versionadas com Flyway
- [ ] Frontend em React
