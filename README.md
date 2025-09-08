# Drivio - Sistema de Revenda de Veículos

Sistema de API REST para revenda de veículos automotores, desenvolvido com Ktor e seguindo princípios de Clean Architecture e Arquitetura Hexagonal.

## 📋 Funcionalidades

- **Autenticação via Keycloak (OpenID Connect/JWT)**: Integração com Keycloak para proteger endpoints
- **Gestão de Veículos**: CRUD completo para veículos
- **Sistema de Compras**: Processo de compra de veículos
- **Listagens Ordenadas**: Veículos disponíveis e vendidos ordenados por preço
- **Métricas**: Exposição de métricas via Prometheus

## 🏗️ Arquitetura

O projeto segue **Arquitetura Hexagonal (Ports & Adapters)** e princípios de Clean Architecture. Abaixo estão o diagrama e uma explicação textual do fluxo.

```mermaid
flowchart LR
  %% Camadas (módulos do código)
  subgraph "Domain (Core)"
    Entities[Entities]
    UseCases[UseCases interfaces]
    PortsIn[Ports Inbound]
    PortsOut[Ports Outbound]
  end

  subgraph "Application"
    UCImpl[UseCases Implementations]
    Mappers[DTO to Domain Mappers]
  end

  subgraph "Infrastructure"
    Controllers[HTTP Controllers Ktor Routes]
    Repos[Adapters RepositoryImpl Exposed]
    DBConf[Database Config Hikari Exposed]
    Auth[Auth Config JWT Keycloak]
    DB[PostgreSQL]
  end

  %% Fluxo de dependências e dados
  Client[(HTTP Client)] -->|HTTP| Controllers
  Auth -. valida token .-> Controllers
  Controllers --> UCImpl
  UCImpl -->|usa| PortsOut
  PortsOut --> Repos
  Repos --> DB
  UCImpl -->|implementa| UseCases
  UseCases -->|expostos via| PortsIn
```

### Explicação textual da arquitetura
- Domain (Core):
  - Entities: modelos de negócio puros (Brand, Vehicle, Purchase) sem dependências externas.
  - UseCases (interfaces): definem as operações do domínio (BrandUseCase, VehicleUseCase, PurchaseUseCase) sem conhecimento de infraestrutura.
  - Ports Inbound/Outbound: contratos que descrevem o que o domínio expõe (inbound) e o que precisa do mundo externo (outbound: BrandRepository, VehicleRepository, PurchaseRepository).
- Application:
  - UseCases Impl: implementações dos casos de uso (BrandUseCaseImpl, VehicleUseCaseImpl, PurchaseUseCaseImpl) que orquestram regras e conversões.
  - Mappers/DTOs: conversão entre DTOs de entrada/saída e Entities do domínio (arquivos em infrastructure/web/dto são usados na borda web, mantendo o domínio limpo).
- Infrastructure:
  - HTTP Controllers (Ktor): definem rotas e traduzem HTTP -> DTO -> chamada de caso de uso; aplicam autenticação via plugin de Authentication do Ktor.
  - Adapters RepositoryImpl (Exposed): implementações dos Ports Outbound acessando o PostgreSQL via Exposed ORM.
  - Database Config: inicializa pool HikariCP e o Exposed.
  - Auth Config: configuração JWT com Keycloak (ver JWTConfig.kt) que valida tokens contra o issuer do Realm.

Fluxo resumido:
1) Requisição HTTP chega às rotas (Controllers).
2) O plugin de Auth valida o JWT emitido pelo Keycloak; se válido, segue.
3) Controller converte payload para DTO e chama o caso de uso (Application).
4) Caso de uso valida regras, interage com os Ports Outbound.
5) Adapters RepositoryImpl persistem/consultam no PostgreSQL.
6) Resposta volta: Domain -> DTO -> HTTP.

