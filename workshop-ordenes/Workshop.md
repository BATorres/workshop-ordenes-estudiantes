# Workshop CQRS — Sistema de Órdenes (Java + Spring Boot WebFlux + Arquitectura Hexagonal)

Laboratorio práctico de 75–90 minutos, en el stack que usamos a diario: **Java 17, Spring Boot 3 (WebFlux, `Mono`/`Flux`), Lombok, MapStruct, Maven, arquitectura hexagonal**, con la misma estructura de carpetas y nombrado de nuestros proyectos. Cada equipo evoluciona un servicio de órdenes hacia CQRS con Read Model, outbox, consistencia eventual, idempotencia y Dead Letter Queue.

No requiere Docker, Redis, base de datos ni broker: los adapters de salida simulan Redis con mapas en memoria (`XxxCacheAdapter`), justamente para que sean reemplazables (ver Paso 9).


---

## Parte 1 — Preparación (una sola vez por equipo, 5 min)

**Requisitos:** JDK 17 o superior (`java -version`) y un IDE con soporte Maven. Maven viene incluido vía wrapper (`mvnw`). **Activen el procesamiento de anotaciones** en el IDE (IntelliJ: *Settings → Build → Compiler → Annotation Processors → Enable*) y el plugin de Lombok: sin eso el IDE marcará errores falsos en clases que Maven compila bien (por ejemplo `OrderMapper cannot be resolved` o getters inexistentes).

1. Descompriman el zip y abran la carpeta `workshop-ordenes` como proyecto Maven.
2. Corran los tests:
   ```bash
   ./mvnw test          # Windows: mvnw.cmd test
   ```
   **Van a ver casi todo en rojo. Es lo esperado**: cada test es la especificación de un paso. Solo `HexagonalArchitectureTest` está en verde, y **tiene que seguir en verde hasta el final**.
3. Para correr un solo paso: `./mvnw test -Dtest=Paso2CommandsTest`.
4. Para levantar la API (útil desde el Paso 5): `./mvnw spring-boot:run` → `http://localhost:8080`. El contrato completo está en `src/main/resources/openapi.yaml`.

> En PowerShell, `curl` es un alias de `Invoke-WebRequest`. Usen `curl.exe` (el real) o Git Bash. Los ejemplos de abajo están en `curl`.

> **La solución de referencia la tiene el facilitador.** Pedir una pista es válido; pedir la solución completa es perderse el ejercicio.

### Mapa del proyecto

```
src/main/java/com/workshop/ordenes
├── domain/                              Modelos (Lombok). Sin Spring. YA ARMADO
│   Order, OrderItem, OrderStatus                  Write Model
│   OrderSummary, OrderSummaryLine, CustomerStats  Read Models
│   OrderEvent, OrderEventType, DeadLetter, ReconciliationReport, Customer, Product
├── application/
│   ├── input/port/                      Lo que el mundo le pide al dominio (interfaces). YA ARMADO
│   │   OrderCommandInputPort, OrderQueryInputPort, OrderProjectionInputPort
│   ├── output/port/                     Lo que el dominio le pide al mundo (interfaces). YA ARMADO
│   │   OrderOutputPort, CatalogOutputPort, OutboxOutputPort,
│   │   OrderSummaryOutputPort, CustomerStatsOutputPort, DeadLetterOutputPort
│   └── service/                         ← ACÁ SE TRABAJA (4 clases)
│       OrderCommandServiceImpl                Paso 2
│       OrderQueryServiceImpl                  Paso 3
│       OrderSummaryAssembler                  Paso 4
│       OrderProjectionServiceImpl             Pasos 5, 7 y 8
├── infrastructure/                      YA ARMADO (salvo el bonus del Paso 9)
│   ├── exception/                       Excepciones de negocio + GlobalExceptionHandler + ErrorResponse
│   ├── input/adapter/
│   │   ├── rest/                        Contratos OrderCommandApi / OrderQueryApi + DTOs request/response
│   │   │   └── impl/                    OrderCommandController, OrderQueryController, DebugController
│   │   └── scheduler/                   OrderProjectorSchedulerAdapter (@Scheduled reactivo cada 2s)
│   └── output/adapter/                  XxxCacheAdapter / CatalogAdapter (implementan los puertos de salida)
│       ├── config/                      SchedulingConfiguration
│       └── mapper/                      OrderMapper (MapStruct: DTO <-> dominio)
└── util/                                LogUtil, IdGenerator (@UtilityClass)
src/main/resources/                      application.yml, openapi.yaml
```

