# Telco Ventas

Aplicación para registrar, validar y supervisar ventas de servicios Telco Fija Hogar. Incluye backend Java/Spring Boot, frontend React/Vite y PostgreSQL.

La arquitectura y sus decisiones principales están resumidas en [docs/decisiones-tecnicas.md](docs/decisiones-tecnicas.md).

## Ejecución rápida con Docker

### Requisitos

- Docker Engine o Docker Desktop
- Docker Compose v2 (`docker compose`)

No es necesario instalar Java, Node.js ni PostgreSQL. Desde la raíz del repositorio:

```bash
docker compose up --build -d
```

Servicios disponibles:

| Servicio   | Dirección                                     |
| ---------- | --------------------------------------------- |
| Frontend   | `http://localhost:5173`                       |
| API        | `http://localhost:8080/api/v1`                |
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| PostgreSQL | `localhost:5433`                              |

## Documentación de la API

La especificación versionada está disponible en [docs/openapi.yaml](docs/openapi.yaml). Con el backend en ejecución también se puede consultar de forma interactiva en Swagger UI o descargar en JSON desde `http://localhost:8080/v3/api-docs`.

Para regenerar el archivo YAML desde la implementación actual, ejecutar desde la raíz del repositorio:

```bash
curl --fail --show-error http://localhost:8080/v3/api-docs.yaml --output docs/openapi.yaml
```

Para validar la estructura y las recomendaciones del estándar OpenAPI:

```bash
npx --yes @redocly/cli lint docs/openapi.yaml
```

El archivo puede importarse directamente en Postman o Insomnia. Los endpoints protegidos muestran el esquema `bearerAuth`: primero se ejecuta el login y luego se ingresa el token recibido en la autorización de tipo Bearer.

Para detener el sistema conservando la base de datos:

```bash
docker compose down
```

Para eliminar también el volumen y volver a crear tablas y seeds desde cero:

```bash
docker compose down -v
docker compose up --build -d
```

## Instalación manual

### Requisitos

- Java 21, con `java` disponible en `PATH`.
- Node.js 22 y npm, con `node` y `npm` disponibles en `PATH`.
- PostgreSQL 14 o superior, con el servidor iniciado.

Se puede comprobar la instalación antes de continuar:

```text
java -version
node --version
npm --version
```

### 1. Crear la base de datos

Crear una base vacía llamada `telco` mediante pgAdmin, DBeaver o la consola de PostgreSQL. No se requiere ejecutar manualmente `schema.sql` ni `data.sql`, porque el backend lo hará al iniciar.

Si la base ya existe, este paso se puede omitir. La conexión predeterminada utiliza `localhost:5432`, usuario `postgres` y contraseña `password`; más adelante se indican las variables para usar otros valores.

### 2. Ejecutar el backend

Linux:

```bash
cd backend
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Spring Boot ejecuta `schema.sql` y después `data.sql`. Ambos son idempotentes, por lo que reiniciar la aplicación no duplica los datos seed.

### 3. Ejecutar el frontend

En otra terminal, tanto en Linux como en Windows:

```bash
cd frontend
npm ci
npm run dev
```

### Variables de entorno

No es necesario crear un `.env` para usar la configuración predeterminada. Si se utilizan otras credenciales, configurar las variables del backend antes de iniciarlo:

| Variable               | Predeterminado                           |
| ---------------------- | ---------------------------------------- |
| `DB_URL`               | `jdbc:postgresql://localhost:5432/telco` |
| `DB_USERNAME`          | `postgres`                               |
| `DB_PASSWORD`          | `password`                               |
| `SERVER_PORT`          | `8080`                                   |
| `JWT_SECRET`           | clave de desarrollo incluida             |
| `JWT_EXPIRATION_MS`    | `3600000`                                |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173`                  |

El frontend utiliza `http://localhost:8080/api/v1` por defecto. Para cambiarlo, copiar `frontend/.env.example` como `frontend/.env` y modificar `VITE_API_URL`.

## Usuarios de prueba

| Rol           | Usuario       | Contraseña   |
| ------------- | ------------- | ------------ |
| Administrador | `admin`       | `Admin*123`  |
| Agente        | `agente1`     | `Agente*123` |
| Backoffice    | `back1`       | `Back*123`   |
| Supervisor    | `supervisor1` | `Sup*123`    |

El seed incluye siete ventas variadas y cinco decisiones auditadas. El administrador consulta la auditoría, el agente registra y revisa sus ventas, backoffice procesa pendientes y el supervisor consulta las ventas de su equipo.

## Verificación del proyecto

Backend:

```bash
cd backend
./mvnw test
```

Frontend:

```bash
cd frontend
npm run lint
npm run build
```
