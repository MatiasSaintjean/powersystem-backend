# Documentación de APIs — PowerSystem

La referencia interactiva y el esquema OpenAPI se generan al ejecutar el backend:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html` (Docker: `http://localhost/swagger-ui/index.html`).
- OpenAPI: `http://localhost:8080/v3/api-docs` (Docker: `http://localhost/v3/api-docs`).

El backend usa JSON y rutas bajo `/api`. Códigos habituales: 200 lectura/actualización, 201 creación o confirmación, 204 eliminación/devolución, 400 validación, 401 autenticación vencida/ausente, 403 rol insuficiente, 404 recurso ausente, 409 conflicto de disponibilidad/código y 402 rechazo del pago simulado.

## Sesión

### `POST /api/auth/login`

```json
{ "usuario": "jperez", "clave": "User123" }
```

Devuelve `token`, `refreshToken` y `usuario` (`id`, `usuario`, `nombre`, `rol`, `email`, `direccion`, `comuna`). Las contraseñas están codificadas con BCrypt. El access token dura 30 minutos y contiene sujeto, identificador, rol, tipo, emisión, expiración e identificador único.

### `POST /api/auth/refresh`

```json
{ "refreshToken": "<refresh-token-vigente>" }
```

Verifica tipo, firma, vigencia y hash vigente; entrega un access token y refresh token nuevos. El refresh token tiene vigencia de 7 días. El servidor invalida el anterior para impedir su replay. El cliente conserva ambos en `sessionStorage` y los renueva antes de que expire el access token.

### `POST /api/auth/logout`

```json
{ "refreshToken": "<refresh-token-vigente>" }
```

Revoca el hash vigente de la sesión y responde 204. El access token expira por sí solo en 30 minutos.

## Catálogo

### `GET /api/products`

Público. Devuelve una lista con `id`, `codigo`, `nombre`, `categoria`, `precio`, `valorBase`, `stock`, `descripcion`, `imagen`, `activo` y `descuento`.

### `GET /api/products/{id}`

Público. Devuelve el producto activo o 404.

### `GET /api/admin/products`

Administrador. Devuelve activos e inactivos para el panel de gestión.

### `POST /api/admin/products`

Administrador. Ejemplo de body:

```json
{
  "codigo": "EQ-015", "nombre": "Notebook de prueba", "categoria": "Computación",
  "precio": 25000, "valorBase": 0, "stock": 4,
  "descripcion": "Equipo para uso académico.", "imagen": "/productos/notebook.jpg",
  "activo": true, "descuento": 0
}
```

### `PUT /api/admin/products/{id}`

Administrador. Mismo body que creación. Valida campos requeridos, rango de precio/stock/descuento y unicidad del código.

### `DELETE /api/admin/products/{id}`

Administrador. Elimina el producto del catálogo; los arriendos ya confirmados conservan las líneas históricas.

## Carrito

Todas requieren rol `user`; la identidad se toma del JWT, no de un `userId` en el body.

| Ruta | Body | Respuesta |
| --- | --- | --- |
| `GET /api/cart` | — | `{ "dias": 1, "items": [{"id":"equipo-1","cantidad":1}] }` |
| `POST /api/cart/items/{id}` | `{ "cantidad": 1 }` | Carrito actualizado; comprueba stock disponible. |
| `PUT /api/cart/items/{id}` | `{ "cantidad": 2 }` | Carrito actualizado. |
| `DELETE /api/cart/items/{id}` | — | Carrito actualizado. |
| `PUT /api/cart/days` | `{ "dias": 3 }` | Duración validada entre 1 y 365. |
| `GET /api/cart/quote` | — | Días, líneas con tarifa y subtotal, total. |

## Arriendos y devoluciones

### `POST /api/rentals`

Cliente. Body: `nombre`, `email`, `direccion`, `comuna`, `metodo` (`retiro` o `despacho`), `resultado` (`aprobado` o `rechazado`) y `aceptado` (`true`). El backend valida el body y obtiene precios y cantidades del carrito del usuario. Si el pago se rechaza, responde 402 sin persistir cambios. Si se aprueba, crea el arriendo, reduce stock y vacía el carrito dentro de una transacción.

### `GET /api/rentals`

Cliente recibe solo su propio historial. Administrador recibe todos los arriendos.

### `POST /api/admin/rentals/{id}/return`

Administrador. No requiere body. Cambia el estado a `Devuelto` y repone cada producto existente en una transacción; una devolución adicional responde 409 y no altera stock.

## Seguridad para probar en Swagger

1. Ejecuta `POST /api/auth/login` y copia el campo `token`.
2. Pulsa **Authorize** e ingresa el JWT como Bearer token.
3. Prueba rutas de catálogo y carrito. Inicia como cliente para estas últimas y como administrador para `/api/admin/**`.
4. Para renovar, llama `POST /api/auth/refresh` con su objeto JSON. El token de refresh no autentica rutas de negocio.
