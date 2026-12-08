# EV Charge — Requisitos no funcionales, restricciones y supuestos

**Versión:** 3.0 · Java 21 · Maven · Postman

Un requisito no funcional dice **qué tan bien** debe comportarse el sistema, no **qué hace**. Cada uno es medible.

## 1. Requisitos no funcionales

| ID | Categoría | Requisito | Cómo se mide |
|---|---|---|---|
| RNF-01 | Precisión | Energía y costo usan `BigDecimal`: energía con 3 decimales, costo con 2, redondeo `HALF_UP`. | 3,7 kWh a 0,25 USD/kWh da 0,93 USD |
| RNF-02 | Repetibilidad | La misma entrada da siempre el mismo resultado. El tiempo llega como dato (minutos); sin `Thread.sleep`, reloj del sistema ni aleatoriedad. | Ejecutar las pruebas 3 veces da lo mismo |
| RNF-03 | Testabilidad | Los escenarios se prueban desde Postman con datos fijos y se pueden repetir. | `POST /reset` y la colección corre completa varias veces con el mismo resultado |
| RNF-04 | Cobertura | Cada requisito funcional y cada violación de pilar tiene al menos una request de Postman que lo verifica. | La trazabilidad lista la request de cada requisito y de cada violación |
| RNF-05 | Fiabilidad | Si una operación falla, el sistema queda como estaba antes. | Tras un error, batería, sesión y cargador no cambian |
| RNF-06 | Reproducibilidad | Otra persona compila, prueba y ejecuta con pocos comandos. | `mvn clean package` termina bien con JDK 21 y la API arranca con `java -jar` |
| RNF-07 | Portabilidad | Funciona en Windows, Linux y macOS con JDK 21 y Maven. | Sin rutas ni comandos de un sistema operativo |
| RNF-08 | Rendimiento | La colección de Postman completa termina en menos de 10 segundos. | Tiempo que reporta el Collection Runner |
| RNF-09 | Legibilidad | Nombres de código en inglés, documentación en español, convenciones de Java. | Revisión de código |

## 2. Restricciones

| ID | Restricción |
|---|---|
| REST-01 | Java 21, Maven con un solo módulo |
| REST-02 | Sin frameworks externos; la API usa el servidor HTTP del propio JDK |
| REST-03 | Sin pantalla web ni móvil; la API se prueba con Postman |
| REST-04 | Datos solo en memoria |
| REST-05 | Sin servicios externos ni internet |
| REST-06 | La versión rota viola los cuatro pilares con cinco violaciones marcadas con `// VIOLACIÓN EXP-0X` (herencia se muestra en dos variantes: EXP-03A y EXP-03B). Cada escenario usa datos propios para observar un pilar a la vez, y los cruces entre pilares se documentan en `experimentos.md` (sección 2.1). Los tests DAÑO de Postman confirman el defecto y nombran en su título el valor esperado del diseño correcto |
| REST-07 | Moneda: dólares estadounidenses (USD) |

## 3. Supuestos

- La carga se simula con minutos ingresados como dato.
- La potencia efectiva es constante dentro del intervalo.
- Energía en kWh, potencia en kW, tarifa en USD por kWh.
- La compatibilidad se decide solo por tipo de conector.
- "Disponible" significa sin sesión activa.

## 4. Definición de terminado

Verificado el 8 de diciembre de 2026 (ver `trazabilidad.md`, sección 0).

- [x] `mvn clean package` termina bien con JDK 21.
- [x] Existe una versión rota que viola cada uno de los 4 pilares (EXP-01, EXP-02, EXP-03A, EXP-03B y EXP-04).
- [x] Por cada pilar, al menos un test DAÑO de Postman confirma una regla rota.
- [x] ESC-01 a ESC-04 están documentados con la regla rota.
- [x] Hay al menos un fallo silencioso demostrado (todos lo son, salvo `charge-using-ac`).
- [x] Se midió el esfuerzo de agregar `WirelessCharger` y `NightTariff` (`experimentos.md`, sección 8).
- [x] Hay conclusiones por pilar (`experimentos.md`, sección 10).
- [x] Hay un diagrama de clases de la versión rota y del diseño esperado (`diagrama-clases.md`).
