# 🍽️ dishes-crud — Explicación completa

## 📐 Arquitectura general

```
[Navegador / Postman]
        │
        ▼
┌─────────────────────────────────────┐       ┌──────────────────────────────┐
│  MS Platos (dishes-crud)            │ HTTP  │  MS Usuarios (users-crud)   │
│  Puerto: 8081                       │──────▶│  Puerto: 8080               │
│                                     │RETRY  │                              │
│  Base de datos: dishes_db (MySQL)   │ 3x    │  Base de datos: users_db     │
│                                     │ 3s    │                              │
│  Endpoints:                         │◀──────│  Endpoints:                  │
│   GET    /api/dishes                │       │   POST   /api/users          │
│   GET    /api/dishes/{id}           │       │   GET    /api/users          │
│   POST   /api/dishes                │       │   GET    /api/users/{id}     │
│   PUT    /api/dishes/{id}           │       │   GET    /api/users/{id}/exists  ← NUEVO
│   DELETE /api/dishes/{id}           │       │   PUT    /api/users/{id}     │
│                                     │       │   DELETE /api/users/{id}     │
└─────────────────────────────────────┘       └──────────────────────────────┘
```

Son **dos microservicios independientes**, cada uno con su propia base de datos MySQL. Se comunican por HTTP. `dishes-crud` **consume** a `users-crud` para verificar que un usuario existe antes de crear un plato.

---

## 🧱 Estructura del proyecto (Clean Architecture)

```
src/main/java/com/crud/dishes_crud/
│
├── DishesCrudApplication.java        ← Entry point de Spring Boot
│
├── domain/                            ← ⚠️ NÚCLEO PURO (sin dependencias externas)
│   ├── model/
│   │   └── Dish.java                  ← Modelo de negocio con validaciones
│   ├── exception/
│   │   ├── DomainException.java       ← Base de todas las excepciones
│   │   ├── DishNotFoundException.java ← Plato no encontrado → 404
│   │   ├── UserNotFoundInExternalServiceException.java  ← Usuario no existe → 404
│   │   └── ExternalServiceUnavailableException.java     ← MS caído → 503
│   └── port/
│       ├── in/
│       │   └── DishUseCase.java       ← Puerto de entrada (interfaz del servicio)
│       └── out/
│           ├── DishRepository.java    ← Puerto de salida (persistencia)
│           └── UserExternalPort.java  ← Puerto de salida (llamada externa)
│
├── application/
│   └── DishService.java              ← Implementación del caso de uso
│
└── infrastructure/                    ← 🔌 ADAPTADORES (implementaciones concretas)
    ├── config/
    │   ├── RestClientConfig.java     ← Bean HTTP client para llamar a users-crud
    │   └── CorsConfig.java           ← CORS para frontend localhost:3000
    ├── exception/
    │   └── GlobalExceptionHandler.java ← Mapea excepciones a respuestas HTTP
    └── adapter/
        ├── in/web/                    ← 🎮 CAPA WEB (controlador REST)
        │   ├── DishController.java
        │   ├── dto/DishRequest.java   ← DTO de entrada con validaciones
        │   ├── dto/DishResponse.java  ← DTO de salida
        │   └── mapper/DishWebMapper.java ← MapStruct: DTO ↔ Domain
        └── out/
            ├── persistence/           ← 💾 CAPA DE PERSISTENCIA
            │   ├── DishPersistenceAdapter.java  ← Implementa DishRepository
            │   ├── DishJpaRepository.java       ← Spring Data JPA
            │   ├── entity/DishEntity.java       ← Entidad JPA (tabla "platos")
            │   └── mapper/DishPersistenceMapper.java  ← MapStruct: Entity ↔ Domain
            └── external/              ← 🌐 CAPA DE COMUNICACIÓN EXTERNA
                └── UserExternalAdapter.java  ← Implementa UserExternalPort con @Retry
```

### Regla clave de Clean Architecture
- **`domain/`** no sabe nada de Spring, JPA, HTTP, bases de datos. Es Java puro.
- **`infrastructure/`** contiene TODAS las implementaciones concretas.
- Las flechas de dependencia van **hacia adentro** (hacia `domain/`).

