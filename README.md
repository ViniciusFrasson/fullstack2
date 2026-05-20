# Desafio Técnico Fullstack2 - JTech

## Sistema TODO List Multi-usuário com Arquitetura Avançada

### Contextualização e Objetivo

A **JTech** busca desenvolvedores frontend experientes capazes de construir aplicações robustas e escaláveis com arquitetura bem definida. Este desafio avalia sua competência em gerenciamento de estado complexo, arquitetura modular e implementação de sistemas multi-usuário.

**Objetivo:** Desenvolver uma aplicação frontend sofisticada que simule um sistema TODO List multi-usuário, demonstrando expertise em arquitetura de componentes, gerenciamento de estado avançado e boas práticas de desenvolvimento.

## Especificações Técnicas

### Requisitos Funcionais

#### Sistema de Autenticação Simulada

1. **Interface de Login**: Tela de autenticação com validação de campos não vazios
2. **Autenticação Mock**: Qualquer combinação válida de usuário/senha redireciona para a aplicação
3. **Persistência de Sessão**: Manter dados do usuário logado no estado global da aplicação

#### Gerenciamento Avançado de Listas

1. **Múltiplas Listas de Tarefas**: Usuário pode criar listas categorizadas (ex: "Trabalho", "Estudos", "Pessoal")
2. **CRUD Completo de Listas**:
   * Criar novas listas com nomes personalizados
   * Renomear listas existentes com validação
   * Excluir listas com confirmação e verificação de dependências
3. **Navegação entre Listas**: Interface intuitiva para alternar entre diferentes listas

#### Sistema Completo de Tarefas

1. **Gerenciamento por Lista**: Cada lista mantém suas próprias tarefas independentemente
2. **CRUD de Tarefas**: Adicionar, editar, remover e marcar tarefas como concluídas dentro de cada lista
3. **Validações Avançadas**: Prevenção de duplicatas, validação de campos obrigatórios

#### Persistência e Navegação

1. **Estado Persistente**: Todo o estado (usuário, listas, tarefas) gerenciado pelo Pinia e persistido
2. **Roteamento**: Vue Router para separar autenticação da aplicação principal
3. **Guards de Rota**: Proteção de rotas para usuários não autenticados


### Stack Tecnológica Obrigatória

* **Framework**: Vue 3 (Composition API)
* **Roteamento**: Vue Router 4
* **Gerenciamento de Estado**: Pinia
* **UI Framework**: Material Design (Vuetify ou biblioteca equivalente)
* **Testes**: Vitest para testes unitários abrangentes
* **TypeScript**: Fortemente recomendado para tipagem robusta

# BACKEND

## Especificações Técnicas

### Requisitos Funcionais

#### Sistema de Autenticação Segura

1. **Registro de Usuários**:
   * Endpoint `POST /auth/register` para cadastro com nome, email e senha
   * Implementação de hash seguro de senhas utilizando bcrypt
   * Validação de unicidade de email
2. **Autenticação JWT**:
   * Endpoint `POST /auth/login` para autenticação e geração de token JWT
   * Implementação de refresh token para segurança aprimorada

#### Gerenciamento de Tarefas com Segurança

1. **CRUD Completo de Tarefas**:
   * `POST /tasks`: Criar tarefa associada ao usuário autenticado
   * `GET /tasks`: Listar exclusivamente tarefas do usuário logado
   * `GET /tasks/{id}`: Buscar tarefa específica com validação de propriedade
   * `PUT /tasks/{id}`: Atualizar tarefa com controle de acesso
   * `DELETE /tasks/{id}`: Remover tarefa com validação de proprietário
2. **Autorização Robusta**: Todas as rotas protegidas por JWT com validação de propriedade dos recursos

### Requisitos Não Funcionais

#### Arquitetura e Design Patterns

