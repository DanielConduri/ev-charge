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
| REST-06 | La versión rota contiene exactamente cuatro violaciones, una por pilar, cada una en su propia clase o método y marcada con un comentario `// VIOLACIÓN EXP-0X`; las pruebas describen el diseño esperado, no el defectuoso |
| REST-07 | Moneda: dólares estadounidenses (USD) |

## 3. Supuestos

- La carga se simula con minutos ingresados como dato.
- La potencia efectiva es constante dentro del intervalo.
- Energía en kWh, potencia en kW, tarifa en USD por kWh.
- La compatibilidad se decide solo por tipo de conector.
- "Disponible" significa sin sesión activa.

## 4. Definición de terminado

- [ ] `mvn clean package` termina bien con JDK 21.
- [ ] Existe una versión rota con una violación por cada uno de los 4 pilares.
- [ ] Por cada pilar, al menos una prueba de comportamiento esperado falla en la versión rota.
- [ ] ESC-01 a ESC-04 están documentados con la regla rota.
- [ ] Hay al menos un fallo silencioso demostrado.
- [ ] Se midió el esfuerzo de agregar `WirelessCharger` y `NightTariff`.
- [ ] Hay conclusiones por pilar.
