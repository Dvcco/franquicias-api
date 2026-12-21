# Prueba Técnica

Prueba Tecnica para gestionar franquicias, sus sucursales y los productos ofertados en cada sucursal.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 (WebFlux, Spring Data MongoDB Reactive, Validation, Actuator) |
| Base de datos | MongoDB 6 (local en Docker o en Railway) |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5, Mockito, Reactor Test (StepVerifier), WebTestClient |
| Empaquetado | Docker multi-stage + Docker Compose |

## Endpoints

Base: `https://franquicias-api-production-d523b07b.up.railway.app/api/v1/franquicias`

| # | Método | Ruta | Descripción |
|---|---|---|---|
| 2 | POST | `/` | Crear franquicia |
| – | GET | `/` · `/{franquiciaId}` | Listar / consultar franquicias |
| 3 | POST | `/{franquiciaId}/sucursales` | Agregar sucursal a una franquicia |
| 4 | POST | `/{franquiciaId}/sucursales/{sucursalId}/productos` | Agregar producto a una sucursal |
| 5 | DELETE | `/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}` | Eliminar producto de una sucursal |
| 6 | PATCH | `/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock` | Modificar stock de un producto |
| 7 | GET | `/{franquiciaId}/productos/mayor-stock` | Producto con más stock por sucursal |
| + | PATCH | `/{franquiciaId}/nombre` | Actualizar nombre de franquicia |
| + | PATCH | `/{franquiciaId}/sucursales/{sucursalId}/nombre` | Actualizar nombre de sucursal |
| + | PATCH | `/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/nombre` | Actualizar nombre de producto |

Swagger: **https://franquicias-api-production-d523b07b.up.railway.app/swagger-ui.html** · Actuator: `https://franquicias-api-production-d523b07b.up.railway.app/actuator/health`

### Cuerpos de las peticiones

```json
// Crear/renombrar franquicia, sucursal o producto
{ "nombre": "Burger Co" }

// Agregar producto
{ "nombre": "Papas", "stock": 10 }

// Modificar stock
{ "stock": 25 }
```

### Ejemplo de respuesta: producto con más stock por sucursal

```json
[
  { "sucursalId": "ce1d…", "sucursalNombre": "Centro", "productoId": "7d18…", "productoNombre": "Gaseosa", "stock": 40 },
  { "sucursalId": "d76b…", "sucursalNombre": "Norte",  "productoId": "2856…", "productoNombre": "Helado",  "stock": 7 }
]
```

Las sucursales sin productos no aparecen. Si dos productos tienen el mismo stock, se devuelve el que se agregó primero.

### Errores

```json
{ "fecha": "...", "estado": 404, "error": "Not Found",
  "mensaje": "Franquicia abc no encontrada", "ruta": "/api/v1/franquicias/abc", "detalles": [] }
```

`400` validación / JSON inválido · `404` franquicia, sucursal o producto inexistente · `409` nombre duplicado.

## Despliegue local

### Opción 1: Docker Compose (recomendada)

Requisitos: Docker.

```bash
git clone <url-del-repositorio>
cd <carpeta-del-repositorio>
docker compose up -d --build
```

Levanta MongoDB y la API en `http://localhost:8080`. Para detener: `docker compose down` (agrega `-v` para borrar los datos).

### Opción 2: Maven + MongoDB

Requisitos: JDK 11 o superior y un MongoDB accesible. No hace falta instalar Maven: se incluye el wrapper.

```bash
# MongoDB local en Docker (si no tienes uno)
docker run -d --name mongo -p 27017:27017 mongo:6.0

# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Por defecto la aplicación se conecta a `mongodb://localhost:27017/prueba_tecnica`.

### Variables de entorno

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/prueba_tecnica` | Cadena de conexión a MongoDB |
| `SERVER_PORT` | `8080` | Puerto HTTP |

## Pruebas

```bash
./mvnw test        # Windows: mvnw.cmd test
```

Incluye pruebas unitarias del servicio (StepVerifier + Mockito, incluido el reintento por concurrencia) y del
controlador (`@WebFluxTest` + WebTestClient: códigos HTTP, validaciones y formato de respuesta).

## Ejemplo rápido con curl

```bash
U=http://localhost:8080/api/v1/franquicias
curl -X POST $U -H "Content-Type: application/json" -d '{"nombre":"Burger Co"}'
curl -X POST $U/{franquiciaId}/sucursales -H "Content-Type: application/json" -d '{"nombre":"Centro"}'
curl -X POST $U/{franquiciaId}/sucursales/{sucursalId}/productos -H "Content-Type: application/json" -d '{"nombre":"Papas","stock":10}'
curl -X PATCH $U/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}/stock -H "Content-Type: application/json" -d '{"stock":25}'
curl $U/{franquiciaId}/productos/mayor-stock
curl -X DELETE $U/{franquiciaId}/sucursales/{sucursalId}/productos/{productoId}
```
