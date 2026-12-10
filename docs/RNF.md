# notif-poc — Requisitos no funcionales, restricciones y supuestos

**Versión:** 4.0 · Java 11+ · Maven

Un requisito no funcional dice **qué tan bien** debe comportarse el sistema, no **qué hace**. Cada uno es medible.

## 1. Requisitos no funcionales

| ID | Categoría | Requisito | Cómo se mide |
|---|---|---|---|
| RNF-01 | Repetibilidad | La misma ejecución da siempre la misma salida. Sin reloj del sistema, aleatoriedad ni `Thread.sleep`. | Ejecutar `poc.Main` 3 veces da la misma salida |
| RNF-02 | Verificabilidad | Cada escenario imprime la regla que comprueba y el resultado `[OK]` o `[ROTA]`. | La salida de `Main` tiene una línea de verificación por regla |
| RNF-03 | Cobertura | Cada regla de negocio y cada violación de pilar tiene al menos una verificación en `Main`. | La trazabilidad lista el método de `Main` de cada regla y de cada violación |
| RNF-04 | Aislamiento | Cada escenario crea sus propios usuarios y notificaciones; ninguno depende del estado de otro. | Comentar un método de `Main` no cambia el resultado de los demás |
| RNF-05 | Reproducibilidad | Otra persona compila y ejecuta con un solo comando. | `mvn -q compile exec:java` termina bien con JDK 11 o superior |
| RNF-06 | Portabilidad | Funciona en Windows, Linux y macOS, con o sin Maven. | `javac -encoding UTF-8 -d out src/main/java/poc/*.java` y `java -cp out poc.Main` |
| RNF-07 | Rendimiento | La ejecución completa termina en menos de 2 segundos. | Tiempo de `java -cp out poc.Main` |
| RNF-08 | Legibilidad | Nombres de código y documentación en español, convenciones de Java. | Revisión de código |

## 2. Restricciones

| ID | Restricción |
|---|---|
| REST-01 | Java 11 o superior (`maven.compiler.release` = 11), Maven con un solo módulo |
| REST-02 | Sin dependencias externas; solo el plugin `exec-maven-plugin` para ejecutar |
| REST-03 | Sin API, pantalla web ni móvil; se ejecuta por consola |
| REST-04 | Datos solo en memoria |
| REST-05 | Sin servicios externos ni internet; los canales no envían nada real |
| REST-06 | La versión rota contiene exactamente cuatro violaciones, una por pilar, cada una marcada con un comentario `// VIOLACIÓN (pilar)`; las verificaciones de `Main` describen el comportamiento esperado, no el defectuoso |
| REST-07 | Moneda: dólares estadounidenses (USD) |

## 3. Supuestos

- Un envío exitoso entrega la notificación de inmediato (no hay confirmación asíncrona).
- La cuota cuenta envíos entregados, no intentos.
- El límite de caracteres se mide con `String.length()`.
- Los costos son fijos por canal y no dependen del largo del mensaje.
- El reinicio mensual de la cuota no se modela.

## 4. Definición de terminado

- [x] Compila y ejecuta con `javac` / `java` (comprobado con JDK 17).
- [ ] `mvn -q compile exec:java` termina bien con JDK 11 o superior (pendiente de comprobar con Maven).
- [x] Existe una versión rota con una violación por cada uno de los 4 pilares.
- [x] Por cada pilar, al menos una verificación de `Main` muestra `[ROTA]`.
- [x] ESC-01 a ESC-04 están documentados con la regla rota.
- [x] Hay al menos un fallo silencioso demostrado.
- [x] Se analizó el esfuerzo de agregar el canal WhatsApp.
- [x] Hay conclusiones por pilar.