1. **Princípios SOLID**: Implementação rigorosa dos cinco princípios em todas as camadas
2. **Arquitetura em Camadas**: Estrutura bem definida (Controller → Service → Repository → Domain)
3. **Injeção de Dependência**: Utilização adequada do Spring Framework para IoC
4. **Exception Handling**: Sistema robusto de tratamento centralizado de exceções

#### Qualidade e Testabilidade

1. **Testes Unitários**: Cobertura completa da camada de serviço com cenários de sucesso e falha
2. **Testes de Integração**: Validação end-to-end dos endpoints com Spring Test
3. **Mocks e Stubs**: Utilização adequada de Mockito para isolamento de dependências

### Stack Tecnológica Obrigatória

* **Linguagem**: Java 17+
* **Framework**: Spring Boot, Spring Security, Spring Validation
* **Persistência**: Spring Data JPA com Hibernate
* **Banco de Dados**: PostgreSQL
* **Segurança**: JWT, BCrypt
* **Testes**: JUnit 5, Mockito, Spring Boot Test

## Critérios de Avaliação

* **Aplicação de SOLID**: Demonstração clara e justificada dos princípios SOLID (critério principal)
* **Qualidade Arquitetural**: Design limpo, modular com separação clara de responsabilidades
* **Cobertura de Testes**: Suite robusta e significativa de testes unitários e de integração
* **Implementação de Segurança**: Autenticação e autorização corretamente implementadas
* **Domínio da Stack**: Utilização avançada e adequada do ecossistema Spring
* **Domínio da Stack**: Utilização avançada das ferramentas do ecossistema Vue.js
* **Modelagem de Dados**: Relacionamento bem definido entre entidades User e Task
* **Documentação Técnica**: README detalhado com justificativas arquiteturais

## Expectativa de Entrega

* **Prazo**: Até 3 dias corridos a partir do recebimento.
* **Formato**: Repositório Git com código-fonte completo e documentação detalhada.

### Estrutura Obrigatória do `README.md`

1. **Visão Geral da Arquitetura**: Descrição detalhada da estrutura e decisões arquiteturais
2. **Stack Tecnológica**: Lista completa com justificativas para cada escolha
3. **Como Rodar Localmente**: Instruções passo a passo para setup e execução
4. **Como Rodar os Testes**: Comandos para executar suite completa de testes
5. **Estrutura de Pastas Detalhada**: Mapeamento completo da organização modular do código
6. **Decisões Técnicas Aprofundadas**: Justificativas detalhadas sobre escolhas arquiteturais, padrões e bibliotecas
7. **Melhorias e Roadmap**: Propostas técnicas para evolução e escalabilidade da aplicação

---

# Implementação — Documentação Técnica

> Tudo abaixo descreve a implementação entregue para os dois apps (`jtech-tasklist-backend` e `jtech-tasklist-frontend`). O detalhamento item-a-item do que foi criado/alterado está em [`RELATORIO_IMPLEMENTACAO.md`](./RELATORIO_IMPLEMENTACAO.md).

## 1. Visão Geral da Arquitetura

O repositório é dividido em dois aplicativos independentes que se comunicam por HTTP/JSON:

```
fullstack2/
├── jtech-tasklist-backend/      # API REST (Spring Boot, Java 21, Hexagonal)
├── jtech-tasklist-frontend/     # SPA (Vue 3 + TypeScript + Vuetify + Pinia)
├── README.md                    # este arquivo
└── RELATORIO_IMPLEMENTACAO.md   # relatório de tudo que foi criado/alterado
```

### Backend — Arquitetura Hexagonal (Ports & Adapters)

```
controllers (adapters/input)
        │            ▲
        ▼            │
   input ports   output ports
        │            ▲
        ▼            │
       use cases (application/core)
        │            ▲
        ▼            │
      domain      adapters/output → repositories, security
```

