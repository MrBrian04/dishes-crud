# dishes-crud

Proyecto Spring Boot con CRUD **solo de platos** usando Spring Web, Spring Data JPA, MySQL y Resiliencia4j.

## Arquitectura hexagonal (ports & adapters)

1. Dominio: modelo `Dish`, validaciones y puertos (in/out).
2. Aplicacion: `DishService` implementa `DishUseCase` y orquesta transacciones.
3. Infraestructura: adaptadores web y persistencia, mappers, configuraciones y cliente externo.
4. Manejo de excepciones: handlers HTTP con `@ControllerAdvice`.

Validaciones: se realizan en el **dominio** (constructor y `updateWith`). No se usa Bean Validation. La integridad referencial contra usuarios se valida consultando el servicio externo `users-crud`.

## Estructura del proyecto

- `src/main/java/com/crud/dishes_crud/DishesCrudApplication.java`: punto de entrada.
- `src/main/java/com/crud/dishes_crud/application`: casos de uso (service).
- `src/main/java/com/crud/dishes_crud/domain`: modelo, excepciones y puertos.
- `src/main/java/com/crud/dishes_crud/infrastructure/adapter/in/web`: controller, DTOs y mapper web.
- `src/main/java/com/crud/dishes_crud/infrastructure/adapter/out/persistence`: adapter, entity, mapper y repo JPA.
- `src/main/java/com/crud/dishes_crud/infrastructure/adapter/out/external`: adapter hacia `users-crud` (RestClient + Resilience4j).
- `src/main/java/com/crud/dishes_crud/infrastructure/config`: configuraciones (CORS, RestClient).
- `src/main/java/com/crud/dishes_crud/infrastructure/exception`: excepciones HTTP.

## Endpoints disponibles

Platos
- POST /api/dishes
- GET /api/dishes
- GET /api/dishes/{id}
- PUT /api/dishes/{id}
- DELETE /api/dishes/{id}

## Integracion con users-crud

`POST` y `PUT` validan que el `userId` exista consultando `GET /api/users/{id}/exists` del servicio `users-crud`. La comunicacion usa `RestClient` con `Resilience4j` (reintentos y timeout).

## Manejo de errores

- `DomainException`: errores de validacion de datos o reglas de negocio.
- `DishNotFoundException`: plato no encontrado.
- `UserNotFoundInExternalServiceException`: usuario inexistente en el servicio externo.
- `ExternalServiceUnavailableException`: servicio de usuarios no disponible.
- `Exception`: errores no controlados.

El `GlobalExceptionHandler` traduce estas excepciones a respuestas HTTP con el status adecuado cuando esta registrado como `@ControllerAdvice`.

## Configuracion

Los perfiles activos se definen en `application.yaml`. Requiere una base de datos MySQL `dishes_db` y el servicio `users-crud` corriendo en `localhost:8080`.

## Dependencias principales

Spring Boot Web MVC, Spring Data JPA, MySQL Connector, MapStruct, Lombok y Resilience4j.
