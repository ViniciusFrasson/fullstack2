# Relatório de Implementação — Versão Amigável

> Este relatório foi escrito de forma simples, pensando em quem está começando no desenvolvimento. Não precisa decorar nomes técnicos — leia como se fosse uma história do que foi construído.

---

## 1. O que esse projeto é, em uma frase

Um sistema de **lista de tarefas (TODO List)** onde **vários usuários** podem ter contas, criar **listas categorizadas** (Trabalho, Estudos, Pessoal…) e adicionar **tarefas** dentro de cada lista.

## 2. Por que ele tem duas pastas?

Toda aplicação web moderna geralmente tem duas partes:

| Parte | Pasta | O que faz |
|---|---|---|
| **Backend** | `jtech-tasklist-backend/` | É o "cérebro". Guarda dados no banco, valida regras de negócio e fala com o banco PostgreSQL. Feito em **Java com Spring Boot**. |
| **Frontend** | `jtech-tasklist-frontend/` | É a "cara". É a tela que o usuário vê e clica no navegador. Feito em **Vue 3 com Vuetify** (Material Design). |

Eles **conversam entre si** pela internet usando **HTTP + JSON** (basicamente pacotinhos de dados de um lado pro outro).

```
┌────────────────┐      HTTP/JSON       ┌────────────────┐      SQL      ┌──────────────┐
│   Navegador    │ ───────────────────▶ │     Backend    │ ───────────▶  │  PostgreSQL  │
│ (Frontend Vue) │ ◀─────────────────── │  (Spring Boot) │ ◀───────────  │   ou H2      │
└────────────────┘    JSON com tarefas  └────────────────┘   tabelas    └──────────────┘
```

---

## 3. O que o usuário consegue fazer

Funcionalidades entregues no sistema:

- ✅ Criar uma conta (cadastro com e-mail e senha)
- ✅ Fazer login (a senha é guardada criptografada com BCrypt)
- ✅ Continuar logado mesmo depois de fechar a aba (a sessão fica salva no navegador)
- ✅ Criar várias listas de tarefas (ex.: "Trabalho", "Estudos", "Pessoal")
- ✅ Renomear ou excluir uma lista
- ✅ Adicionar tarefas dentro de uma lista
- ✅ Marcar tarefa como concluída (vira riscada)
- ✅ Editar ou excluir tarefas
- ✅ Filtrar por "Todas / Pendentes / Concluídas"
- ✅ Sistema bloqueia listas com nomes repetidos e tarefas com títulos repetidos na mesma lista
- ✅ Cada usuário só vê os próprios dados (ninguém vê as listas de outra pessoa)

---

## 4. O Backend (parte do servidor) — o que tem lá dentro

### 4.1. A ideia geral

O backend foi organizado em uma "**arquitetura hexagonal**". Não se assuste com o nome — é só uma forma de **separar bem** as responsabilidades:

- O código que decide **regras de negócio** (ex.: "não pode haver duas listas com mesmo nome") fica **separado** do código que sabe falar com banco de dados.
- Isso facilita trocar o banco depois (ex.: trocar PostgreSQL por outro) sem mexer nas regras.

Pense como uma cebola com camadas:

```
     ┌─────────────────────────────────────────┐
     │   1. Controllers (recebem requisições)  │
     │   ┌───────────────────────────────────┐ │
     │   │   2. Use Cases (regras de negócio)│ │
     │   │   ┌─────────────────────────────┐ │ │
     │   │   │   3. Domínio (entidades)    │ │ │
     │   │   └─────────────────────────────┘ │ │
     │   └───────────────────────────────────┘ │
     │   4. Adapters (banco, JWT, BCrypt)      │
     └─────────────────────────────────────────┘
```

### 4.2. O que foi criado, agrupado por funcionalidade

#### 🔐 Autenticação (login, registro, JWT)

Sistema completo de login com tokens JWT (uma "chave de acesso" que o frontend envia em cada requisição).