**Solo se editan las 4 clases de `application/service`.** Cada una tiene un comentario de cabecera con las reglas del paso y un `TODO Paso N` con pistas en cada método.

### Datos semilla

Cliente `c1` (Ana Torres). Productos `p1` (Mouse, 15) y `p2` (Teclado, 45).

### Reglas del juego (hexagonal)

`HexagonalArchitectureTest` (ArchUnit) protege 5 reglas de dependencia y les dice qué clase la rompió:

1. `domain` no depende de nada de afuera (ni Spring, ni `application`, ni `infrastructure`).
2. Los puertos (`input/port`, `output/port`) solo dependen del dominio.
3. `application` no depende de los adapters ni de `org.springframework.web`. Única excepción por estructura del proyecto: puede usar `infrastructure.exception`, porque las excepciones de negocio viven ahí.
4. Los adapters de entrada hablan con los **puertos de entrada**, nunca con `application.service` ni con puertos de salida.
5. Los adapters de salida no dependen de los adapters de entrada ni de los servicios.

### Mini-guía reactiva (léanla antes del Paso 2)

- `Mono<T>` = 0 o 1 elemento; `Flux<T>` = 0..N. **Nada se ejecuta hasta que alguien se suscribe**: un `orderOutputPort.saveOrder(x);` suelto que no se encadena **nunca corre**. Encadenen con `flatMap` / `then` y devuelvan la cadena.
- Un `Mono` vacío = "no encontrado". `switchIfEmpty(Mono.error(...))` lo convierte en error; `defaultIfEmpty(valor)` en un valor por defecto.
- Errores de negocio: se emiten con `Mono.error(new XxxException(...))`, no con `throw`.
- `.then(otroMono)` ejecuta el siguiente paso después del actual descartando su resultado; envuelvan con `Mono.defer(() -> ...)` si el siguiente paso no debe armarse hasta que el anterior termine bien.
- `concatMap` procesa en orden (lo que queremos con eventos); `flatMap` puede intercalar.
- En tests se usa `StepVerifier` (o `.block()`, solo en tests).

---

## Parte 2 — Laboratorio guiado

### Paso 1 — Leer el modelo y los puertos (5 min, sin código)

Antes de escribir nada, respondan en equipo (las respuestas van al entregable 4 y 10):

1. ¿Cuál es el **Write Model** y cuál el **Read Model**? ¿Qué tiene `OrderSummary` que `Order` no tiene, y por qué?
2. ¿Por qué existe `CustomerStats`? (pista: miren `withOrderAdded` y `withOrderRemoved`. Vuelve en el Paso 7.)
3. Miren `application/input/port` y `application/output/port`. ¿Alguno menciona una tecnología concreta (Redis, HTTP, Spring)?

### Paso 2 — Commands (15 min) · `OrderCommandServiceImpl` · test: `Paso2CommandsTest`

Patrón de cada command: **validar → cambiar el Write Model → publicar un evento en la outbox**.

| Método | Reglas de negocio | Evento a la outbox |
|---|---|---|
| `createOrder` | Cliente debe existir · al menos 1 item · `quantity` > 0 · cada producto debe existir. Todo error es `ValidationException`. Guarda la orden `PENDING`. | `ORDER_CREATED` |
| `payOrder` | Inexistente → `OrderNotFoundException`. Solo se paga una orden `PENDING` (si no, `InvalidStateTransitionException`). | `ORDER_PAID` |
| `cancelOrder` | Igual, y solo se cancela una orden `PENDING` (una pagada sería un reembolso: fuera de alcance). | `ORDER_CANCELLED` |

Pistas:
- La clase ya trae los métodos privados con nombre y una pista cada uno (`validateCustomerExists`, `validateItems`, `buildPendingOrder`, `changeStatusOfPendingOrder`, `publishOrderEvent`...). Implementen esos y compongan la cadena en los tres métodos públicos.
- Validen **antes** de guardar ni publicar: una orden inválida no debe dejar rastro en la outbox.
- Un Command **no devuelve datos del Read Model**: devuelve el id y listo.