* **adapters/input/controllers** — REST endpoints. Convertem HTTP em chamadas de use case.
* **adapters/input/protocols** — DTOs validados com Jakarta Validation.
* **application/ports/input** — interfaces dos casos de uso (entrada).
* **application/ports/output** — interfaces dos serviços que o domínio precisa (persistência, hashing, JWT).
* **application/core/usecases** — regras de negócio, com SRP + DIP.
* **application/core/domains** — modelos de domínio puros, sem JPA, com mappers `of(...)`/`toEntity()`.
* **adapters/output** — implementações concretas dos ports de saída (JPA, BCrypt, JJWT).
* **config/usecases** — wiring de IoC: cada use case ganha um `@Bean` que recebe as portas.
* **config/infra** — swagger, security, exceptions, utils.

### Frontend — SPA modular orientada a stores

```
src/
├── plugins/vuetify.ts        # tema, ícones e defaults globais
├── services/                 # axios + módulos de API (auth, taskLists, tasks)
├── stores/                   # Pinia: auth (persistente), taskLists, tasks
├── router/                   # rotas + guards
├── views/                    # LoginView, RegisterView, DashboardView
├── components/               # TaskListSidebar, TaskItem, dialogs (Task, List, Confirm)
├── types/                    # contratos TS compartilhados
└── main.ts                   # bootstrap: pinia (com persistência) + router + vuetify
```

## 2. Stack Tecnológica

### Backend
| Item | Escolha | Justificativa |
|---|---|---|
| Linguagem | **Java 21 (toolchain)** | Records, pattern matching e LTS recente. |
| Framework | **Spring Boot 3.5** | IoC, autoconfig, validation, security, actuator no mesmo ecossistema. |
| Persistência | **Spring Data JPA + Hibernate** | Acelera CRUD sem perder capacidade de consultas customizadas. |
| Banco | **PostgreSQL 16** (dev/hml/prod) + **H2** (test/local) | Postgres como destino real; H2 mantém testes rápidos e isolados. |
| Segurança | **Spring Security + JJWT 0.12** | Filtros stateless, BCrypt para hash, JWT com refresh token. |
| Validação | **Hibernate Validator (Jakarta)** | Bean Validation declarativa. |
| Testes | **JUnit 5 + Mockito + Spring Boot Test** | Unitários isolados + integração com MockMvc. |
| Cobertura | **JaCoCo** | Relatórios HTML/XML após `gradle test`. |
| Docs | **springdoc-openapi 2.6** | OpenAPI 3 + Swagger UI sem boilerplate. |

### Frontend
| Item | Escolha | Justificativa |
|---|---|---|
| Framework | **Vue 3 (Composition API)** | Composição funcional, type-safety nativa. |
| Tipagem | **TypeScript 5** | Contratos fortes entre stores, services e views. |
| Routing | **Vue Router 4** | Lazy-loaded routes + `beforeEach` guards. |
| Estado | **Pinia + pinia-plugin-persistedstate** | Stores tipadas; sessão sobrevive a reloads. |
| UI | **Vuetify 3 + Material Design Icons** | Componentes Material acessíveis e responsivos. |
| HTTP | **Axios** | Interceptors para Bearer token e refresh transparente. |
| Build | **Vite 7** | Dev server + HMR + proxy `/api → :8080`. |
| Testes | **Vitest + @vue/test-utils + jsdom** | Rápidos, com mesmas config do Vite. |

## 3. Como Rodar Localmente

### 3.1. Pré-requisitos
- JDK 21+
- Node.js 20.19+ ou 22.12+
- Docker (opcional, recomendado para PostgreSQL)

### 3.2. Backend
```bash
cd jtech-tasklist-backend

# 1) sobe o PostgreSQL (recomendado)
docker compose -f composer/docker-compose.yml up -d

# 2) roda a aplicação (perfil dev por padrão)
./gradlew bootRun

# alternativa rápida sem Docker: H2 em memória
PROFILE=local ./gradlew bootRun
```

API: <http://localhost:8080> · Swagger: <http://localhost:8080/doc/tasklist/v1/api.html>

