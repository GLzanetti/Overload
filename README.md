# Overload

> Plataforma de acompanhamento de treinos de academia, construída como um conjunto de microsserviços em Java e Spring Boot.

Projeto de estudo em desenvolvimento. O gateway e o serviço de usuários estão prontos; treinos e métricas estão em andamento ou planejados (veja [Status](#status)). O plano completo de desenvolvimento está em [`plan.md`](plan.md).

## Visão geral

O Overload deve permitir que uma pessoa cadastre treinos e exercícios, registre carga e repetições ao longo do tempo e acompanhe sua evolução. Cada domínio (usuário, treinos, métricas) é um serviço com API e banco próprios, atrás de um gateway que centraliza a autenticação.

## Arquitetura

```mermaid
flowchart LR
    C[Cliente] -->|/api/**| G["gateway-service<br/>valida o JWT"]
    G -->|X-User-Id| U[usuario-service]
    G -.-> T[treinos-service]
    G -.-> M[metricas-service]
    U --> PU[(PostgreSQL)]
    T -.-> PT[(PostgreSQL)]
    M -.-> MG[(MongoDB)]
```

Linhas tracejadas indicam o que ainda está em desenvolvimento ou planejado.

1. O cliente chama o gateway em `/api/...`.
2. As rotas públicas (`/api/usuarios` e `/api/auth`) seguem direto para o serviço. Todas as outras exigem `Authorization: Bearer <token>`; sem token, ou com token inválido, o gateway responde `401`.
3. O gateway valida o JWT, extrai o id do usuário (claim `sub`) e o repassa ao serviço de destino no header `X-User-Id`.
4. O serviço usa esse id. Ele nunca vem do corpo da requisição.

## Status

| Componente | Estado | Observação |
| --- | --- | --- |
| `gateway-service` | Pronto | Proxy em Spring MVC com `RestClient`, validação central de JWT, rotas definidas por configuração |
| `usuario-service` | Pronto | Cadastro, login e emissão de JWT, com PostgreSQL |
| `treinos-service` | Em desenvolvimento | Treinos e exercícios, com PostgreSQL; ainda não publicado neste repositório |
| `metricas-service` | Planejado | Registro de carga e repetições e cálculo de evolução, com MongoDB |
| Docker e deploy na AWS | Planejado | Fase 2 (veja o [Roadmap](#roadmap)) |

## Decisões de arquitetura

- **JWT validado apenas no gateway.** Os serviços internos recebem a identidade pronta em `X-User-Id`, sem repetir a validação do token em cada um.
- **A identidade vem do token, não do corpo.** Nenhum endpoint recebe o id do usuário como parâmetro de entrada.
- **DTOs de entrada e saída.** As entidades JPA não são expostas pela API; o hash da senha nunca sai do serviço.
- **Senhas com BCrypt** e unicidade de e-mail garantida por restrição no banco, traduzida em erro `409`.
- **Um banco por serviço:** PostgreSQL para usuários e treinos, MongoDB para métricas.
- **Gateway manual primeiro.** Um proxy simples permite entender roteamento e propagação de identidade antes de migrar para o Spring Cloud Gateway (Fase 2).
- **Erros padronizados.** Todo erro de negócio devolve `status`, `mensagem`, `servico`, `timestamp`, `path` e `codigoErro`.

## Stack

Java 21, Spring Boot 4.0.7, Spring Web MVC, Spring Data JPA, Spring Security (BCrypt), JJWT 0.12.6, PostgreSQL, springdoc-openapi (Swagger UI) e Maven.

## API

Todas as chamadas abaixo passam pelo gateway (porta `8080` nos exemplos).

| Método | Rota | Acesso | Sucesso |
| --- | --- | --- | --- |
| `POST` | `/api/usuarios` | Público | `201` com os dados do usuário criado |
| `POST` | `/api/auth` | Público | `200` com o token de acesso |

Cadastro (`nome` obrigatório, `email` válido, `senha` de 8 a 30 caracteres):

```bash
curl -s -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Gabriel","email":"gabriel@example.com","senha":"senha-com-8-ou-mais"}'
```

```json
{ "id": 1, "nome": "Gabriel", "email": "gabriel@example.com", "criadoEm": "2026-11-12T23:40:00Z" }
```

Login:

```bash
curl -s -X POST http://localhost:8080/api/auth \
  -H "Content-Type: application/json" \
  -d '{"email":"gabriel@example.com","senha":"senha-com-8-ou-mais"}'
```

```json
{ "nome": "Gabriel", "accessToken": "<jwt>" }
```

Erros de negócio do `usuario-service`:

| Situação | Status | `codigoErro` |
| --- | --- | --- |
| E-mail já cadastrado | `409` | `EMAIL_JA_CADASTRADO` |
| E-mail ou senha incorretos | `401` | `CREDENCIAIS_INVALIDAS` |

```json
{
  "status": 409,
  "mensagem": "<texto do erro>",
  "servico": "usuario-service",
  "timestamp": "2026-11-12T23:41:00Z",
  "path": "/api/usuarios",
  "codigoErro": "EMAIL_JA_CADASTRADO"
}
```

A documentação interativa (Swagger UI) do `usuario-service` fica em `/swagger-ui.html`, na porta do próprio serviço.

## Configuração

Os arquivos `application.yml` não são versionados. Crie um em `src/main/resources/` de cada serviço, com o conteúdo abaixo (os valores de porta e banco são exemplos).

`usuario-service`:

```yaml
spring:
  application:
    name: usuario-service
  datasource:
    url: jdbc:postgresql://localhost:5432/overload_usuarios
    username: overload
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: update
server:
  port: 8081
jwt:
  secret: ${JWT_SECRET}    # Base64, com pelo menos 256 bits
  expiration: 3600000      # milissegundos (1 hora)
```

`gateway-service`:

```yaml
spring:
  application:
    name: gateway-service
server:
  port: 8080
gateway:
  rotas:                   # prefixo da rota (3º segmento do caminho) -> serviço de destino
    usuarios: http://localhost:8081
    auth: http://localhost:8081
  rotas-publicas:
    - /api/usuarios
    - /api/auth
jwt:
  secret: ${JWT_SECRET}    # o mesmo valor do usuario-service
```

O segredo do JWT precisa ser idêntico nos dois serviços. Para gerar um:

```bash
openssl rand -base64 32
```

## Como executar

Pré-requisitos: Java 21 e PostgreSQL 14 ou superior. O Maven vem incluso (`mvnw`).

```bash
# 1. banco (exemplo com Docker)
docker run -d --name overload-pg -p 5432:5432 \
  -e POSTGRES_USER=overload -e POSTGRES_PASSWORD=<senha> \
  -e POSTGRES_DB=overload_usuarios postgres:17

# 2. variáveis compartilhadas
export JWT_SECRET=$(openssl rand -base64 32)
export DB_PASSWORD=<senha>

# 3. serviços, cada um em um terminal
cd usuario-service && ./mvnw spring-boot:run
cd gateway-service && ./mvnw spring-boot:run
```

## Estrutura do repositório

```
overload/
├── gateway-service/    # roteamento e validação de JWT
├── usuario-service/    # cadastro, login e emissão de token
├── plan.md             # plano de desenvolvimento e decisões por serviço
└── LICENSE
```

## Limitações conhecidas

- O `usuario-service` não autentica requisições por conta própria: toda a proteção está no gateway. Os serviços internos só devem ser acessíveis pela rede interna ou pelo gateway.
- O gateway ainda não trata um prefixo de rota desconhecido com uma resposta de erro própria.
- Os testes automatizados se limitam, por enquanto, ao carregamento de contexto do Spring. Testes unitários e de integração são o próximo passo.
- Ainda não há containers para os serviços nem pipeline de integração contínua.

## Roadmap

Fase 1 (em andamento):

- [x] `gateway-service` com validação central de JWT
- [x] `usuario-service` com cadastro, login e emissão de token
- [ ] `treinos-service`: treinos e exercícios, com acesso restrito ao usuário dono
- [ ] `metricas-service`: carga e repetições por exercício e data, e evolução calculada em tempo real
- [ ] Testes unitários e de integração

Fase 2:

- [ ] Dockerfile por serviço e `docker-compose.yml`
- [ ] Deploy na AWS (EC2), evoluindo para ALB, Auto Scaling e múltiplas zonas de disponibilidade
- [ ] Migração do gateway manual para o Spring Cloud Gateway
- [ ] Mensageria entre serviços (Kafka ou RabbitMQ, ainda a definir)
- [ ] Integração contínua com GitHub Actions

## Licença

Veja o arquivo [`LICENSE`](LICENSE).