---

## 🔄 Flujo de una petición (ej: Crear plato)

```
POST /api/dishes  {"name":"Pizza","userId":1}
        │
        ▼
┌─────────────────────────────────────────────────┐
│ 1. DishController.create()                      │
│    Recibe JSON → DishRequest (valida @NotBlank) │
│    Mapea a Dish via DishWebMapper.toDomain()    │
└──────────────────────┬──────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────┐
│ 2. DishService.register(dish)                   │
│                                                  │
│    ┌──────────────────────────────────────┐     │
│    │ 3. ¿Existe el usuario?               │     │
│    │    userExternalPort.existsById(1)    │     │
│    │         │                            │     │
│    │         ▼                            │     │
│    │    UserExternalAdapter               │     │
│    │    Llamada HTTP con @Retry:          │     │
│    │    GET http://localhost:8080/api/    │     │
│    │        users/1/exists                │     │
│    │         │                            │     │
│    │    ┌───┴───┐                        │     │
│    │    │ 200 ✅ │  ← usuario existe      │     │
│    │    │ 404 ❌ │  ← UserNotFoundIn...   │     │
│    │    │ 503 ❌ │  ← ExternalService...   │     │
│    │    │ Timeout│  ← retry 3 veces       │     │
│    │    └───────┘                         │     │
│    └──────────────────────────────────────┘     │
│                                                  │
│    Si usuario NO existe → 404 "Usuario no existe"│
│    Si MS caído → 503 (después de 3 retries)      │
│                                                  │
│    Si OK → dishRepository.save(dish)            │
└──────────────────────┬──────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────┐
│ 4. DishPersistenceAdapter.save(dish)             │
│    Mapea Dish → DishEntity vía MapStruct        │
│    JpaRepository guarda en MySQL tabla "platos"  │
│    Mapea DishEntity → Dish y lo devuelve        │
└──────────────────────┬──────────────────────────┘
                       ▼
┌─────────────────────────────────────────────────┐
│ 5. DishController devuelve 201 Created          │
│    Dish → DishResponse via DishWebMapper       │
│    JSON al cliente                              │
└─────────────────────────────────────────────────┘
```

---

## ⚡ Resiliencia: ¿cómo funciona?

### ¿Qué es Resilience4j?
Es una librería que agrega tolerancia a fallos en llamadas entre servicios. En este proyecto se usa para manejar **caídas del MS Usuarios**.

### Configuración (application.yaml)

```yaml
resilience4j:
  retry:
    instances:
      userService:                          ← nombre del bean @Retry
        max-attempts: 3                     ← reintenta 3 veces
        wait-duration: 500ms                ← espera 500ms entre intentos
        retry-exceptions:                   ← solo reintenta estas excepciones
          - ExternalServiceUnavailableException
          - java.io.IOException
  timelimiter:
    instances:
      userService:
        timeout-duration: 3s                ← cada intento máximo 3 segundos
        cancel-running-future: true
```

### ¿Qué hace el TimeLimiter?
Cada llamada HTTP a `users-crud` tiene un **límite de 3 segundos**. Si el MS no responde en ese tiempo, se cancela y se lanza una excepción.

### ¿Qué hace el Retry?
Cuando la llamada falla (timeout o error de red), **reintenta hasta 3 veces** con 500ms de pausa entre cada una. Si todos los intentos fallan, la excepción se propaga al controller.

### ¿Qué pasa cuando users-crud está caído?

```
TimeLine:
0s     → Intento 1: GET /api/users/1/exists  → timeout a los 3s
3.5s   → Intento 2: GET /api/users/1/exists  → timeout a los 3s
7s     → Intento 3: GET /api/users/1/exists  → timeout a los 3s
10.5s  → Se agotaron los reintentos
       → Se lanza ExternalServiceUnavailableException
       → GlobalExceptionHandler devuelve 503 "Servicio indisponible"
```

El cliente recibe la respuesta después de ~10.5 segundos en total (3 intentos × 3s + pausas).

---

## 🎯 Jerarquía de excepciones

