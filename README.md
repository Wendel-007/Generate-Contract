# Contract Generator API

API para geração e gerenciamento de contratos com integração ao Assinafy para assinatura digital.

## Base URL
```
/api/contracts
```

## Endpoints

### 1. Criar Contrato
**POST** `/api/contracts`

Cria um novo contrato e envia para assinatura no Assinafy.

**Request Body:**
```json
{
  "contractorFullName": "string",
  "contractorCpfCnpj": "string",
  "contractorEmail": "string",
  "contractedFullName": "string", 
  "contractedCpfCnpj": "string",
  "contractedEmail": "string",
  "contractValue": "decimal",
  "startDate": "YYYY-MM-DD",
  "termMonths": "integer",
  "cityState": "string",
  "contractDescription": "string"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "contractorFullName": "João Silva",
  "assinafyDocumentId": "doc_123",
  "assinafyStatus": "pending_signature",
  "createdAt": "2024-01-15",
  // ... demais campos
}
```

### 2. Listar Contratos
**GET** `/api/contracts`

Retorna lista paginada de contratos.

**Query Parameters:**
- `page`: número da página (padrão: 0)
- `size`: tamanho da página (padrão: 20)
- `sort`: ordenação (ex: `id,desc`)

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "contractorFullName": "João Silva",
      "assinafyStatus": "signed",
      // ... demais campos
    }
  ],
  "totalElements": 100,
  "totalPages": 5,
  "size": 20,
  "number": 0
}
```

### 3. Buscar Contrato por ID
**GET** `/api/contracts/{id}`

Retorna um contrato específico.

**Response:** `200 OK`
```json
{
  "id": 1,
  "contractorFullName": "João Silva",
  "contractorCpfCnpj": "12345678901",
  "contractValue": 5000.00,
  "assinafyDocumentId": "doc_123",
  "assinafyStatus": "signed",
  "lastStatusCheck": "2024-01-15T10:30:00",
  // ... demais campos
}
```

### 4. Sincronizar Status de Todos os Contratos
**POST** `/api/contracts/sync-all-status`

Atualiza o status de assinatura de todos os contratos com o Assinafy.

**Response:** `200 OK`
```json
{
  "message": "Sincronização concluída",
  "contractsUpdated": 15
}
```

### 5. Atualizar Contrato
**PUT** `/api/contracts/{id}`

Atualiza os dados de um contrato existente.

**Request Body:** Mesmo formato do POST

**Response:** `200 OK`
```json
{
  "id": 1,
  "contractorFullName": "João Silva Santos",
  // ... campos atualizados
}
```

### 6. Excluir Contrato
**DELETE** `/api/contracts/{id}`

Remove um contrato do sistema.

**Response:** `204 No Content`

## Status de Assinatura (Assinafy)

- `pending_signature`: Aguardando assinatura
- `certificated`: Assinado por todos

## Códigos de Erro

- `400`: Dados inválidos
- `409`: Contrato duplicado
- `404`: Contrato não encontrado
- `500`: Erro de integração com Assinafy

## Validações

- Todos os campos são obrigatórios
- Email deve ter formato válido
- CPF/CNPJ deve ter formato válido
- Não é permitido criar contratos duplicados (mesmo contratante, contratado, descrição e data)

## Integração Assinafy

A API integra automaticamente com o Assinafy para:
- Criar documento PDF do contrato
- Registrar signatários
- Criar processo de assinatura
- Sincronizar status das assinaturas

## Configuração (application.yml)

```yaml
spring:
  h2:
    console:
      enabled: true
      path: /h2-console
      settings:
        web-allow-others: true
 
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
 
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
 
# Configuração CORS
cors:
  allowedOrigins:
    - "http://localhost:3000"
  sql:
    init:
      mode: always

# Configurações do Assinafy
assinafy:
  url: https://api.assinafy.com.br/v1
  apiKey: YOUR_API_KEY_HERE
  workspaceId: YOUR_WORKSPACE_ID_HERE

logging:
  level:
    com.contract_generator: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## Comandos Gradle

### Executar a aplicação
```bash
# Windows
./gradlew bootRun

# Linux/Mac
./gradlew bootRun
```

### Build do projeto
```bash
# Compilar e gerar JAR
./gradlew build

# Limpar build anterior
./gradlew clean

# Build completo (clean + build)
./gradlew clean build
```
