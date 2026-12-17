# SCP — Sistema de Controle de Ponto

Sistema full-stack de controle de ponto eletrônico, gestão de jornadas, apuração diária com tolerâncias legais, banco de horas, espelho de ponto e fluxo de solicitações de ajuste ou ausência em duas alçadas (**Gestor** → **RH**).

---

## Stack Tecnológica

- **Backend (`scp-api`):** Java 21, Spring Boot 3.3.13, Spring Data JPA / Hibernate, Bean Validation, Springdoc OpenAPI (Swagger UI)
- **Frontend (`scp-web`):** Angular 22 (Standalone Components + Signals), TypeScript, Nginx
- **Banco de Dados:** PostgreSQL 16 (via Docker) e H2 em memória para execução dos testes automatizados
- **Testes:** JUnit 5 + Mockito + Spring MockMvc (backend) e Vitest (frontend)
- **Infraestrutura:** Docker e Docker Compose

---

## Arquitetura do Projeto

O backend (`scp-api`) segue os princípios de **Arquitetura Limpa**, separando responsabilidades de fora para dentro:

```text
developer-env/
├── docker-compose.yml               # Orquestração PostgreSQL + Backend + Frontend
├── scp-api/                         # API REST (Java 21 / Spring Boot)
│   ├── Dockerfile                   # Build multi-stage com usuário não-root (appuser)
│   ├── pom.xml
│   └── src/
│       ├── main/java/br/com/scp/
│       │   ├── domain/              # Entidades puras, enums, exceções e interfaces de repositório
│       │   ├── application/         # Services (regras/casos de uso), DTOs (records) e Ports
│       │   ├── infrastructure/      # JPA Entities, Repositories, JWT/PBKDF2, Beans e Seed
│       │   └── presentation/        # Controllers REST e GlobalExceptionHandler
│       └── test/java/br/com/scp/    # Testes de integração + testes unitários por service
└── scp-web/                         # Interface Web (Angular 22 + Nginx)
    ├── Dockerfile
    ├── nginx.conf
    └── src/app/
        ├── core/                    # Models, ApiService, AuthService, Guards, Interceptor e Utils
        ├── features/                # Login, Ponto, Espelho, Solicitações e Gestão RH
        └── shared/                  # Navbar
```

---

## Pré-requisitos

- **Docker** e **Docker Compose** instalados e em execução
- *(Opcional, para rodar fora do Docker)* Java 21 + Maven 3.9+ e Node.js 22+

---

## Como Executar com Docker (Recomendado)

Na raiz do projeto (`developer-env/`):

```bash
docker compose up -d --build
```

Esse comando sobe os 3 serviços:

| Serviço | Container | Porta | Descrição |
| --- | --- | --- | --- |
| `postgres` | `scp-postgres` | `5432` | PostgreSQL 16 (`scp_db`, usuário `scp_user`, volume `scp_pgdata`) |
| `backend` | `scp-api` | `8080` | API REST Spring Boot + Swagger UI |
| `frontend` | `scp-web` | `4200` | Aplicação Angular servida via Nginx |

Para acompanhar os logs ou encerrar os containers:

```bash
docker compose logs -f
docker compose down
```

### URLs de Acesso

- **Aplicação Web:** http://localhost:4200
- **API Base URL:** http://localhost:8080/api
- **Swagger UI (Documentação Online):** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## Credenciais de Demonstração (Seed Inicial)

Ao iniciar com o banco vazio (`scp.seed.enabled=true`, padrão), o `DataInitializer` cria automaticamente uma jornada padrão (`Comercial 8h`) e três usuários (todos com senha **`123456`**):

| Perfil | Login | Senha | Nome |
| --- | --- | --- | --- |
| `FUNCIONARIO` | `ana.souza` | `123456` | Ana Beatriz Souza |
| `GESTOR` | `carlos.lima` | `123456` | Carlos Eduardo Lima |
| `RH` | `mariana.costa` | `123456` | Mariana Costa |

---

## Autenticação, Segurança e Tratamento de Erros