Variáveis configuráveis (todas opcionais — têm default):
```
PORT=8080
DS_URL=localhost DS_PORT=5432 DS_DATABASE=tasklist DS_USER=postgres DS_PASS=postgres
JWT_SECRET=<base64 ou string>     # default já vem
JWT_ACCESS_TTL=30                 # minutos
JWT_REFRESH_TTL=7                 # dias
CORS_ALLOWED_ORIGINS=http://localhost:5173
PROFILE=dev|local|hml|prod|test
```

### 3.3. Frontend
```bash
cd jtech-tasklist-frontend
npm install
npm run dev          # http://localhost:5173 (com proxy para o backend em :8080)
```

Para apontar para outro backend, defina `.env.local`:
```
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

## 4. Como Rodar os Testes

### Backend
```bash
cd jtech-tasklist-backend
./gradlew test                  # JUnit 5 + Mockito + integração com H2
./gradlew test jacocoTestReport # gera relatório em build/reports/jacoco/
```

Cobertura atual contempla:
- **Unitários (Mockito):** `RegisterUserUseCase`, `AuthenticateUserUseCase`, `CreateTaskUseCase`, `UpdateTaskUseCase`, `UpdateTasklistUseCase`, `DeleteTasklistUseCase`.
- **Integração (MockMvc, perfil `test` com H2):** `AuthControllerIT`, `TasklistAndTaskFlowIT` (fluxo completo register → login → CRUD listas/tasks → autorização cruzada entre usuários).

### Frontend
```bash
cd jtech-tasklist-frontend
npm run test:unit       # roda uma vez
npm run test:watch      # modo watch
npm run type-check      # vue-tsc
```

Testes existentes:
- **Stores:** `auth.spec.ts`, `taskLists.spec.ts`, `tasks.spec.ts` (mocks dos services).
- **Componentes:** `TaskItem.spec.ts` (com Vuetify real montado).

## 5. Estrutura de Pastas Detalhada

### Backend
```
jtech-tasklist-backend/
├── build.gradle
├── settings.gradle
├── composer/docker-compose.yml          # Postgres + pgAdmin
├── src/main/java/br/com/jtech/tasklist/
│   ├── StartTasklist.java
│   ├── adapters/
│   │   ├── input/
│   │   │   ├── controllers/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── MeController.java
│   │   │   │   ├── TasklistController.java
│   │   │   │   ├── CreateTasklistController.java    # endpoint original mantido
│   │   │   │   └── TaskController.java
│   │   │   └── protocols/
│   │   │       ├── AuthRequest / AuthResponse / RefreshTokenRequest
│   │   │       ├── RegisterRequest / UserResponse
│   │   │       ├── TasklistRequest / TasklistResponse / RenameTasklistRequest
│   │   │       └── TaskRequest / TaskResponse
│   │   └── output/
│   │       ├── CreateTasklistAdapter.java           # implementação reaproveitada
│   │       ├── TasklistPersistenceAdapter.java
│   │       ├── TaskPersistenceAdapter.java
│   │       ├── UserPersistenceAdapter.java
│   │       ├── security/
│   │       │   ├── BCryptPasswordEncoderAdapter.java
│   │       │   └── JwtProviderAdapter.java
│   │       └── repositories/
│   │           ├── TasklistRepository.java
│   │           ├── TaskRepository.java
│   │           ├── UserRepository.java
│   │           └── entities/
│   │               ├── TasklistEntity.java
│   │               ├── TaskEntity.java
│   │               └── UserEntity.java
│   ├── application/
│   │   ├── core/
│   │   │   ├── domains/        # Tasklist, Task, User, AuthToken
│   │   │   └── usecases/       # 10 use cases (auth + tasklists + tasks)
│   │   └── ports/
│   │       ├── input/          # interfaces dos casos de uso
│   │       └── output/         # interfaces de persistência, hashing, JWT
│   └── config/
│       ├── infra/
│       │   ├── exceptions/     # ApiError + BusinessException + 4 subtipos
│       │   ├── security/       # SecurityConfig, JwtAuthenticationFilter, AuthenticatedUser
│       │   ├── swagger/        # OpenAPI30Configuration (mantido)
│       │   └── utils/          # GlobalExceptionHandler, GenId, Jsons, ReadyEventListener
│       └── usecases/           # @Configuration que injeta cada use case
└── src/test/...                # unit + integration tests
```

### Frontend
```
jtech-tasklist-frontend/
├── package.json
├── vite.config.ts                # proxy /api → :8080, plugin Vuetify
├── vitest.config.ts
├── env.d.ts                      # tipa import.meta.env
├── index.html
└── src/
    ├── main.ts                   # Pinia + Persisted State + Vuetify + Router
    ├── App.vue                   # shell com v-app/v-main
    ├── plugins/
    │   └── vuetify.ts            # tema light/dark, ícones MDI, defaults
    ├── router/
    │   └── index.ts              # rotas + guards (requiresAuth, public)
    ├── services/
    │   ├── http.ts               # axios + interceptors + refresh transparente
    │   ├── authApi.ts
    │   ├── taskListApi.ts
    │   └── taskApi.ts
    ├── stores/
    │   ├── auth.ts               # session persistida (localStorage)
    │   ├── taskLists.ts
    │   └── tasks.ts
    ├── views/
    │   ├── LoginView.vue
    │   ├── RegisterView.vue
    │   └── DashboardView.vue
    ├── components/
    │   ├── TaskListSidebar.vue
    │   ├── TaskItem.vue
    │   ├── TaskListFormDialog.vue
    │   ├── TaskFormDialog.vue
    │   └── ConfirmDialog.vue
    └── types/index.ts
