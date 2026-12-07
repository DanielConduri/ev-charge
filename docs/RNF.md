# EV Charge — Requisitos no funcionales, restricciones y supuestos

**Versión:** 3.0 · Java 21 · Maven · JUnit 5

Un requisito no funcional dice **qué tan bien** debe comportarse el sistema, no **qué hace**. Cada uno es medible.

## 1. Requisitos no funcionales

| ID | Categoría | Requisito | Cómo se mide |
|---|---|---|---|
| RNF-01 | Precisión | Energía y costo usan `BigDecimal`: energía con 3 decimales, costo con 2, redondeo `HALF_UP`. | 3,7 kWh a 0,25 USD/kWh da 0,93 USD |
| RNF-02 | Repetibilidad | La misma entrada da siempre el mismo resultado. El tiempo llega como dato (minutos); sin `Thread.sleep`, reloj del sistema ni aleatoriedad. | Ejecutar las pruebas 3 veces da lo mismo |
| RNF-03 | Testabilidad | La lógica del dominio se prueba sin la consola. | `mvn test` pasa sin ejecutar `Demo` |
| RNF-04 | Cobertura | Cada regla e invariante tiene una prueba que pasa y otra que verifica el rechazo. | Tabla de trazabilidad sin filas vacías |
| RNF-05 | Fiabilidad | Si una operación falla, el sistema queda como estaba antes. | Tras un error, batería, sesión y cargador no cambian |
| RNF-06 | Reproducibilidad | Otra persona compila, prueba y ejecuta con pocos comandos. | `mvn clean verify` termina bien con JDK 21 y `Demo` se ejecuta con un comando |
| RNF-07 | Portabilidad | Funciona en Windows, Linux y macOS con JDK 21 y Maven. | Sin rutas ni comandos de un sistema operativo |
| RNF-08 | Rendimiento | Las pruebas terminan en menos de 10 segundos. | Tiempo que reporta Maven |
| RNF-09 | Legibilidad | Nombres de código en inglés, documentación en español, convenciones de Java. | Revisión de código |

## 2. Restricciones

| ID | Restricción |
|---|---|
| REST-01 | Java 21, Maven con un solo módulo, JUnit 5 |
| REST-02 | Sin frameworks externos; solo JUnit |
| REST-03 | Sin pantalla web, móvil ni API HTTP: consola mínima o `Demo` |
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

- [ ] `mvn clean verify` termina bien con JDK 21.
- [ ] Existe una versión rota con una violación por cada uno de los 4 pilares.
- [ ] Por cada pilar, al menos una prueba de comportamiento esperado falla en la versión rota.
- [ ] ESC-01 a ESC-04 están documentados con la regla rota.
- [ ] Hay al menos un fallo silencioso demostrado.
- [ ] Se midió el esfuerzo de agregar `WirelessCharger` y `NightTariff`.
- [ ] Hay conclusiones por pilar.