Pontos de acoplamento e regras:
- Dependências apontam sempre de fora para dentro (Infra -> Application -> Domain). O domínio não depende de infraestrutura.
- DTOs ficam na borda Web. O core trabalha com Entities e tipos primitivos.
- Autenticação e observabilidade são preocupações transversais configuradas na camada Infrastructure.

### Arquitetura de Deploy (docker-compose)
```mermaid
flowchart LR
  Browser -->|HTTP 8080| API[drivio API]
  API --- PG[(PostgreSQL 17)]
  API --- KC[Keycloak 26]
  KC -->|Admin 8081| Admin[Keycloak Admin]
```

## 🛠️ Tecnologias Utilizadas

- **Kotlin 2.2.10**
- **Ktor 3.2.3** - Framework web
- **Exposed ORM** - Mapeamento objeto-relacional
- **PostgreSQL 17** - Banco de dados
- **HikariCP** - Pool de conexões
- **Keycloak** - Provedor de identidade e autenticação (OpenID Connect)
- **JWT** - Tokens emitidos/verificados via Keycloak
- **Prometheus** - Métricas
- **Docker Compose** - Orquestração de containers

## 🚀 Como Executar

### Pré-requisitos

- Java 24+
- Docker e Docker Compose
- Gradle (ou usar wrapper incluído)

### 1. Subir os Containers (DB, Keycloak e API)

```bash
docker-compose up -d --build
```

- API: http://localhost:8080
- Keycloak: http://localhost:8081
- PostgreSQL: localhost:5432

### 2. Executar a Aplicação localmente (opcional)
Se preferir rodar fora do Docker:

```bash
./gradlew run
```

A API estará disponível em: `http://localhost:8080`

### 3. Verificar Saúde da API

```bash
curl http://localhost:8080/health
```

## 🔐 Autenticação
Este projeto utiliza **Keycloak** como servidor de identidade. A aplicação valida tokens JWT emitidos pelo Keycloak (ver `JWTConfig.kt`).
- Realm padrão: `drivio`
- Em desenvolvimento, o emissor (issuer) padrão é `http://localhost:8081` (ou `http://keycloak:8081` via Docker Compose)

Para testar endpoints protegidos:
1. Crie um usuário no Realm via console do Keycloak.
2. Obtenha um access token pelo fluxo de password ou pelo login no cliente configurado.
3. Envie o token no header `Authorization: Bearer <token>`.

## 🗄️ Banco de Dados

A estrutura abaixo reflete fielmente o arquivo `init.sql` desta raiz do projeto.

### Tabelas e Colunas
- brands
  - id: UUID PK (default uuid_generate_v4())
  - name: VARCHAR(255) NOT NULL UNIQUE
- vehicles
  - id: UUID PK (default uuid_generate_v4())
  - brand_id: UUID NOT NULL FK -> brands(id)
  - model: VARCHAR(255) NOT NULL
  - year: INTEGER NOT NULL
  - color: VARCHAR(100) NOT NULL
  - price: DECIMAL(12,2) NOT NULL
  - is_sold: BOOLEAN DEFAULT FALSE
  - created_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
  - updated_at: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
- purchases
  - id: UUID PK (default uuid_generate_v4())
  - vehicle_id: UUID NOT NULL FK -> vehicles(id) (UNIQUE)
  - user_id: VARCHAR(255) NOT NULL
  - user_email: VARCHAR(255) NOT NULL
  - purchase_price: DECIMAL(12,2) NOT NULL
  - purchase_date: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### Diagrama ER (Mermaid)
