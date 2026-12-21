# API de Franquicias

API REST **reactiva** para gestionar franquicias, sus sucursales y los productos ofertados en cada sucursal.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 (WebFlux, Spring Data MongoDB Reactive, Validation, Actuator) |
| Base de datos | MongoDB 6 (local en Docker o **MongoDB Atlas** en la nube) |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit 5, Mockito, Reactor Test (StepVerifier), WebTestClient |
| Empaquetado | Docker multi-stage + Docker Compose |

## Diseño

- **Modelo de datos:** cada franquicia es un único documento de MongoDB con sus sucursales y productos embebidos.
  Así cada operación es una escritura atómica sobre un solo documento y la consulta del producto con más stock
  se resuelve con una sola lectura.
- **Concurrencia:** el documento tiene un campo `@Version` (bloqueo optimista). Si dos peticiones modifican la misma
  franquicia a la vez, la que pierde reintenta el ciclo leer → modificar → guardar (hasta 3 veces) en lugar de
  sobrescribir los cambios de la otra.
- **Programación reactiva y funcional:** WebFlux + Reactor (`Mono`/`Flux`) de punta a punta, sin llamadas bloqueantes.
  Las modificaciones se expresan como funciones (`Function<Franchise, T>`) que se aplican sobre el agregado.
- **Reglas de negocio:** nombre de franquicia único (índice único en MongoDB); nombre de sucursal único dentro de la
  franquicia y nombre de producto único dentro de la sucursal (sin distinguir mayúsculas); stock ≥ 0.
- **Capas:** `controller` → `service` → `repository`, con la lógica del agregado en `domain` y errores centralizados en
  `GlobalExceptionHandler` (respuestas 400 / 404 / 409 con un formato uniforme).

```
src/main/java/com/prueba/franquicias
├── controller/   FranchiseController (endpoints REST)
├── service/      FranchiseService (casos de uso, reintentos)
├── repository/   FranchiseRepository (ReactiveMongoRepository)
├── domain/       Franchise, Branch, Product
├── dto/          Peticiones y respuestas
└── exception/    Excepciones y manejador global
```

## Endpoints

Base: `http://localhost:8080/api/v1/franchises`

| # | Método | Ruta | Descripción |
|---|---|---|---|
| 2 | POST | `/` | Crear franquicia |
| – | GET | `/` · `/{franchiseId}` | Listar / consultar franquicias |
| 3 | POST | `/{franchiseId}/branches` | Agregar sucursal a una franquicia |
| 4 | POST | `/{franchiseId}/branches/{branchId}/products` | Agregar producto a una sucursal |
| 5 | DELETE | `/{franchiseId}/branches/{branchId}/products/{productId}` | Eliminar producto de una sucursal |
| 6 | PATCH | `/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Modificar stock de un producto |
| 7 | GET | `/{franchiseId}/products/top-stock` | Producto con más stock por sucursal |
| + | PATCH | `/{franchiseId}/name` | Actualizar nombre de franquicia |
| + | PATCH | `/{franchiseId}/branches/{branchId}/name` | Actualizar nombre de sucursal |
| + | PATCH | `/{franchiseId}/branches/{branchId}/products/{productId}/name` | Actualizar nombre de producto |

Documentación interactiva: **http://localhost:8080/swagger-ui.html** · Salud: `http://localhost:8080/actuator/health`

### Cuerpos de las peticiones

```json
// Crear/renombrar franquicia, sucursal o producto
{ "name": "Burger Co" }

// Agregar producto
{ "name": "Papas", "stock": 10 }

// Modificar stock
{ "stock": 25 }
```

### Ejemplo de respuesta del endpoint 7

```json
[
  { "branchId": "ce1d…", "branchName": "Centro", "productId": "7d18…", "productName": "Gaseosa", "stock": 40 },
  { "branchId": "d76b…", "branchName": "Norte",  "productId": "2856…", "productName": "Helado",  "stock": 7 }
]
```

Las sucursales sin productos no aparecen en el listado. Si hay empate, se devuelve el primer producto registrado.

### Errores

```json
{ "timestamp": "...", "status": 404, "error": "Not Found",
  "message": "Franquicia abc no encontrada", "path": "/api/v1/franchises/abc", "details": [] }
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

Por defecto la aplicación se conecta a `mongodb://localhost:27017/franquicias`.

### Usar MongoDB Atlas (nube)

1. Crear un cluster gratuito (M0) en [MongoDB Atlas](https://www.mongodb.com/atlas), un usuario de base de datos
   y permitir la IP de acceso en *Network Access*.
2. Copiar la cadena de conexión y exportarla en la variable `MONGODB_URI`:

```bash
# Linux / macOS
export MONGODB_URI="mongodb+srv://<usuario>:<password>@<cluster>.mongodb.net/franquicias?retryWrites=true&w=majority"
./mvnw spring-boot:run          # o: docker compose up -d --build api

# Windows (PowerShell)
$env:MONGODB_URI="mongodb+srv://<usuario>:<password>@<cluster>.mongodb.net/franquicias?retryWrites=true&w=majority"
.\mvnw.cmd spring-boot:run
```

### Variables de entorno

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/franquicias` | Cadena de conexión a MongoDB |
| `SERVER_PORT` | `8080` | Puerto HTTP |

## Pruebas

```bash
./mvnw test        # Windows: mvnw.cmd test
```

Incluye pruebas unitarias del servicio (StepVerifier + Mockito, incluido el reintento por concurrencia) y del
controlador (`@WebFluxTest` + WebTestClient: códigos HTTP, validaciones y formato de respuesta).

## Ejemplo rápido con curl

```bash
U=http://localhost:8080/api/v1/franchises
curl -X POST $U -H "Content-Type: application/json" -d '{"name":"Burger Co"}'
curl -X POST $U/{franchiseId}/branches -H "Content-Type: application/json" -d '{"name":"Centro"}'
curl -X POST $U/{franchiseId}/branches/{branchId}/products -H "Content-Type: application/json" -d '{"name":"Papas","stock":10}'
curl -X PATCH $U/{franchiseId}/branches/{branchId}/products/{productId}/stock -H "Content-Type: application/json" -d '{"stock":25}'
curl $U/{franchiseId}/products/top-stock
curl -X DELETE $U/{franchiseId}/branches/{branchId}/products/{productId}
```