| Arquivo | O que faz |
|---|---|
| `AuthController.java` | Recebe as requisições de `/register`, `/login`, `/refresh` |
| `RegisterUserUseCase.java` | Lógica de criar conta (valida campos, encripta senha, salva) |
| `AuthenticateUserUseCase.java` | Lógica de validar login e gerar tokens |
| `JwtProviderAdapter.java` | Cria e valida os tokens JWT (com biblioteca JJWT) |
| `BCryptPasswordEncoderAdapter.java` | Encripta senhas com BCrypt (criptografia de senhas) |
| `JwtAuthenticationFilter.java` | Verifica o token JWT em cada requisição |
| `SecurityConfig.java` | Configurações de segurança (quem pode acessar o quê) |
| `AuthenticatedUser.java` | Representa o usuário logado em memória |

#### 📋 Listas de tarefas

| Arquivo | O que faz |
|---|---|
| `TasklistController.java` | Endpoints para listar, renomear e excluir listas |
| `CreateTasklistController.java` | Endpoint para criar lista nova *(existia, foi estendido)* |
| `FindTasklistUseCase.java` | Buscar listas do usuário |
| `UpdateTasklistUseCase.java` | Renomear lista (com checagem de nome duplicado) |
| `DeleteTasklistUseCase.java` | Excluir lista (avisa se tem tarefas dentro) |
| `TasklistPersistenceAdapter.java` | Conversa com o banco para salvar/buscar listas |

#### ✅ Tarefas

| Arquivo | O que faz |
|---|---|
| `TaskController.java` | Endpoints para CRUD de tarefas + toggle de conclusão |
| `CreateTaskUseCase.java` | Criar tarefa (valida título único na lista) |
| `FindTaskUseCase.java` | Buscar tarefas do usuário |
| `UpdateTaskUseCase.java` | Editar tarefa (ou marcar como concluída) |
| `DeleteTaskUseCase.java` | Excluir tarefa |
| `TaskPersistenceAdapter.java` | Conversa com o banco para tarefas |

#### 👤 Usuário

| Arquivo | O que faz |
|---|---|
| `MeController.java` | Endpoint `GET /me` retorna dados do usuário logado |
| `UserPersistenceAdapter.java` | Conversa com o banco para salvar/buscar usuários |
| `UserEntity.java` | Como o usuário é guardado no banco |
| `UserRepository.java` | Interface do Spring para queries no banco |
| `User.java` (domínio) | Modelo de usuário usado pelas regras de negócio |
| `Task.java` (domínio) | Modelo de tarefa |
| `AuthToken.java` (domínio) | Modelo do token gerado no login |

#### ⚠️ Tratamento de erros

Quando algo dá errado, o sistema responde com mensagens claras em vez de erros confusos:

| Arquivo | Para que serve |
|---|---|
| `BusinessException.java` | Classe-base para erros de regra de negócio |
| `ResourceNotFoundException.java` | Quando um recurso não é encontrado (vira HTTP 404) |
| `ResourceConflictException.java` | Quando há conflito, ex: nome duplicado (vira HTTP 409) |
| `UnauthorizedException.java` | Quando o usuário não está autenticado (vira HTTP 401) |
| `InvalidInputException.java` | Quando os dados enviados são inválidos (vira HTTP 400) |
| `GlobalExceptionHandler.java` | *(foi estendido)* — captura essas exceções e devolve JSON formatado |

### 4.3. O que foi mantido sem alterar (do esqueleto original)

- `StartTasklist.java` (classe principal)
- Arquivos do Gradle (`gradlew`, `gradlew.bat`, `gradle.properties`)
- Classes do esqueleto: `ApiError`, `ApiSubError`, `ApiValidationError`, `OpenAPI30Configuration`, `GenId`, `Jsons`, `ReadyEventListener`
- Banner ASCII do `banner.txt`
- Configuração de teste `application-test.properties`
- Pasta `mockserver/`
- README do sub-projeto

### 4.4. O que foi alterado (ampliação aditiva, sem remover nada)

- **`build.gradle`** — adicionadas bibliotecas de Spring Security, Validation, JJWT (para JWT), Jackson modules
- **`application.yml`** — mantida toda a configuração original + adicionados perfis (`dev`, `local`, `test`, `hml`, `prod`) e bloco JWT
- **`Tasklist.java`** — adicionados campos `name`, `ownerId`, `createdAt`, `updatedAt` (campos antigos preservados)
- **`TasklistRequest.java`** / **`TasklistResponse.java`** — adicionados os mesmos campos novos
- **`TasklistEntity.java`** — adicionadas colunas do banco + índices
- **`TasklistRepository.java`** — adicionados métodos de busca por dono
- **`CreateTasklistAdapter.java`** — agora salva de verdade no banco
- **`CreateTasklistController.java`** — agora exige usuário autenticado
- **`CreateTasklistUseCase.java`** — versão original mantida + nova versão com validações
- **`CreateTasklistInputGateway.java`** — adicionado método novo, antigo preservado como `@Deprecated`
- **`GlobalExceptionHandler.java`** — adicionados vários handlers de erro novos
- **`docker-compose.yml`** — adicionados serviços PostgreSQL 16 + pgAdmin

