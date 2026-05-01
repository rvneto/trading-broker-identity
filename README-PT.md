# Broker Identity API

Microserviço responsável por autenticação, emissão de JWT e gestão de usuários no ecossistema **My Broker B3**. É a âncora de confiança da plataforma — todos os outros serviços dependem dos tokens emitidos aqui.

> Este serviço faz parte de uma série de artigos documentando o ecossistema **My Broker B3**.
> Acompanhe a série completa em [dev.to/rvneto](https://dev.to/rvneto).

---

## Arquitetura e Fluxo

```
[Cliente]
│
│  POST /api/v1/auth/register
│  POST /api/v1/auth/login
▼
[broker-identity-api]
│
├─ 1. Valida credenciais → MySQL (tabela users)
├─ 2. Gera JWT           → { sub, userId, role, exp }
├─ 3. Cria Wallet        → broker-wallet-api (Feign, não-bloqueante)
└─ 4. Retorna JWT        → Cliente

[broker-gateway-api] valida cada requisição downstream usando o mesmo JWT secret
```

---

## Stack Tecnológica

| Tecnologia | Uso |
| :--- | :--- |
| **Java 21** + **Spring Boot 3.5.0** | Core do serviço |
| **Spring Security** + **JJWT 0.12.6** | Autenticação e emissão de JWT |
| **Spring Cloud OpenFeign** | Criação de conta na Wallet no registro |
| **MySQL 8.0** + **Flyway** | Persistência de usuários e versionamento do schema |
| **SpringDoc OpenAPI** | Documentação via Swagger UI |

---

## Endpoints REST

Base URL: `http://localhost:8089/api/v1`

| Método | Endpoint | Auth | Descrição |
| :--- | :--- | :--- | :--- |
| POST | `/auth/register` | Público | Cria usuário + abre conta na Wallet + retorna JWT |
| POST | `/auth/login` | Público | Autentica + retorna JWT |
| GET | `/auth/me` | JWT | Retorna perfil do usuário autenticado |
| GET | `/users/{id}` | JWT (ADMIN) | Busca usuário por ID |
| PATCH | `/users/{id}/status` | JWT (ADMIN) | Ativa, desativa ou suspende usuário |

**Swagger UI**: [http://localhost:8089/swagger-ui.html](http://localhost:8089/swagger-ui.html)

### Estrutura do Token JWT

```json
{
  "sub": "usuario@email.com",
  "userId": "e82b8e13-1df9-41ba-a961-a28a4fe4e38b",
  "role": "ROLE_CLIENT",
  "iat": 1714234567,
  "exp": 1714320967
}
```

### Exemplo de Payload — Registro

```json
{
  "name": "João Silva",
  "email": "joao@broker.com",
  "password": "Senha@123"
}
```

---

## Variáveis de Ambiente

| Variável | Descrição | Padrão |
| :--- | :--- | :--- |
| `DB_HOST` | Host do MySQL | `localhost` |
| `DB_PORT` | Porta do MySQL | `3306` |
| `DB_USER` | Usuário do MySQL | `broker_user` |
| `DB_PASSWORD` | Senha do MySQL | `broker_pass` |
| `JWT_SECRET` | Chave de assinatura JWT (deve ser igual no gateway) | `my-super-secret-key-for-broker-b3-that-is-long-enough` |
| `WALLET_SERVICE_URL` | URL base da Wallet API | `http://localhost:8085` |

---

## Pré-requisitos

Certifique-se de que os seguintes serviços estão rodando:

- MySQL na porta `3306`
- `broker-wallet-api` na porta `8085` (opcional — o registro funciona mesmo se a wallet estiver indisponível)

---

## Rodando com Docker

```bash
docker build -t broker-identity-api .
```

```bash
docker run --network finance-network \
  -e DB_HOST=broker-identity-db \
  -e JWT_SECRET=sua-chave-secreta \
  -e WALLET_SERVICE_URL=http://broker-wallet-api:8085 \
  broker-identity-api
```

---

## Health Check

- Endpoint: `GET /actuator/health`
- Porta: `8089`