```mermaid
erDiagram
  BRANDS ||--o{ VEHICLES : has
  VEHICLES ||--o| PURCHASES : purchased_by

  BRANDS {
    uuid id PK
    varchar name "UNIQUE, NOT NULL"
  }

  VEHICLES {
    uuid id PK
    uuid brand_id FK
    varchar model "NOT NULL"
    int year "NOT NULL"
    varchar color "NOT NULL"
    decimal price "(12,2) NOT NULL"
    boolean is_sold "DEFAULT FALSE"
    timestamp created_at "DEFAULT CURRENT_TIMESTAMP"
    timestamp updated_at "DEFAULT CURRENT_TIMESTAMP"
  }

  PURCHASES {
    uuid id PK
    uuid vehicle_id FK "UNIQUE"
    varchar user_id "NOT NULL"
    varchar user_email "NOT NULL"
    decimal purchase_price "(12,2) NOT NULL"
    timestamp purchase_date "DEFAULT CURRENT_TIMESTAMP"
  }
```

### Configuração do PostgreSQL

O Docker Compose já configura:
- PostgreSQL 17
- Banco: `drivio`
- Usuário: `drivio_user`
- Senha: `drivio_password`
- Porta: `5432`

## 🔧 Configuração de Ambiente

### Variáveis de Ambiente

- `PORT`: Porta da aplicação (padrão: 8080)
- `DATABASE_URL`: URL do banco de dados
- `DATABASE_USER`: Usuário do banco
- `DATABASE_PASSWORD`: Senha do banco
- `JWT_ISSUER`: URL do issuer do Keycloak (ex.: http://localhost:8081)

### Exemplo de .env
```env
PORT=8080
DATABASE_URL=jdbc:postgresql://localhost:5432/drivio
DATABASE_USER=drivio_user
DATABASE_PASSWORD=drivio_password
JWT_ISSUER=http://localhost:8081
```

## 🏛️ Princípios Aplicados

- **Clean Architecture**: Separação clara entre camadas
- **Hexagonal Architecture**: Isolamento do core de negócio
- **SOLID**: Princípios de design orientado a objetos
- **DRY**: Don't Repeat Yourself
- **KISS**: Keep It Simple, Stupid
- **Dependency Injection**: Inversão de dependências

## 📝 Logs

Os logs são configurados com Logback e incluem:
- Call ID para rastreamento
- Request/Response logging
- Structured logging

## ⚙️ CI/CD (GitHub Actions)

Este repositório utiliza um pipeline de CI baseado no GitHub Actions para validar alterações a cada push e pull request para a branch main.

Workflow: .github/workflows/ci.yml

O que ele faz:
- Executa em ubuntu-latest.
- Faz checkout do código (actions/checkout@v4).
- Prepara ambiente de build multi-arquitetura com QEMU (docker/setup-qemu-action@v3).
- Configura Docker Buildx (docker/setup-buildx-action@v3).
- Constrói a imagem Docker do projeto usando docker/build-push-action@v6.

Gatilhos:
- push na branch main
- pull_request direcionado à branch main

Permissões do job:
- contents: read
- packages: write (necessário caso futuramente façamos push para registries)

Parâmetros atuais do build:
- context: .
- file: ./Dockerfile
- push: false (somente build; não publica a imagem)
- tags: drivio/api:latest

Como testar localmente o mesmo build:
- docker build -t drivio/api:latest -f Dockerfile .

Como habilitar push da imagem (opcional):
- Ajuste push: true no workflow e adicione etapas de login no registry (ex.: GitHub Container Registry) com GITHUB_TOKEN ou PAT, configurando a tag ghcr.io/<org>/<repo>:<tag>.

## 🧪 Collection do Postman

Uma collection do Postman está disponível para facilitar os testes da API:
- Caminho: ./docs/drivio.postman_collection.json

Como importar no Postman:
1. Abra o Postman.
2. Clique em Import.
3. Selecione o arquivo acima (arraste e solte ou navegue até ./docs/drivio.postman_collection.json).
4. Importe e ajuste o ambiente (URLs, tokens) conforme necessário.

Dicas:
- A API padrão roda em http://localhost:8080.
- Para endpoints protegidos, obtenha um token no Keycloak (issuer: http://localhost:8081) e use o header: Authorization: Bearer <token>.