Con la API corriendo:

```bash
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" \
  -d '{"customerId":"c1","items":[{"productId":"p1","quantity":2}]}'
# -> 201 {"orderId":"<uuid>"}   (guarden el orderId)

curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" \
  -d '{"customerId":"no-existe","items":[]}'
# -> 400 {"error":"Customer not found"}
```

### Paso 3 — Queries (5 min) · `OrderQueryServiceImpl` · test: `Paso3QueriesTest`

Cuatro métodos de una línea: `getOrderById` lee del **Write Model**; `getOrderSummaryById`, `getOrderSummariesByCustomer` y `getCustomerStats` leen **solo del Read Model**. No lancen excepciones: un `Mono` vacío ya significa "no encontrado" y el controller lo traduce a `404`.

```bash
curl http://localhost:8080/orders/<orderId>          # 200: la orden completa (Write Model)
curl http://localhost:8080/orders/<orderId>/summary  # 404 — ES ESPERADO, nadie llena el Read Model todavía
```

El `404` no es un bug: Command y Query ya están separados en código antes de que el Read Model tenga datos.

### Paso 4 — Read Model desnormalizado (10 min) · `OrderSummaryAssembler` · test: `Paso4SummaryAssemblerTest`

Convertir una `Order` (solo ids) en un `OrderSummary` listo para mostrar, **sin que la query haga joins después**:

- `customerName` desde el catálogo (si no existe, el `customerId`).
- Una `OrderSummaryLine(name, quantity, subtotal)` por item (si el producto no existe: el `productId` como nombre y subtotal cero).
- `total` = Σ subtotales, con `BigDecimal`.

> Pregunta para el equipo: ¿por qué resolver los nombres **una sola vez acá** (al proyectar) y no en cada query?

### Paso 5 — El projector: outbox → Read Model (20 min) · `OrderProjectionServiceImpl` · test: `Paso5ProjectionTest` — el corazón del ejercicio

Completar el flujo `updateReadModel → loadOrderOrFail → applyEventToReadModel → projectXxx` (por ahora **sin** idempotencia: es el Paso 7, a propósito):

- Cargar la `Order` del evento. Si no existe → `OrderNotFoundException`.
- `ORDER_CREATED` → armar el summary con el `OrderSummaryAssembler`, guardarlo y **sumar** la orden a las `CustomerStats` del cliente.
- `ORDER_PAID` → actualizar el `status` del summary existente.
- `ORDER_CANCELLED` → actualizar el `status` y **restar** la orden de las `CustomerStats`.

Nota de diseño: `OrderProjectionServiceImpl` **no tiene `@Scheduled` ni sabe que existe**. Quien lo dispara es un adapter de entrada (`OrderProjectorSchedulerAdapter`). Separar "la lógica de sincronizar" de "cada cuánto se dispara" es hexagonal puro: el disparador es un adapter, la lógica es un caso de uso.

Prueben con la API corriendo:

```bash
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" \
  -d '{"customerId":"c1","items":[{"productId":"p1","quantity":2}]}'
# esperen 2-3 segundos (el scheduler corre cada 2s)
curl http://localhost:8080/orders/<orderId>/summary     # 200: customerName, total 30, status PENDING
curl -X PUT http://localhost:8080/orders/<orderId>/pay
# esperen 2-3 segundos
curl http://localhost:8080/orders/<orderId>/summary     # status PAID
curl http://localhost:8080/customers/c1/stats           # orderCount y totalAmount
```

Si llegaron hasta acá, tienen un **Nivel 4 simulado completo**: Command → Write Model → Outbox → Projector → Read Model → Query.

### Paso 6 — Reproducir la consistencia eventual (5 min) · test: `Paso6ConsistencyTest`

No hay que escribir código: hay que **observar**. Apaguen el projector con la propiedad ya prevista:

