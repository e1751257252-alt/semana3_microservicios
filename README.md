# Sistema de Reservas de Hotel "Los Andes" - Microservicios

Actividad de la semana 3 de Microservicios. Dos microservicios con base de datos propia,
un API Gateway NGINX y comunicación HTTP REST protegida con Resilience4j.

## Arquitectura

```
Cliente --> Gateway NGINX (80) --> svc-rooms        (8081) --> rooms-db        (PostgreSQL, 5433)
                               --> svc-reservations (8082) --> reservations-db (PostgreSQL, 5434)
                                          |
                                          +--- RestTemplate / WebClient ---> svc-rooms
```

- Database per Service: cada servicio solo accede a su propia base.
- svc-reservations consume a svc-rooms únicamente por HTTP REST.
- Cada servicio se organiza en `config`, `controller`, `dto`, `exception`, `mapper`, `model`,
  `repository`, `service` / `service/impl` (y `client` en svc-reservations).

| Método de svc-reservations | Cliente HTTP | Endpoint de svc-rooms |
|----------------------------|--------------|-----------------------|
| createReservation | RestTemplate | GET /rooms/{id}/availability |
| createReservation | WebClient | GET /rooms/{id} |
| getReservationById | RestTemplate | GET /rooms/{id} |
| getReservationsByEmail | WebClient | GET /rooms/{id} |
| checkout | RestTemplate | GET /rooms/{id} |

RestTemplate es síncrono y bloqueante. WebClient es reactivo y no bloqueante; como el
servicio es Spring MVC, aquí se usa `.block()` para obtener el resultado.

## Tecnologías

Java 17, Spring Boot 3.3.5, Maven, Spring Data JPA, Bean Validation, Lombok, Resilience4j,
PostgreSQL 16, NGINX, Docker Compose.

## Cómo levantar el proyecto

Solo se necesita Docker Desktop (el build de Maven se hace dentro del Dockerfile).

```bash
docker compose up -d --build
docker compose ps
```

Para bajar todo (con `-v` se borran también los datos):

```bash
docker compose down
docker compose down -v
```

## Endpoints (a través del gateway, puerto 80)

### svc-rooms
| Método | Ruta | Descripción | Éxito |
|--------|------|-------------|-------|
| GET   | /api/v1/rooms | Lista las habitaciones | 200 |
| GET   | /api/v1/rooms/{id} | Obtiene una habitación | 200 |
| POST  | /api/v1/rooms | Registra una habitación | 201 |
| GET   | /api/v1/rooms/{id}/availability | Consulta la disponibilidad | 200 |
| PATCH | /api/v1/rooms/{id}/availability | Actualiza: `{"availableRooms": n}` | 200 |

### svc-reservations
| Método | Ruta | Descripción | Éxito |
|--------|------|-------------|-------|
| POST  | /api/v1/reservations | Crea una reserva | 201 |
| GET   | /api/v1/reservations/{id} | Reserva con datos del cuarto | 200 |
| GET   | /api/v1/reservations/guest/{email} | Reservas de un huésped | 200 |
| PATCH | /api/v1/reservations/{id}/checkout | Registra la salida | 200 |

## Reglas de negocio y errores

- `roomNumber` es único (409).
- `availableRooms` debe estar entre 0 y `totalCapacity` (422).
- `checkOutDate` debe ser posterior a `checkInDate` (400). `totalNights` se calcula.
- No se permiten dos reservas ACTIVE del mismo email (sin distinguir mayúsculas) para la misma habitación (422).
- Sin disponibilidad no se crea la reserva: `Room is not available` (422).
- Solo se hace checkout de una reserva ACTIVE (422).
- Habitación o reserva inexistente: 404.

Crear una reserva **no descuenta** `availableRooms` en svc-rooms, porque el enunciado no lo
pide. La disponibilidad se cambia con el PATCH.

Todos los errores tienen el mismo formato, incluidos los del gateway (404, 502, 504):

```json
{
  "timestamp": "2026-12-30T10:00:12",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Room is not available",
  "path": "/api/v1/reservations"
}
```

## Resiliencia

Una instancia `svcRooms` compartida por los dos clientes HTTP
(`svc-reservations/src/main/resources/application.properties`).

| Patrón | Configuración |
|--------|---------------|
| Circuit Breaker | ventana 5, mínimo 3 llamadas, umbral 50 %, 10 s abierto, 2 llamadas en semiabierto |
| Retry | 3 intentos, 2 s de espera; no reintenta con el circuito abierto |
| Fallback | disponibilidad: 503; datos del cuarto: `Room information temporarily unavailable` |
| Timeouts | 2 s de conexión y de lectura |

El orden de los aspectos es `Retry( CircuitBreaker( método ) )`, por eso el `fallbackMethod`
está en `@Retry`. Una habitación inexistente (404) no cuenta como fallo ni se reintenta.

Con svc-rooms detenido, la primera petición puede tardar unos 12 s: son 3 intentos, 2 esperas
de 2 s y la resolución DNS de un contenedor apagado, que no está cubierta por el timeout de conexión.

## Pruebas

Importar `postman/Hotel_Los_Andes.postman_collection.json` en Postman (variable `baseUrl`,
carpetas `svc-rooms` y `svc-reservations`) o usar `pruebas.http` con REST Client de VS Code.
Los IDs de ejemplo suponen bases vacías (`docker compose down -v` y `docker compose up -d`).

| # | Prueba | Resultado |
|---|--------|-----------|
| 1 | Registrar 101 SINGLE, 102 DOUBLE y 201 SUITE | 201 |
| 2 | Crear reserva válida | 201 con datos del cuarto |
| 3 | Reservar habitación sin disponibilidad | 422 |
| 4 | Reserva duplicada | 422 |
| 5 | Consultar reserva por ID | 200 |
| 6 | Checkout | 200, COMPLETED |
| 7 | Checkout repetido | 422 |
| 8 | Crear reserva con svc-rooms detenido | 503 |
| 9 | Consultar reserva con svc-rooms detenido | 200 con mensaje de respaldo |
| 10 | Reiniciar svc-rooms | 201 y el circuito se cierra |

Las pruebas 8 a 10 requieren detener y arrancar el servicio a mano, así que conviene enviarlas
una por una:

```bash
docker compose stop svc-rooms     # antes de las pruebas 8 y 9
docker compose start svc-rooms    # antes de la prueba 10, esperar unos 20 s
```

Para ver reintentos y cambios de estado del circuito:

```bash
docker logs -f svc-reservations
curl http://localhost:8082/actuator/circuitbreakers
curl http://localhost:8082/actuator/health
```
