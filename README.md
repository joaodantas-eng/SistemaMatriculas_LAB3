# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para a universidade informatizar as matrículas: a **secretaria** gera o currículo de cada semestre, os **alunos** escolhem 4 disciplinas obrigatórias e 2 optativas dentro do período de matrículas, os **professores** consultam quem está matriculado em suas disciplinas e o **sistema de cobranças** é notificado a cada inscrição.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Sistema de Matrículas</b> é o Laboratório 03 da disciplina <i>Desenvolvimento e Integração de Aplicações Web (DIAW)</i> do curso de Engenharia de Software da PUC Minas. Ele substitui o processo manual de matrícula por uma aplicação web com <b>login obrigatório</b> para alunos, professores e secretaria. A secretaria mantém cursos, disciplinas, professores e alunos e gera o <b>currículo de cada semestre</b>; o aluno monta o semestre respeitando os limites de <b>4 obrigatórias e 2 optativas</b>; cada disciplina aceita até <b>60 alunos</b> e só é <b>ativada com pelo menos 3</b>; e o <b>sistema de cobranças</b> recebe as disciplinas de cada aluno para gerar a cobrança do semestre. O back-end é feito em <b>Spring Boot</b>, o front-end em <b>React + Vite</b> e os dados ficam no <b>MongoDB Atlas</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="docs/imagens/logo.svg" alt="Logo do Sistema de Matrículas" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue)](https://github.com/joaodantas-eng/SistemaMatriculas_LAB3)
![Status](https://img.shields.io/badge/status-concluído-brightgreen)

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.9+-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-8-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![GitHub repo size](https://img.shields.io/github/repo-size/joaodantas-eng/SistemaMatriculas_LAB3?style=for-the-badge&logo=files) ![GitHub language count](https://img.shields.io/github/languages/count/joaodantas-eng/SistemaMatriculas_LAB3?style=for-the-badge&logo=github) ![GitHub last commit](https://img.shields.io/github/last-commit/joaodantas-eng/SistemaMatriculas_LAB3?style=for-the-badge&logo=clockify)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagramas](#diagramas)
- [Modelagem (UML)](#-modelagem-uml)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
  - [Usuários de exemplo](#-usuários-de-exemplo)
- [Rotas da API](#-rotas-da-api)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
  - [Aplicação Web](#-aplicação-web)
  - [Exemplo de Saída no Terminal](#-exemplo-de-saída-no-terminal-para-back-end-api-cli)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 💻 **Repositório:** [joaodantas-eng/SistemaMatriculas_LAB3](https://github.com/joaodantas-eng/SistemaMatriculas_LAB3)
  > 📂 **Descrição:** Código-fonte do back-end, do front-end e dos modelos UML.
* 🌐 **Demo Online:** não se aplica — o sistema é executado localmente (veja [Como Executar a Aplicação](#-como-executar-a-aplicação)).
* 📖 **Documentação da API:** [Rotas da API](#-rotas-da-api) neste README.
* 📐 **Modelos UML:** [`docs/diagramas`](docs/diagramas) (fontes PlantUML e imagens).

---

## 📝 Sobre o Projeto

- **Por que existe:** a universidade quer informatizar o processo de matrículas, que hoje depende da secretaria.
- **Que problema resolve:** centraliza o currículo do semestre, aplica automaticamente as regras de matrícula (limites por aluno, vagas por disciplina e mínimo para a disciplina ocorrer) e avisa o sistema de cobranças.
- **Contexto:** acadêmico — Laboratório 03 da disciplina DIAW (Engenharia de Software, PUC Minas).
- **Onde pode ser usado:** secretarias acadêmicas que abrem períodos de matrícula por semestre.

Regras do domínio levantadas com o Product Owner:

- A secretaria gera o **currículo de cada semestre** e mantém as informações sobre disciplinas, professores e alunos.
- Cada **curso** tem um nome, um número de créditos e é constituído por diversas **disciplinas**.
- O aluno pode se matricular em **4 disciplinas como 1ª opção (obrigatórias)** e em **mais 2 alternativas (optativas)**.
- Há **períodos de matrícula**; só dentro deles o aluno consegue se matricular ou cancelar matrículas.
- Uma disciplina só fica **ativa** (ocorre no semestre seguinte) se, ao fim do período, tiver **pelo menos 3 alunos**. Caso contrário, é **cancelada**.
- Cada disciplina aceita **no máximo 60 alunos**; ao atingir esse número, as inscrições são encerradas.
- Depois de cada inscrição, o **sistema de cobranças** é notificado para cobrar o aluno pelas disciplinas do semestre.
- **Professores** consultam os alunos matriculados em cada disciplina.
- **Todos os usuários** acessam com login e senha.

---

## 👥 Histórias de Usuário

| # | Como... | Quero... | Para... |
|---|---------|----------|---------|
| HU01 | usuário (aluno, professor ou secretaria) | entrar com usuário e senha | acessar somente as funções do meu perfil |
| HU02 | secretaria | cadastrar, editar e excluir cursos com nome e créditos | manter a oferta da universidade |
| HU03 | secretaria | cadastrar, editar e excluir disciplinas de cada curso | montar os currículos |
| HU04 | secretaria | cadastrar, editar e excluir professores e alunos, com senha | que eles possam acessar o sistema |
| HU05 | secretaria | gerar o currículo de um semestre, escolhendo disciplinas, professores, valores e o período de matrículas | abrir as matrículas do semestre |
| HU06 | aluno | ver as disciplinas oferecidas para o meu curso, com professor, valor e vagas | escolher o que cursar |
| HU07 | aluno | me matricular em até 4 disciplinas obrigatórias e 2 optativas | montar meu semestre |
| HU08 | aluno | cancelar uma matrícula enquanto o período estiver aberto | mudar de ideia sem depender da secretaria |
| HU09 | aluno | ser impedido de entrar em disciplinas com 60 inscritos | respeitar o limite da turma |
| HU10 | sistema de cobranças | ser notificado das disciplinas de cada aluno no semestre | cobrar o aluno corretamente |
| HU11 | aluno | consultar meu histórico de matrículas e o que foi enviado para cobrança | acompanhar minha situação |
| HU12 | secretaria | encerrar o período de matrículas | ativar as disciplinas com 3 ou mais alunos e cancelar as demais |
| HU13 | professor | ver os alunos matriculados em cada uma das minhas disciplinas | saber quem está na minha turma |

**Critérios de aceitação principais**

- HU07: a 5ª obrigatória ou a 3ª optativa é recusada com mensagem; o aluno não se matricula duas vezes na mesma disciplina nem em disciplina de outro curso.
- HU09: o controle de vagas é feito no banco de forma atômica (`findAndModify` com `inscritos < 60`), então dois alunos não ocupam a última vaga ao mesmo tempo.
- HU12: matrículas em disciplinas canceladas passam a `DISCIPLINA_CANCELADA` e a cobrança dos alunos afetados é atualizada.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação Segura:** login obrigatório para alunos, professores e secretaria; senhas com BCrypt e token JWT com o perfil do usuário.
- 🏫 **Gerenciamento de CRUD:** cursos, disciplinas, professores e alunos, com validações.
- 🗓️ **Currículo do semestre:** a secretaria escolhe as disciplinas, o professor e o valor de cada uma e define o período de matrículas.
- 📝 **Matrícula do aluno:** 4 obrigatórias + 2 optativas, contador de vagas, cancelamento dentro do período.
- 🚫 **Limite de 60 alunos:** a disciplina passa a **Lotada** e reabre se alguém cancelar.
- ✅ **Encerramento do período:** disciplinas com 3+ alunos ficam **Ativas**; as demais são **Canceladas**.
- 💳 **Integração com o sistema de cobranças:** notificado a cada matrícula, cancelamento e encerramento; o aluno vê os itens e o total do semestre.
- 👩‍🏫 **Área do professor:** lista de turmas com a ocupação de cada uma e busca entre os alunos matriculados.
- 📊 **Visão geral da secretaria:** resumo do semestre com o prazo, o total de matrículas, as turmas que seriam canceladas se o período fechasse agora, a ocupação de cada turma e as etapas do semestre.
- 🧭 **Facilidades de uso:** grade do semestre com as vagas preenchidas, abas e busca (que ignora acentos) nas listas, gaveta com os detalhes da disciplina, motivo escrito quando a matrícula está bloqueada, confirmação que mostra o efeito antes de cancelar ou excluir e opção de desfazer um cancelamento.
- 📱 **Responsivo:** no celular o menu lateral vira uma gaveta e as tabelas rolam na horizontal.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 19
* **Linguagem:** JavaScript (ES2022+)
* **Roteamento:** React Router 7
* **Estilização:** CSS puro com variáveis e fonte Source Sans 3 (Google Fonts)
* **Componentes de interface:** feitos no próprio projeto, sem biblioteca de UI (abas, busca, barra de ocupação, gaveta, confirmação, menu suspenso e notificação)
* **Gerenciamento de Estado:** Context API (sessão) e hooks
* **Build Tool:** Vite 8

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK 25)
* **Framework:** Spring Boot 4.0.10 (Spring MVC, Spring Security, Spring Data MongoDB, Validation)
* **Banco de Dados:** MongoDB Atlas
* **Acesso a dados:** Spring Data MongoDB (repositórios e `MongoTemplate`)
* **Autenticação:** Spring Security + OAuth2 Resource Server (JWT HS256) + BCrypt
* **Build e dependências:** Apache Maven

### 📱 Mobile (Opcional)

* Não se aplica.

### ⚙️ Infraestrutura & DevOps

* **Cloud:** MongoDB Atlas (banco de dados gerenciado)
* **Containerização:** Docker, usado apenas pelos testes de integração (Testcontainers)
* **Orquestração:** não se aplica
* **CI/CD:** não se aplica
* **Diagramas:** PlantUML

---

## 🏗 Arquitetura

**Visão geral.** O sistema é um monólito em camadas com front-end separado. O **front-end React** (SPA) conversa com a **API REST** do Spring Boot por HTTP/JSON, enviando o token JWT no cabeçalho `Authorization`. A API valida o token e o perfil, passa pelos **controladores**, aplica as regras nos **serviços** e no **modelo** e grava no **MongoDB Atlas** pelos **repositórios**.

**Principais componentes**

| Camada | Pacote | Papel |
|--------|--------|-------|
| Segurança | `seguranca` | Gera e valida o JWT, criptografa senhas e libera cada rota só para o perfil certo (`/api/aluno/**`, `/api/professor/**`, `/api/secretaria/**`). |
| Controladores | `controlador` | Recebem as requisições REST e devolvem DTOs. |
| Serviços | `servico` | Regras de negócio: matrícula, currículo, encerramento, cadastros e cobranças. |
| Modelo | `modelo` | Entidades do domínio com o comportamento delas (`Turma.resultadoDoPeriodo()`, `Curriculo.aceitaMatriculas()`...). |
| Repositórios | `repositorio` | Spring Data MongoDB; `VagasTurma` ocupa e libera vagas de forma atômica. |
| Cobranças | `cobranca` | Interface `SistemaCobrancas` e a implementação interna que grava as cobranças. |

**Padrões adotados:** Service Layer, Repository, DTO (records), herança de `Usuario` para os três perfis e uma interface (porta) para o sistema externo de cobranças.

**Fluxo de dados da matrícula:** o aluno escolhe a disciplina → `ServicoMatricula` confere período, curso, limites do tipo e duplicidade → `VagasTurma` ocupa a vaga com `findAndModify` (`situacao = ABERTA` e `inscritos < 60`) → a matrícula é gravada → `ServicoCobrancas` monta os itens do semestre e notifica o `SistemaCobrancas`.

**Decisões e trade-offs**

- **Documentos separados por agregado** (`cursos`, `disciplinas`, `curriculos`, `turmas`, `matriculas`, `cobrancas`) ligados por ids, em vez de tudo aninhado no currículo: deixa a contagem de vagas atômica e simples, ao custo de algumas consultas extras (feitas em lote com `findAllById`).
- **`Turma`** representa a oferta de uma disciplina num currículo; o enunciado fala em "disciplina ativa/cancelada", mas o estado pertence ao semestre, não à disciplina do catálogo.
- **Sistema de cobranças atrás de uma interface:** hoje a implementação é interna; para integrar com um sistema real basta outra implementação de `SistemaCobrancas`.
- **JWT sem sessão no servidor:** a API fica sem estado; o token vale 8 horas.

### Diagramas

| Diagrama de Arquitetura | Diagrama de Classes |
| :---: | :---: |
| **Visão Geral (Macro)** | **Modelo de Domínio** |
| <img src="docs/diagramas/arquitetura.png" alt="Diagrama de arquitetura" width="420px"> | <img src="docs/diagramas/classes.png" alt="Diagrama de classes" width="420px"> |
| **Casos de Uso** | **Sequência da Matrícula** |
| <img src="docs/diagramas/casos-de-uso.png" alt="Diagrama de casos de uso" width="420px"> | <img src="docs/diagramas/sequencia-matricula.png" alt="Diagrama de sequência da matrícula" width="420px"> |

---

## 📐 Modelagem (UML)

Os fontes PlantUML ficam em [`docs/diagramas`](docs/diagramas).

### Diagrama de Casos de Uso

![Diagrama de casos de uso](docs/diagramas/casos-de-uso.png)

### Diagrama de Classes

![Diagrama de classes](docs/diagramas/classes.png)

### Diagrama de Arquitetura

![Diagrama de arquitetura](docs/diagramas/arquitetura.png)

### Diagrama de Sequência — Matrícula

![Diagrama de sequência da matrícula](docs/diagramas/sequencia-matricula.png)

---

## 🔧 Instalação e Execução

### Pré-requisitos

- JDK 25
- Maven 3.9+
- Node.js 20+ e npm
- Um cluster no [MongoDB Atlas](https://www.mongodb.com/atlas) (o plano gratuito M0 é suficiente)
- Docker (apenas para rodar os testes de integração)

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Copie o exemplo e preencha com os dados do seu cluster:

```bash
cp backend/.env.example backend/.env
```

| Variável | Descrição |
|----------|-----------|
| `MONGODB_URI` | URI de conexão do MongoDB Atlas (`mongodb+srv://...`) |
| `MONGODB_BANCO` | Nome do banco (padrão `sistema_matriculas`) |
| `JWT_SEGREDO` | Texto aleatório com 32 ou mais caracteres para assinar os tokens |
| `SECRETARIA_LOGIN` / `SECRETARIA_SENHA` | Usuário da secretaria criado na primeira execução |
| `DADOS_EXEMPLO` | `true` cria cursos, disciplinas, professores, alunos e um currículo de exemplo quando o banco está vazio |
| `PORTA` | Porta da API (padrão `8080`) |

O arquivo `backend/.env` está no `.gitignore` e não vai para o GitHub.

#### 2 Front-end (React, Vite)

| Variável | Descrição |
|----------|-----------|
| `VITE_API_URL` | Endereço da API usado pelo proxy do Vite (padrão `http://localhost:8080`) |
| `VITE_CONTAS_EXEMPLO` | `false` esconde os botões de conta de exemplo na tela de login (por padrão eles aparecem) |

```bash
VITE_API_URL=http://localhost:8091 npm run dev
```

#### 3 Exemplos de Variáveis de Ambiente na Vercel

Não se aplica — o projeto não tem deploy.

### 📦 Instalação de Dependências

#### Front-end (React)

```bash
cd frontend
npm install
```

#### Back-end (Spring Boot)

```bash
cd backend
mvn clean install -DskipTests
```

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

1. Crie uma conta em [mongodb.com/atlas](https://www.mongodb.com/atlas) e um **cluster gratuito (M0)**.
2. Em **Database Access**, crie um usuário de banco com senha.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a URI `mongodb+srv://...` e coloque em `MONGODB_URI` no `backend/.env`.
5. Rode o back-end. Não há migrações: as coleções e os índices únicos (login, matrícula do aluno, código da disciplina, semestre + curso) são criados automaticamente na inicialização (`spring.data.mongodb.auto-index-creation=true`).
6. Na primeira execução o sistema cria o usuário da **secretaria** e, se `DADOS_EXEMPLO=true`, os dados de exemplo.

### ⚡ Como Executar a Aplicação

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```

Acesse `http://localhost:5173`.

#### 🐳 Execução Local Completa com Docker Compose

Não se aplica — o banco fica no MongoDB Atlas e o projeto não tem `docker-compose.yml`.

### 👤 Usuários de exemplo

Criados quando `DADOS_EXEMPLO=true` e o banco está vazio. Na tela de login, os botões **Entrar como aluna**, **Entrar como professora** e **Entrar como secretaria** entram direto com `mariana`, `ana.ribeiro` e `secretaria`.

| Perfil | Usuário | Senha |
|--------|---------|-------|
| Secretaria | `secretaria` | `secretaria123` |
| Professor | `ana.ribeiro`, `carlos.lima`, `fernanda.souza` | `123456` |
| Aluno (Engenharia de Software) | `lucas`, `mariana`, `pedro` | `123456` |
| Aluno (Sistemas de Informação) | `juliana` | `123456` |

---

## 🔌 Rotas da API

Todas as rotas, exceto o login, exigem `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
|--------|------|--------|-----------|
| POST | `/api/autenticacao/login` | público | Login com usuário e senha |
| GET | `/api/autenticacao/eu` | todos | Dados do usuário logado |
| GET | `/api/aluno/painel` | aluno | Currículo aberto do curso, matrículas e limites usados |
| GET | `/api/aluno/matriculas` | aluno | Histórico de matrículas |
| POST | `/api/aluno/matriculas` | aluno | Matricular (`turmaId`, `tipo`: `OBRIGATORIA` ou `OPTATIVA`) |
| DELETE | `/api/aluno/matriculas/{id}` | aluno | Cancelar matrícula |
| GET | `/api/aluno/cobrancas` | aluno | Cobranças enviadas ao sistema de cobranças |
| GET | `/api/professor/turmas` | professor | Turmas do professor |
| GET | `/api/professor/turmas/{id}/alunos` | professor | Alunos matriculados na turma |
| GET/POST | `/api/secretaria/cursos` | secretaria | Listar / cadastrar cursos |
| PUT/DELETE | `/api/secretaria/cursos/{id}` | secretaria | Editar / excluir curso |
| GET/POST | `/api/secretaria/disciplinas` | secretaria | Listar (filtro `?cursoId=`) / cadastrar disciplinas |
| PUT/DELETE | `/api/secretaria/disciplinas/{id}` | secretaria | Editar / excluir disciplina |
| GET/POST | `/api/secretaria/professores` | secretaria | Listar / cadastrar professores |
| PUT/DELETE | `/api/secretaria/professores/{id}` | secretaria | Editar / excluir professor |
| GET/POST | `/api/secretaria/alunos` | secretaria | Listar / cadastrar alunos |
| PUT/DELETE | `/api/secretaria/alunos/{id}` | secretaria | Editar / excluir aluno |
| GET/POST | `/api/secretaria/curriculos` | secretaria | Listar / gerar currículo do semestre |
| GET | `/api/secretaria/curriculos/{id}` | secretaria | Detalhes do currículo com as turmas |
| POST | `/api/secretaria/curriculos/{id}/encerramento` | secretaria | Encerrar o período de matrículas |

Erros de regra de negócio voltam com status `422` e corpo `{"mensagem": "..."}`.

---

## 🚀 Deploy

O projeto não está publicado. Para gerar os artefatos de produção:

```bash
cd frontend
npm run build
```

```bash
cd backend
mvn clean package -DskipTests
```

```bash
java -jar backend/target/sistema-matriculas-1.0.0.jar
```

O front-end gerado em `frontend/dist` é estático e pode ser servido por qualquer servidor web, desde que as requisições para `/api` sejam encaminhadas ao back-end. Em produção, configure `MONGODB_URI`, `JWT_SEGREDO` e a senha da secretaria como variáveis de ambiente do provedor.

---

## 📂 Estrutura de Pastas

```
.
├── backend/
│   ├── pom.xml
│   ├── .env.example
│   └── src/
│       ├── main/java/br/pucminas/matriculas/
│       │   ├── cobranca/        # interface SistemaCobrancas e implementação interna
│       │   ├── configuracao/    # relógio e dados iniciais
│       │   ├── controlador/     # rotas REST por perfil
│       │   ├── dto/             # requisições e respostas da API
│       │   ├── excecao/         # exceções e tratador de erros
│       │   ├── modelo/          # entidades e regras do domínio
│       │   ├── repositorio/     # Spring Data MongoDB e controle de vagas
│       │   ├── seguranca/       # JWT, BCrypt e permissões
│       │   └── servico/         # regras de matrícula, currículo e cadastros
│       └── test/                # testes de unidade e de integração
├── frontend/
│   ├── index.html
│   ├── vite.config.js
│   └── src/
│       ├── componentes/         # moldura com menu lateral, cadastro genérico e componentes de interface
│       ├── paginas/             # login, aluno, professor e secretaria (visão geral, currículos e cadastros)
│       └── servicos/            # cliente da API, sessão e formatos
└── docs/
    ├── diagramas/               # fontes .puml e imagens dos diagramas UML
    └── imagens/                 # logo e capturas de tela
```

---

## 🎥 Demonstração

### 📱 Aplicativo Mobile

Não se aplica.

### 🌐 Aplicação Web

Para melhor visualização, as telas principais estão organizadas lado a lado.

| Tela | Captura de Tela |
| :---: | :---: |
| **Página de Login** | **Aluno — Grade e disciplinas do semestre** |
| <img src="docs/imagens/login.jpg" alt="Tela de login" width="420px"> | <img src="docs/imagens/aluno-matricula.jpg" alt="Grade do semestre e lista de disciplinas do aluno" width="420px"> |
| **Aluno — Detalhes da disciplina** | **Professor — Alunos matriculados** |
| <img src="docs/imagens/aluno-detalhes.jpg" alt="Gaveta com os detalhes da disciplina" width="420px"> | <img src="docs/imagens/professor-turmas.jpg" alt="Turmas do professor" width="420px"> |
| **Secretaria — Visão geral do semestre** | **Secretaria — Currículos e período de matrículas** |
| <img src="docs/imagens/secretaria-visao-geral.jpg" alt="Visão geral do semestre" width="420px"> | <img src="docs/imagens/secretaria-curriculos.jpg" alt="Currículos da secretaria" width="420px"> |

### 💻 Exemplo de Saída no Terminal (para Back-end, API, CLI)

#### 1. Demonstração da API (Exemplo com cURL)

Login do aluno:

```bash
curl -X POST 'http://localhost:8080/api/autenticacao/login' \
     -H 'Content-Type: application/json' \
     -d '{"login":"lucas","senha":"123456"}'
```

**Saída Esperada:**
```json
{
  "token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...",
  "id": "674b1f2e8c1a2b3c4d5e6f70",
  "nome": "Lucas Martins",
  "perfil": "ALUNO"
}
```

Matrícula em uma disciplina obrigatória:

```bash
curl -X POST 'http://localhost:8080/api/aluno/matriculas' \
     -H 'Authorization: Bearer <seu-jwt-token>' \
     -H 'Content-Type: application/json' \
     -d '{"turmaId":"674b1f2e8c1a2b3c4d5e6f80","tipo":"OBRIGATORIA"}'
```

**Saída Esperada (201 Created, resumida):**
```json
{
  "id": "674b20a18c1a2b3c4d5e6f99",
  "semestre": "2027/1",
  "tipo": "OBRIGATORIA",
  "situacao": "ATIVA",
  "realizadaEm": "2026-11-30T17:30:12",
  "canceladaEm": null,
  "turma": {
    "id": "674b1f2e8c1a2b3c4d5e6f80",
    "codigo": "ES203",
    "disciplina": "Banco de Dados",
    "professor": "Fernanda Souza",
    "valor": 780.00,
    "inscritos": 1,
    "vagas": 59,
    "situacao": "ABERTA"
  }
}
```

Tentativa de passar do limite (5ª obrigatória):

```json
{
  "mensagem": "Você já escolheu as 4 disciplinas obrigatórias (1ª opção) do semestre"
}
```

#### 2. Demonstração de Execução de CLI/Script

Execução dos testes automatizados do back-end:

```bash
cd backend
mvn test
```

**Saída Esperada:**
```text
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in br.pucminas.matriculas.integracao.FluxoMatriculaIntegracaoTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in br.pucminas.matriculas.modelo.TurmaTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in br.pucminas.matriculas.modelo.CurriculoTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 🧪 Testes

### Testes Unitários e de Integração

Os testes de integração sobem um MongoDB em contêiner (Testcontainers), então o Docker precisa estar aberto.

```bash
cd backend
mvn test
```
*Ferramentas utilizadas: JUnit 5, AssertJ, MockMvc e Testcontainers (MongoDB).*

Cobertura das regras:

- login com senha errada, acesso sem token e acesso com perfil errado;
- limite de 4 obrigatórias e 2 optativas e matrícula repetida;
- notificação e atualização da cobrança ao matricular e cancelar;
- recusa de disciplina de outro curso;
- disciplina lotada com 60 alunos e reabertura após cancelamento;
- encerramento do período ativando disciplinas com 3+ alunos e cancelando as demais;
- regras do modelo (`Turma`, `Curriculo`, `TipoMatricula`).

### Testes End-to-End (E2E)

Não há testes E2E automatizados. Os fluxos de aluno (matricular, cancelar e desfazer, detalhes da disciplina, histórico e cobranças), professor (ocupação e alunos por turma) e secretaria (visão geral, cadastros com busca e exclusão, gerar currículo) foram verificados manualmente no navegador, no computador e na largura de celular.

---

## 🔗 Documentações utilizadas

- [Spring Boot](https://docs.spring.io/spring-boot/index.html)
- [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- [Spring Security — OAuth2 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- [React](https://react.dev/)
- [Vite](https://vite.dev/)
- [PlantUML](https://plantuml.com/)
- [Testcontainers](https://java.testcontainers.org/modules/databases/mongodb/)


---

## 🤖 Uso de Inteligência Artificial

A inteligência artificial foi utilizada como ferramenta de apoio durante o desenvolvimento do projeto, principalmente para:

- **Geração de ícones:** auxílio na criação de alguns ícones utilizados na interface.
- **Documentação:** auxílio na elaboração e organização deste README.
- **Correção de bugs:** apoio na identificação e correção de alguns bugs e comportamentos inesperados durante o desenvolvimento.

A IA foi utilizada como recurso complementar, com revisão e validação das alterações realizadas pela equipe.

---


## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| João Pedro | <div align="center"><img src="https://github.com/joaodantas-eng.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/joaodantas-eng"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/joaopedrosdantas/"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:joaopedrosilvadantas3@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

---

## 🤝 Contribuição

1. Faça um `fork` do projeto.
2. Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3. Commit suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`), seguindo [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/).
4. Faça o `push` para a branch (`git push origin feature/minha-feature`).
5. Abra um **Pull Request (PR)**.

> [!IMPORTANT]
> 📝 **Regras:** mantenha nomes de classes, métodos e variáveis em português e rode `mvn test` antes de abrir o PR.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional e pela estrutura acadêmica.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pela disciplina de Desenvolvimento e Integração de Aplicações Web e pelo template deste README.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