1. En `src/main/resources/application.yml` pongan `workshop.projector.enabled: false` y reinicien la app (`OrderProjectorSchedulerAdapter` ya no se registra: no hay que tocar código).
2. Sin esperar nada:
   ```bash
   curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" \
     -d '{"customerId":"c1","items":[{"productId":"p2","quantity":1}]}'
   curl http://localhost:8080/orders/<orderId>/summary   # 404
   curl http://localhost:8080/orders/<orderId>           # 200
   ```
   `201 Created` seguido de `404 Not Found`: el Write Model ya tiene la orden y el Read Model no. Es exactamente el diagrama de la slide de consistencia eventual.
3. `Paso6ConsistencyTest` prueba lo mismo de punta a punta con `WebTestClient`: corre con el projector apagado y lo dispara a mano.

**Pregunta guía:** ¿Qué le mostrarían a un usuario real en este momento, en vez de un 404? (read-your-writes, optimistic UI, polling corto — slide de estrategias.)

> Dejen `workshop.projector.enabled: false` para los Pasos 7 y 8: los van a probar mejor con el projector apagado.

### Paso 7 — Idempotencia (10 min) · `OrderProjectionServiceImpl` · test: `Paso7IdempotenceTest`

Los brokers reales entregan **al menos una vez**: el mismo mensaje puede llegar dos veces.

En `updateReadModel`:
- Antes de aplicar: `outboxOutputPort.isEventProcessed(eventId)`. Si ya fue procesado → ignorarlo (`LogUtil.logDuplicateEventSkipped`) y devolver `Mono.empty()`.
- Si no → aplicarlo y, **solo si todo salió bien**, `outboxOutputPort.markEventAsProcessed(eventId)`.

**Por qué el test usa `CustomerStats`:** `OrderSummary` se pisa al guardarlo, así que un duplicado ni se nota. `CustomerStats` se **incrementa**: sin idempotencia, `orderCount` pasa de 1 a 2.

Prueba manual (con el projector apagado, para que solo actúen sus eventos manuales; `/_debug/events` simula un consumer de broker entregando un mensaje):

```bash
# reinicien la app para partir de cero, creen una orden y guarden el orderId
curl -X POST http://localhost:8080/_debug/events -H "Content-Type: application/json" \
  -d '{"eventId":"evento-repetido","type":"ORDER_CREATED","orderId":"<orderId>"}'
# el MISMO body otra vez:
curl -X POST http://localhost:8080/_debug/events -H "Content-Type: application/json" \
  -d '{"eventId":"evento-repetido","type":"ORDER_CREATED","orderId":"<orderId>"}'

curl http://localhost:8080/customers/c1/stats   # orderCount debe ser 1
```

**Para confirmar que el problema era real:** desactiven temporalmente la guarda, reinicien y repitan: ahora `orderCount` es 2. Vuelvan a activarla.

### Paso 8 — Dead Letter Queue y reconciliación (10 min) · `OrderProjectionServiceImpl` · test: `Paso8DeadLetterAndReconcileTest`

Dos cambios:

1. `sendToDeadLetterQueue`: guardar un `DeadLetter` (evento + mensaje del error) y usarlo desde el `onErrorResume` de `projectEvent`. Sin esto, un evento que falla **se pierde en silencio** (ya salió de la outbox y nadie lo va a reintentar).
2. `findOrdersMissingFromReadModel`: las órdenes del Write Model (`findAllOrders`) que **no** tienen summary en el Read Model. Devolver un `ReconciliationReport(cantidad, ids)`.

```bash
# DLQ: un evento que referencia una orden que no existe
curl -X POST http://localhost:8080/_debug/events -H "Content-Type: application/json" \
  -d '{"eventId":"evento-malo-1","type":"ORDER_CREATED","orderId":"no-existe"}'
curl http://localhost:8080/_debug/dead-letters
# -> una entrada con el evento y el error, en vez de haberse perdido

# Reconciliación: con el projector apagado, creen 2-3 órdenes y:
curl http://localhost:8080/_debug/reconcile
# -> missingCount = cantidad de órdenes creadas, y sus ids
```

Con esto completaron el ciclo: **Command → Outbox → Projector → Read Model**, con manejo explícito de fallas (DLQ), duplicados (idempotencia) y divergencias (reconciliación).