```
RuntimeException
 └── DomainException (clase base)
      ├── DishNotFoundException                    → 404 NOT_FOUND
      ├── UserNotFoundInExternalServiceException   → 404 NOT_FOUND
      └── ExternalServiceUnavailableException       → 503 SERVICE_UNAVAILABLE
```

Además se manejan:
- `MethodArgumentNotValidException` → 400 BAD_REQUEST (validaciones fallidas)
- `Exception` (genérico) → 500 INTERNAL_SERVER_ERROR (error inesperado)

**Principio:** nunca se usan strings para distinguir errores. Cada error tiene su propia clase. El `GlobalExceptionHandler` mapea por **tipo de excepción**.

---

## 📦 Dependencias en build.gradle

### Agregadas durante la implementación

| Dependencia | ¿Para qué? |
|-------------|-----------|
| `spring-boot-starter-validation` | Validaciones `@NotBlank`, `@NotNull`, `@Valid` en DTOs |
| `resilience4j-spring-boot4:2.4.0` | Retry + TimeLimiter para llamadas HTTP |

### Ya existían

| Dependencia | ¿Para qué? |
|-------------|-----------|
| `spring-boot-starter-data-jpa` | JPA + Hibernate |
| `spring-boot-starter-webmvc` | REST controllers |
| `lombok` | `@RequiredArgsConstructor`, `@Data`, etc. |
| `mapstruct:1.6.3` | Mapeo automático DTO ↔ Domain ↔ Entity |
| `mysql-connector-j` | Conexión a MySQL |

---

## 🔌 Conexión entre microservicios (paso a paso)

### 1. `RestClientConfig` crea un cliente HTTP

```java
@Bean
public RestClient restClient() {
    return RestClient.builder()
            .baseUrl("http://localhost:8080")   // ← apunta a users-crud
            .build();
}
```

### 2. `UserExternalAdapter` lo usa para llamar a users-crud

```java
@Override
@Retry(name = "userService")
public boolean existsById(Long userId) {
    Map<String, Boolean> response = restClient.get()
            .uri("/api/users/{id}/exists", userId)  // llama al otro MS
            .retrieve()
            .body(...);
    return response.get("exists");
}
```

### 3. `DishService` usa `UserExternalPort` (no sabe que es HTTP)

```java
if (!userExternalPort.existsById(dish.getUserId())) {
    throw new UserNotFoundInExternalServiceException(dish.getUserId());
}
```

El servicio **no sabe** que la verificación va por HTTP. Solo conoce la interfaz `UserExternalPort`. El adapter concreto (`UserExternalAdapter`) es inyectado por Spring.

---

## 🧪 Cómo probar manualmente

### 1. Crear un usuario
```
POST http://localhost:8080/api/users
Content-Type: application/json

{"name":"Juan","email":"juan@test.com","age":30}
```
→ `201 Created` → guardar el `id` que devuelve

### 2. Crear un plato con ese userId
```
POST http://localhost:8081/api/dishes
Content-Type: application/json

{"name":"Pizza","description":"Margarita","price":12.99,"userId":1}
```
→ `201 Created`

### 3. Listar platos
```
GET http://localhost:8081/api/dishes
```
→ `200 OK` + array de platos

### 4. Probar usuario inexistente
```
POST http://localhost:8081/api/dishes
Content-Type: application/json

{"name":"Test","price":10,"userId":999}
```
→ `404 {"error":"Usuario no existe"}`

### 5. Probar resiliencia (MS caído)
Apagar `users-crud` y ejecutar:
```
POST http://localhost:8081/api/dishes
Content-Type: application/json

{"name":"Test","price":10,"userId":1}
```
→ `503 {"error":"Servicio indisponible"}` (tarda ~10s por los 3 retries)

---

## 📝 Novedades respecto a la guía original

1. **Resilience4j artifact**: la guía usaba `resilience4j-spring-boot3`, pero Spring Boot 4.0.6 requiere `resilience4j-spring-boot4`.
2. **GET endpoints**: la guía solo tenía POST/PUT/DELETE. Se agregaron `GET /api/dishes` y `GET /api/dishes/{id}` para poder probar desde el navegador.
3. **Endpoint `/api/users/{id}/exists`**: hubo que agregarlo a `users-crud` porque no existía pero `dishes-crud` lo necesita.