### 4.5. Testes automatizados criados

#### Testes unitários (testam regras isoladamente, com mocks):
- `RegisterUserUseCaseTest.java` — registro de usuário
- `AuthenticateUserUseCaseTest.java` — login e refresh
- `CreateTaskUseCaseTest.java` — criar tarefas
- `UpdateTaskUseCaseTest.java` — editar tarefas
- `UpdateTasklistUseCaseTest.java` — renomear lista
- `DeleteTasklistUseCaseTest.java` — excluir lista

#### Testes de integração (testam a aplicação inteira com banco H2):
- `AuthControllerIT.java` — fluxo completo: registrar → logar → acessar `/me`
- `TasklistAndTaskFlowIT.java` — fluxo completo de listas e tarefas, incluindo "usuário A não vê dados de usuário B"
- `StartTasklistTest.java` — verifica se o Spring inicia corretamente

---

## 5. O Frontend (parte do navegador) — o que tem lá dentro

### 5.1. A ideia geral

O frontend usa **Vue 3** (framework para construir telas), com:

- **Vuetify** — biblioteca de componentes prontos no estilo Material Design (botões, campos, diálogos)
- **Pinia** — gerencia o "estado" da aplicação (dados que precisam estar disponíveis em várias telas)
- **Vue Router** — controla as rotas (URLs) da aplicação
- **Axios** — biblioteca para fazer requisições HTTP ao backend

### 5.2. O que foi criado, agrupado por função

#### 🖼️ Telas (views)

| Arquivo | O que mostra |
|---|---|
| `LoginView.vue` | Tela de login com formulário e validação |
| `RegisterView.vue` | Tela de cadastro de conta nova |
| `DashboardView.vue` | Tela principal com sidebar de listas + lista de tarefas |

#### 🧩 Componentes reutilizáveis

Pedacinhos de tela que podem ser usados em vários lugares:

| Arquivo | O que é |
|---|---|
| `TaskListSidebar.vue` | Barra lateral esquerda com a lista de listas |
| `TaskItem.vue` | Cada linha de tarefa (checkbox + título + descrição + botões) |
| `TaskListFormDialog.vue` | Janelinha pop-up para criar/renomear lista |
| `TaskFormDialog.vue` | Janelinha pop-up para criar/editar tarefa |
| `ConfirmDialog.vue` | Janelinha de "Tem certeza?" antes de excluir |

#### 🗃️ Stores (estado global da aplicação)

São como "depósitos" de dados acessíveis de qualquer tela:

| Arquivo | Guarda |
|---|---|
| `auth.ts` | Usuário logado + tokens JWT (persiste no localStorage) |
| `taskLists.ts` | Listas do usuário + qual lista está ativa |
| `tasks.ts` | Tarefas carregadas do backend |

#### 🌐 Services (conversam com o backend)

Cada arquivo embrulha as chamadas HTTP para uma parte do sistema:

| Arquivo | Faz chamadas para |
|---|---|
| `http.ts` | Configuração geral do Axios (token automático, refresh transparente) |
| `authApi.ts` | `/auth/register`, `/auth/login`, `/auth/refresh`, `/me` |
| `taskListApi.ts` | `/tasklists` (CRUD) |
| `taskApi.ts` | `/tasks` (CRUD + toggle) |

#### 📍 Roteamento

| Arquivo | O que faz |
|---|---|
| `router/index.ts` | Define as URLs `/login`, `/register`, `/` (dashboard) e bloqueia acesso a quem não está logado |

#### 🎨 Estilo e configuração

| Arquivo | Para que serve |
|---|---|
| `plugins/vuetify.ts` | Tema (cores claras/escuras), ícones MDI, configurações padrão |
| `types/index.ts` | Definições de tipos TypeScript (User, Task, etc.) |

### 5.3. O que foi alterado no scaffold do Vue