Cuando terminen: `./mvnw test` debe dar **29 tests en verde**, incluyendo `HexagonalArchitectureTest`.

### Paso 9 (bonus) — Probar que es hexagonal de verdad: cambiar un adapter (15 min)

La promesa de la arquitectura hexagonal: **cambiar la tecnología no toca la lógica**. Demuéstrenlo:

1. Creen un segundo adapter de `OrderSummaryOutputPort` en `infrastructure/output/adapter/` (por ejemplo `OrderSummaryRedisAdapter` con `ReactiveRedisTemplate` si tienen Redis disponible, o uno que persista en un archivo JSON).
2. Quiten el `@Component` de `OrderSummaryCacheAdapter` para que el nuevo sea el bean activo.
3. Corran `./mvnw test`. **Ni `application/` ni `domain/` deberían haber cambiado una línea**, y `HexagonalArchitectureTest` debe seguir en verde.

Entreguen un `git diff --stat` (o lista de archivos tocados) como evidencia.

### Paso 10 (bonus) — Mitigar la consistencia eventual

Elijan **una** estrategia e impleméntenla en el **adapter REST** (no en el dominio): por ejemplo, que `GET /orders/{id}/summary` responda `202 Accepted` (en lugar de `404`) cuando la orden existe en el Write Model pero todavía no en el Read Model, y actualicen `openapi.yaml`. Expliquen por qué esta decisión vive en el adapter y no en `application/`.

---

## Parte 3 — Entregables del equipo

1. **Arquitectura inicial** — diagrama simple del CRUD tradicional (un modelo, un servicio) antes de empezar.
2. **Arquitectura construida** — diagrama de Command → Outbox → Projector → Read Model → Query, marcando **qué clases son dominio, puertos, servicios y adapters**.
3. **Código** — su copia del proyecto con `./mvnw test` en verde (evidencia: captura del resultado).
4. **Read Models** — estructura final de `OrderSummary` y `CustomerStats`, y por qué son dos con comportamientos distintos.
5. **Command handlers** — código de `createOrder`, `payOrder`, `cancelOrder`.
6. **Query handlers** — código de las cuatro queries.
7. **Evidencia del Paso 6** — los `curl` mostrando `201` seguido de `404`.
8. **Consistencia** — texto corto: ¿qué estrategia usarían para el escenario del Paso 6 y por qué?
9. **Duplicados** — texto corto: ¿qué pasaba sin la idempotencia? Evidencia de `orderCount = 2` al quitarla.
10. **Hexagonal** — ¿qué regla de dependencia les protege `HexagonalArchitectureTest`? Si hicieron el Paso 9: qué archivos cambiaron y cuáles no.
11. **Conclusión** — ¿en qué Nivel de CQRS (1–5) clasificarían lo construido, y lo recomendarían para un sistema real con este perfil de carga?

---

## Parte 4 — Rúbrica (100 puntos)

| Criterio | Qué se evalúa | Puntos |
|---|---|---|
| Comprensión de CQRS | Distingue Command de Query y explica en sus palabras por qué separaron los modelos | 20 |
| Commands | Tres commands con reglas de negocio reales; tests del Paso 2 en verde | 15 |
| Queries | Cuatro queries contra el modelo correcto, sin lógica de negocio; tests del Paso 3 en verde | 10 |
| Read Model y projector | `OrderSummary` desnormalizado y sincronizado vía outbox; tests de Pasos 4 y 5 en verde | 20 |
| Consistencia eventual | Reprodujo y explicó el Paso 6, con una estrategia de mitigación razonable | 10 |
| Idempotencia y fallas | Idempotencia demostrada con y sin la guarda; DLQ y reconciliación funcionando (Pasos 7 y 8 en verde) | 15 |
| Arquitectura hexagonal | `HexagonalArchitectureTest` en verde, diagramas que distinguen capas, explicación de puertos/adapters (+ bonus Paso 9) | 10 |
| **Total** | | **100** |

**Umbrales sugeridos:** 90–100 excelente (listo para explicarle el patrón a otro equipo) · 70–89 sólido · 50–69 parcial (revisar consistencia e idempotencia antes de aplicarlo a un proyecto real) · <50 repetir con acompañamiento.