- **Senhas:** armazenadas com *salt* aleatório por usuário (`SecureRandom`, 24 bytes) e derivação **`PBKDF2WithHmacSHA256`** (65.536 iterações, 256 bits) com comparação em tempo constante (`Pbkdf2PasswordHasher`).
- **Tokens:** autenticação *stateless* com JWT assinado via **`HMAC-SHA256`** (`HmacJwtTokenProvider`) e controle de acesso por perfil (`PerfilAuthorizationInterceptor` / `@RequerPerfil`).
- **Tratamento de Exceções:** `GlobalExceptionHandler` (`@RestControllerAdvice`) e `JwtAuthFilter` padronizam todas as respostas de erro em `ApiErrorResponse` (`timestamp`, `status`, `error`, `message`, `path`, `fieldErrors`) com códigos HTTP semânticos:
  - `400 Bad Request` — validação de campos (`Bean Validation`) ou JSON/parâmetro inválido
  - `401 Unauthorized` — token ausente, expirado, inválido ou credenciais incorretas
  - `403 Forbidden` — usuário autenticado sem permissão para o recurso/alçada
  - `404 Not Found` — entidade não encontrada
  - `409 Conflict` — duplicidade de registro ou violação de integridade
  - `422 Unprocessable Entity` — violação de regra de negócio (ex.: marcação duplicada no dia, auto-decisão)

---

## Principais Endpoints da API

| Recurso | Métodos | Descrição |
| --- | --- | --- |
| `/api/auth` | `POST /login`, `GET /me`, `POST /redefinir-senha/{usuarioId}` | Autenticação JWT e senha |
| `/api/jornadas` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` | CRUD completo de jornadas de trabalho (RH) |
| `/api/funcionarios` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `PATCH /{id}/inativar` | Cadastro, consulta, atualização e inativação lógica (RH) |
| `/api/usuarios` | `POST`, `GET`, `GET /{id}`, `PATCH /{id}/inativar` | Gestão de acessos vinculados (RH) |
| `/api/marcacoes` | `POST`, `GET`, `GET /{id}` | Registro de batida com emissão de comprovante |
| `/api/espelhos/{funcionarioId}` | `GET` (`?inicio=YYYY-MM-DD&fim=YYYY-MM-DD`) | Consolidação do espelho de ponto e banco de horas |
| `/api/solicitacoes` | `POST`, `GET`, `GET /{id}`, `POST /{id}/decisao` | Solicitações de ajuste/ausência e aprovação (Gestor / RH) |

---

## Testes Automatizados

### Backend (`scp-api`) — 54 testes
Inclui `ScpApiIntegrationTest` (4 testes de integração ponta a ponta com `MockMvc` e H2) e 9 suítes unitárias (JUnit 5 + Mockito), uma para cada service da camada `application`:
- `ApuracaoDiariaServiceTest` (8)
- `AuthServiceTest` (8)
- `BancoHorasServiceTest` (5)
- `EspelhoPontoServiceTest` (3)
- `FuncionarioServiceTest` (6)
- `JornadaServiceTest` (5)
- `MarcacaoServiceTest` (5)
- `SolicitacaoServiceTest` (6)
- `UsuarioServiceTest` (4)

Para executar:
```bash
# Com Maven instalado localmente
mvn -f scp-api/pom.xml test

# Ou via container Docker (sem precisar instalar Maven/Java localmente)
docker run --rm -v "$(pwd)/scp-api:/app" -w /app maven:3.9-eclipse-temurin-21-alpine mvn test
```

### Frontend (`scp-web`) — 15 testes
Suíte Vitest cobrindo `ApiService`, `AuthService`, `authGuard`, `rhGuard`, `authInterceptor`, `formatarDataLocalIso` e `App`:
```bash
# Com Node instalado localmente
cd scp-web && npm test -- --watch=false

# Ou via container Docker
docker run --rm -v "$(pwd)/scp-web:/app" -w /app node:22-slim npm test -- --watch=false
```

---

## Variáveis de Ambiente Principais

| Variável | Padrão (`application.yml` / `docker-compose.yml`) | Descrição |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | Porta HTTP da API |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://postgres:5432/scp_db` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `scp_user` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `scp_password` | Senha do banco |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Origens permitidas no CORS |
| `scp.security.jwt-secret` | Chave padrão de desenvolvimento | Segredo HMAC-SHA256 para assinatura JWT |
| `scp.security.jwt-expiration-seconds` | `28800` | Tempo de expiração do token (8h) |
