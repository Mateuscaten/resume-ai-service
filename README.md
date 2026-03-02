# Resume AI Service

Backend Spring Boot para gerenciamento de disciplinas, aulas e resumos com suporte a IA (Content Generator) e upload de arquivos.

## Stack
- Java 21
- Spring Boot 3.3
- PostgreSQL
- Flyway
- JWT (auth)
- OpenAPI/Swagger

## Setup
1. Preencha o arquivo `.env` com os valores necessários.
2. Suba o banco:
   - `docker compose up -d`
3. Execute a aplicação:
   - `./mvnw spring-boot:run`

## Endpoints principais
- Auth
  - `POST /auth/login`
- Disciplinas
  - `GET|POST /api/disciplines`
  - `GET|PUT|DELETE /api/disciplines/{id}`
- Aulas
  - `GET|POST /api/lessons`
  - `GET|PUT|DELETE /api/lessons/{id}`
- Resumos
  - `GET|POST /api/summaries`
  - `GET|PUT|DELETE /api/summaries/{id}`
  - `GET /api/summaries/by-lesson/{lessonId}`

## IA (via backend)
- Preview de texto extraído de arquivo (`pdf`, `docx`, `txt`):
  - `POST /api/ai/extract-text` (multipart, campo `file`)
- Gerar resumo com texto extraído:
  - `POST /api/ai/summaries/from-text`
- Gerar resumo por tema/tópico:
  - `POST /api/ai/summaries/from-topic`

Todos os endpoints `/api/**` exigem JWT no header `Authorization: Bearer <token>`.

## Swagger
- `http://localhost:8080/swagger-ui.html`

## Testes
- Rodar: `./mvnw test`
