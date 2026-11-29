# Verso

API em Spring Boot 4 e Java 17. Os dados ficam no PostgreSQL. A configuração sensível entra pelo `.env`.

## Requisitos

- Java 17
- PostgreSQL em execução
- O banco informado em `DB_URL` já criado. No exemplo, o banco se chama `verso`

O Maven vem no projeto pelo `mvnw.cmd`. Não é preciso instalar o Maven à parte.

## Configurar

Na raiz do projeto, copie o exemplo e ajuste usuário e senha:

```powershell
Copy-Item .env.example .env
```

O `.env` fica assim:

```properties
DB_URL=jdbc:postgresql://localhost:5432/verso
DB_USERNAME=postgres
DB_PASSWORD=sua_senha
```

Esse arquivo não entra no Git. O `application.properties` lê `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Sem `JPA_DDL_AUTO`, a aplicação usa `update` e cria ou atualiza as tabelas na subida.

## Rodar

Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. A documentação interativa fica em `http://localhost:8080/swagger-ui/index.html`.

Para conferir o endpoint de comentários, em outro terminal:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/comentarios -ContentType "application/json" -Body '{"texto":"Muito bom","nota":9,"dataComentario":"2026-11-22T22:22:00"}'
Invoke-RestMethod -Method Get -Uri http://localhost:8080/comentarios
```

## Docker

O `docker-compose.yml` sobe a API e um PostgreSQL em containers. O banco é criado automaticamente e os dados ficam no volume nomeado `pgdata`.

```powershell
docker compose up --build
```

A API fica em `http://localhost:8080` e o Swagger em `http://localhost:8080/docs`. Para parar:

```powershell
docker compose down
```

Para parar e apagar também os dados do banco:

```powershell
docker compose down -v
```

O Compose usa variáveis próprias, independentes do `.env` usado localmente. Os valores padrão estão no `docker-compose.yml` e podem ser sobrescritos no `.env`:

```properties
POSTGRES_DB=verso
POSTGRES_USER=verso
POSTGRES_PASSWORD=verso
API_PORT=8080
JPA_DDL_AUTO=update
```

A imagem da API é multi-stage, roda como usuário não-root e usa `DB_URL` apontando para o serviço `db` (não para `localhost`).
