# 🧠 Prompt para pedirle a una IA que explique este proyecto

Copia y pega esto en ChatGPT, Claude, o cualquier IA:

---

```
Actuá como un arquitecto de software senior. Te voy a pasar la documentación completa de un microservicio 
Spring Boot llamado dishes-crud que implementa Clean Architecture + Resilience4j.

Tu tarea es EXPLICARME este proyecto como si fuera un desarrollador junior que necesita entender 
cómo funciona todo. No te limites a repetir la documentación: profundizá, 
dame ejemplos concretos, analogías, y responded cualquier duda que pueda surgir.

Puntos que tenés que cubrir SÍ o SÍ:

1. ¿Qué es Clean Architecture y por qué el proyecto está dividido en domain / application / infrastructure?
   - Explicá por qué domain/ no tiene dependencias de Spring ni JPA
   - Explicá qué son los "puertos" (ports) y los "adaptadores"
   - Diferencia entre puerto de entrada (in) y puerto de salida (out)

2. Flujo COMPLETO desde que llega un POST /api/dishes hasta que se guarda en MySQL:
   - Controller → DTO → Mapper → Service → Port → Adapter → JPA
   - Explicá qué hace MapStruct y por qué es útil

3. Resiliencia con Resilience4j:
   - ¿Qué es un TimeLimiter? ¿Qué es un Retry? ¿Cómo se combinan?
   - Hacé una línea de tiempo: "segundo 1 pasa X, segundo 2 pasa Y..."
   - ¿Por qué 3 reintentos? ¿Por qué 3 segundos de timeout?
   - ¿Qué pasa si todos los reintentos fallan?

4. Comunicación entre microservicios:
   - ¿Cómo hace dishes-crud para preguntarle a users-crud si un usuario existe?
   - ¿Dónde está configurada la URL del otro servicio?
   - ¿Cómo se maneja si users-crud está caído?

5. Jerarquía de excepciones:
   - Explicá por qué cada error tiene su propia clase en vez de usar un string
   - Mostrá cómo GlobalExceptionHandler mapea cada excepción a un código HTTP

6. Validaciones:
   - ¿Dónde se validan los datos de entrada? (DTO vs Domain)
   - Diferencia entre @NotBlank en DishRequest y validateName() en Dish

7. Las 3 novedades que surgieron durante la implementación (por qué la guía original tenía errores):
   - resilience4j-spring-boot3 vs spring-boot4
   - Faltaban los GET endpoints en el controller
   - Hubo que agregar /api/users/{id}/exists a users-crud

8. Dame un diagrama en ASCII bien detallado del flujo completo.

9. Explicame cómo probar TODO el flujo manualmente con curl, paso a paso,
   incluyendo qué esperar en cada respuesta.

10. Respondé cualquier pregunta que te haga después de leer tu explicación.

--- DOCUMENTACIÓN DEL PROYECTO ---

[TODO: PEGAR AQUÍ EL CONTENIDO COMPLETO DE EXPLICACION.md]

--- FIN DOCUMENTACIÓN ---
```

---

## 💡 Cómo usarlo

1. Copiá todo el bloque de arriba
2. Reemplazá `[TODO: PEGAR AQUÍ EL CONTENIDO COMPLETO DE EXPLICACION.md]` con el contenido real del archivo `EXPLICACION.md`
3. Pegalo en ChatGPT, Claude, Gemini, etc.