| Arquivo | O que mudou |
|---|---|
| `package.json` | Adicionadas dependências: Vuetify, Axios, MDI icons, plugin de persistência |
| `vite.config.ts` | Adicionado plugin do Vuetify + proxy `/api → http://localhost:8080` |
| `env.d.ts` | Adicionada tipagem para variáveis de ambiente |
| `index.html` | Idioma para `pt-BR` e título "JTech TaskList" |
| `main.ts` | Configurado Pinia com persistência + Vuetify + interceptor Axios |
| `App.vue` | Refeito como shell Vuetify (`v-app`, `v-main`) |
| `router/index.ts` | Substituído pelo router real com guards de autenticação |

### 5.4. Testes do frontend criados

| Arquivo | Testa |
|---|---|
| `auth.spec.ts` | Login, logout e refresh da store de autenticação |
| `taskLists.spec.ts` | Detecção de duplicatas e gerenciamento de listas |
| `tasks.spec.ts` | Operações nas tarefas |
| `TaskItem.spec.ts` | Componente de tarefa (renderiza + emite eventos) |

### 5.5. O que NÃO foi mexido (preservado do scaffold)

- Configurações: `tsconfig.*.json`, `vitest.config.ts`, `eslint.config.ts`, `.prettierrc.json`
- Componentes de demo: `HelloWorld.vue`, `TheWelcome.vue`, `WelcomeItem.vue`, ícones em `components/icons/`
- Views originais: `HomeView.vue`, `AboutView.vue`
- Store demo: `stores/counter.ts`
- Assets: `assets/main.css`, `assets/base.css`, `assets/logo.svg`

> Mantivemos esses arquivos do esqueleto Vue para não remover nada — mesmo que não estejam sendo usados nas rotas atuais.

---

## 6. Documentação na raiz

| Arquivo | O que é |
|---|---|
| `README.md` | Documentação técnica completa (mantém especificação original + nova seção de implementação) |
| `RELATORIO_IMPLEMENTACAO.md` | **Este arquivo** — versão amigável para leitura |

---

## 7. Como rodar (resumo rápido)

### Passo 1 — Backend

```powershell
cd c:\Projetos\JTech\fullstack2\jtech-tasklist-backend
$env:PROFILE="local"; .\gradlew.bat bootRun
```

Acesse <http://localhost:8080/actuator/health> → deve mostrar `{"status":"UP"}`.

### Passo 2 — Frontend (em outro terminal)

```powershell
cd c:\Projetos\JTech\fullstack2\jtech-tasklist-frontend
npm install
npm run dev
```

Acesse <http://localhost:5173> → cadastre uma conta e teste.

### Passo 3 — Rodar os testes

```powershell
# Backend
cd jtech-tasklist-backend
.\gradlew.bat test

# Frontend
cd jtech-tasklist-frontend
npm run test:unit
```

---

## 8. Conceitos técnicos que aparecem (mini-glossário)

| Termo | Tradução |
|---|---|
| **API REST** | Forma do backend expor "funções" pela internet via HTTP |
| **JWT** | Um "crachá digital" que o frontend envia em cada requisição para provar quem é |
| **BCrypt** | Algoritmo que transforma senha em código bagunçado pra ninguém ler no banco |
| **CORS** | Regra do navegador que controla quem pode chamar o backend |
| **Endpoint** | Uma URL que o backend responde (ex.: `POST /api/v1/tasks`) |
| **DTO** | Pacote de dados que vai/vem entre frontend e backend |
| **Use Case** | Classe que contém uma regra de negócio (ex.: "criar tarefa") |
| **Repository** | Classe que sabe ler/escrever no banco |
| **Pinia store** | Caixinha de dados global no frontend |
| **Composition API** | Forma moderna do Vue 3 de escrever componentes |
| **Validação** | Verificar se os dados estão certos antes de processar |
| **SOLID** | 5 princípios para escrever código limpo |

---

## 9. Resumo final em uma linha

Foi criado um sistema fullstack completo com **autenticação JWT + BCrypt**, **CRUD de listas e tarefas** com regras de negócio (nada duplicado, cada usuário só vê o que é seu), **arquitetura limpa em camadas** no backend, **interface Material Design** no frontend, **testes automatizados** dos dois lados, e **documentação completa** — tudo sobre o esqueleto que já existia, **sem remover nada do código original**.
