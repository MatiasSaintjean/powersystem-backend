# PowerSystem Backend

API REST para el arriendo simulado de equipos tecnológicos. Backend monolítico por capas con Java 17, Spring Boot 3, Maven, Spring Security, JWT, BCrypt, JPA, MySQL y Swagger/OpenAPI.

## Inicio con Docker

1. Copia `.env.example` a `.env` y reemplaza todas las claves de ejemplo por valores propios. `JWT_SECRET` debe tener al menos 32 caracteres.
2. Ejecuta `docker compose up --build -d`.
3. Comprueba `docker compose ps` y abre Swagger en <http://localhost/swagger-ui/index.html>.
4. Detén con `docker compose down`. Los datos persisten en `mysql_data`; `docker compose down -v` elimina ese volumen.

No publiques `.env` ni expongas MySQL (puerto 3306). El archivo `.gitignore` excluye secretos y artefactos de compilación.

## Desarrollo y pruebas

Requiere JDK 17 y Maven 3.9+. Define `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` y `JWT_SECRET`; luego ejecuta `mvn clean verify`. Las pruebas automatizadas usan H2.

## Cuentas de demostración

Si las tablas de usuarios están vacías, el inicializador crea `admin / Admin123`, `jperez / User123` y `mrojas / User123`, almacenando contraseñas BCrypt. Cámbialas antes de exponer públicamente la API.

## API

- Swagger UI: `/swagger-ui/index.html`
- OpenAPI: `/v3/api-docs`
- Catálogo: `GET /api/products`; CRUD de administrador: `/api/admin/products`
- Autenticación: `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`
- Carrito/cotización: `/api/cart`, `/api/cart/quote`
- Arriendos/devoluciones: `/api/rentals`, `/api/admin/rentals/{id}/return`

Ver la [documentación completa de API](documentacion/DOCUMENTACION_APIS.md).

Pagos solo simulados; no se realizan cobros reales.