```

## 6. Decisões Técnicas Aprofundadas

### 6.1. SOLID em camadas reais
- **SRP** — cada use case faz uma única coisa (`CreateTaskUseCase`, `UpdateTaskUseCase`, `ToggleCompletion` separado em método dedicado). Controllers só traduzem HTTP; adapters só conversam com infra.
- **OCP** — adicionar um novo storage ou um novo `PasswordEncoder` significa criar um adapter novo; nenhum use case muda.
- **LSP** — os adapters implementam contratos sem alterar semântica (ex.: `BCryptPasswordEncoderAdapter` é intercambiável por qualquer `PasswordEncoderOutputGateway`).
- **ISP** — interfaces granulares (`CreateTasklistInputGateway`, `FindTasklistInputGateway`, `UpdateTasklistInputGateway`, `DeleteTasklistInputGateway`) em vez de uma única `TasklistService`.
- **DIP** — use cases dependem só de ports (interfaces). `JwtProviderOutputGateway` mantém o domínio livre de JJWT; `PasswordEncoderOutputGateway` livre de Spring Security.

### 6.2. Segurança
- BCrypt com strength **12** (custo configurado em `SecurityConfig`).
- JWT assinado com HMAC-SHA via JJWT 0.12, claims `iss`, `sub`, `typ` (access/refresh), `email`, `name`.
- `JwtAuthenticationFilter` extrai `Bearer`, valida emissor + assinatura + tipo, popula `SecurityContext` com `AuthenticatedUser` (id, email, name).
- **Refresh token explícito** em `/api/v1/auth/refresh`, com tipo distinto (access ≠ refresh) para impedir reutilização cruzada.
- Toda rota protegida valida ownership: `findByIdAndOwner` no repositório garante que A não acessa recurso de B (testado em `TasklistAndTaskFlowIT.user_cannot_access_other_users_resources`).
- CORS configurado por variável `CORS_ALLOWED_ORIGINS`.

### 6.3. Validações e regras de negócio
- **Listas:** `(owner_id, name)` único (case-insensitive), com índice declarado na entidade. Renomear permite trocar caixa do mesmo nome.
- **Tarefas:** `(owner_id, tasklist_id, title)` único, com índice. Mover tarefa entre listas valida duplicata na lista destino.
- **Exclusão de lista com tarefas** → `409 Conflict` com mensagem indicando quantidade. `?cascade=true` confirma a remoção em cascata (regra explícita "verificação de dependências").

### 6.4. Tratamento de erros
`GlobalExceptionHandler` (em `config/infra/utils`) cobre:
- `ResourceNotFoundException` → 404
- `ResourceConflictException` → 409
- `UnauthorizedException` → 401
- `InvalidInputException` → 400
- `BusinessException` (fallback) → 422
- `MethodArgumentNotValidException` → 400 com `subErrors` campo-a-campo
- `HttpMessageNotReadableException` → 400 (JSON malformado)
- `Exception` (fallback) → 500 com log

### 6.5. Frontend — decisões
- **Pinia composition setup stores** mantêm a tipagem completa e expõem refs/computeds diretamente.
- `pinia-plugin-persistedstate` apenas para `auth.session` + `auth.user` e `taskLists.activeId` — listas e tarefas vêm sempre do servidor (fonte da verdade).
- Interceptor de Axios resolve **refresh automático** em 401 antes de devolver o erro, e desloga + redireciona ao expirar o refresh token.
- Componentes de diálogo (`TaskListFormDialog`, `TaskFormDialog`, `ConfirmDialog`) expõem `setError`/`show`/`hide` via `defineExpose`, mantendo o estado local isolado da view.
- Validação client-side dupla: regras Vuetify + `isDuplicate` da store, com a API ainda decidindo a verdade final (defesa em camadas).
- Vue Router `beforeEach` aplica o guard único: rotas `requiresAuth` exigem `auth.isAuthenticated`; `login`/`register` redirecionam para o dashboard se já autenticado.

## 7. Endpoints Principais

| Método | Endpoint | Descrição | Auth |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Cria usuário (hash BCrypt) | público |
| POST | `/api/v1/auth/login` | Retorna access + refresh JWT | público |
| POST | `/api/v1/auth/refresh` | Gera novo par de tokens | público |
| GET  | `/api/v1/me` | Dados do usuário autenticado | Bearer |
| GET/POST | `/api/v1/tasklists` | Lista/cria listas do usuário | Bearer |
| GET/PUT/DELETE | `/api/v1/tasklists/{id}` | Detalhe, rename, exclusão (`?cascade=true`) | Bearer |
| GET/POST | `/api/v1/tasks` | Lista (`?tasklistId=`) / cria tarefa | Bearer |
| GET/PUT/DELETE | `/api/v1/tasks/{id}` | Detalhe, edit, remove | Bearer |
| PATCH | `/api/v1/tasks/{id}/toggle` | Alterna conclusão | Bearer |

Documentação interativa: <http://localhost:8080/doc/tasklist/v1/api.html>

## 8. Melhorias e Roadmap

1. **Migrações com Flyway/Liquibase** — substituir `ddl-auto: update` em ambientes não-dev.
2. **Compartilhamento de listas entre usuários** (member-of/role) para uso em equipe.
3. **Marcação por prioridade/tags/datas** com filtros no UI.
4. **Eventos de domínio** (publicação Spring Events ou Outbox) para notificações.
5. **Rate-limit no login** (bucket4j) e bloqueio progressivo após N tentativas.
6. **Auditoria** (`@CreatedBy`/`@LastModifiedBy` via `@EnableJpaAuditing`).
7. **E2E** com Playwright/Cypress cobrindo o fluxo register → CRUD completo.
8. **CI** (GitHub Actions): `./gradlew test` + `npm run test:unit && build` em PRs.
9. **PWA / offline-first** no frontend com IndexedDB sync.
10. **Observabilidade** — Micrometer + OpenTelemetry para tracing distribuído.
