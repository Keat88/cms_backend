# Connectly Backend

Spring Boot 3 / Java 17 / MySQL 8 / JWT / Flyway backend for Connectly. This README covers the existing backend and Docker integration.

## Existing backend (preserved)
- **APIs/Security**: Existing REST endpoints, Spring Security, JWT auth, role/ownership rules unchanged.
- **Persistence**: Spring Data JPA + Hibernate + Flyway migrations in `src/main/resources/db/migration`.
- **Config**: `src/main/resources/application.properties` uses environment variables with safe local defaults.

## Docker files added

### `Dockerfile` (multi-stage)
- **Build stage**: `maven:3.9-eclipse-temurin-17` copies `pom.xml`, resolves dependencies for layer caching, copies `src`, runs `mvn -B -DskipTests clean package`.
- **Runtime stage**: `eclipse-temurin:17-jre-jammy` installs minimal `curl`, creates non-root `appuser`, copies built JAR, creates `/app/uploads`, exposes `8080`, runs `java $JAVA_OPTS -jar /app/app.jar`.
- **Why multi-stage**: Maven/build tools stay out of runtime image; smaller/cleaner runtime.

### `.dockerignore`
Excludes build output, IDE files, logs, `.env` secrets, uploads, and Docker docs from build context to speed builds and avoid leaking secrets.

### `compose.yaml`
Two services on `connectly-network` bridge network:

- **`mysql` (`connectly-mysql`)**: `mysql:8.0`, env from `.env`, port `${MYSQL_PORT:-3306}:3306` for local dev tools, named volume `connectly_mysql_data:/var/lib/mysql`, healthcheck `mysqladmin ping`, `restart: unless-stopped`.
- **`backend` (`connectly-backend`)**: builds from local `Dockerfile`, `env_file: .env`, maps `${SERVER_PORT:-8080}:8080`, waits for MySQL `service_healthy`, mounts `connectly_uploads:/app/uploads`, `restart: unless-stopped`.

**Important DB hostname**: backend uses `DB_URL=jdbc:mysql://mysql:3306/connectly_db...`. Inside Docker, `localhost` means the same container; MySQL is another container/service, so backend must connect to service name `mysql` over the Docker network.

### `.env.example` / `.env`
`.env.example` is the committed template. `.env` is local only (gitignored). Compose loads it via `env_file`. Do not hardcode real credentials in Dockerfile/compose.

Required vars (adapted to existing config names):
- `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`
- `SERVER_PORT`
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET`, `JWT_ACCESS_EXPIRATION`, `JWT_REFRESH_EXPIRATION` (also compatible with existing `JWT_ACCESS_EXPIRATION_MS`/`JWT_REFRESH_EXPIRATION_MS`)
- `CORS_ALLOWED_ORIGINS`, `UPLOAD_DIR`, `JAVA_OPTS`

### `application.properties` update
Preserved existing config. JWT expirations now accept Docker/env names while keeping old names as fallback:
`app.jwt.access-token-expiration-ms=${JWT_ACCESS_EXPIRATION_MS:${JWT_ACCESS_EXPIRATION:900000}}`

## Database persistence & backup

- **Named volume**: `connectly_mysql_data` persists MySQL data across container restarts, `docker compose down`, and container recreation.
- **Do not run** `docker compose down -v` during normal development; `-v` deletes named volumes and data.
- **Backup**:
  ```powershell
  docker compose exec mysql mysqldump -u$env:MYSQL_USER -p$env:MYSQL_PASSWORD connectly_db > backup.sql
  ```
- **Restore**:
  ```powershell
  Get-Content backup.sql | docker compose exec -T mysql mysql -u$env:MYSQL_USER -p$env:MYSQL_PASSWORD connectly_db
  ```

## Development vs production

- **Development**: expose backend 8080 and MySQL 3306 for Workbench; use `.env`; debug logging by `JAVA_OPTS`/logging env as needed.
- **Production**: use secure secrets manager/env injection, strong random `JWT_SECRET` (>=32 bytes), do not publish MySQL port, keep persistent volume/backups, run as non-root (already configured), set appropriate logging and TLS/reverse proxy externally.

## Docker commands

Build and start:
```powershell
docker compose up -d --build
```
Start:
```powershell
docker compose up -d
```
Stop containers (keeps containers):
```powershell
docker compose stop
```
Remove containers/network (keeps named volumes):
```powershell
docker compose down
```
Check containers:
```powershell
docker compose ps
```
Backend logs:
```powershell
docker compose logs -f backend
```
MySQL logs:
```powershell
docker compose logs -f mysql
```
Rebuild backend only:
```powershell
docker compose up -d --build backend
```

**`down` vs `down -v`**: `docker compose down` removes containers and default network but keeps named volumes (`connectly_mysql_data`, `connectly_uploads`), so DB data remains. `docker compose down -v` also removes named volumes, deleting database/upload data.

## Run Connectly with Docker

1. Copy env template and edit secrets:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Start:
   ```powershell
   docker compose up -d --build
   ```
3. Verify:
   ```powershell
   docker compose ps
   docker compose logs -f backend
   ```
4. API: `http://localhost:8080`, Swagger: `http://localhost:8080/swagger-ui.html`.

## Verification checklist (run manually)
- Docker image builds; MySQL healthy; backend starts and connects via `mysql:3306`.
- Flyway runs migrations; existing tables/data preserved (no `down -v`).
- JWT register/login/refresh works; contact CRUD works; admin/user permissions enforced.
- Frontend CORS origin allowed via `CORS_ALLOWED_ORIGINS`.
