# EV Charge — Requisitos funcionales, reglas del dominio e invariantes

**Proyecto:** EV Charge — POC "Romper los pilares a propósito" (POO)
**Versión:** 2.0
**Plataforma:** Java 21 · Maven · JUnit 5 · CLI mínima

---

## 1. Propósito y tesis de la POC

El objetivo **no** es construir una estación de carga completa. El objetivo es **violar intencionalmente los 4 pilares de la POO** (abstracción, encapsulamiento, herencia, polimorfismo) y **demostrar con evidencia** qué falla, cuándo falla y por qué, en las reglas de negocio de este dominio.

> **Tesis:** cada violación de un pilar debe provocar el incumplimiento observable de al menos una regla de negocio (RN) o invariante (INV), y ese incumplimiento debe poder reproducirse con una prueba automatizada.

El dominio es el medio; los experimentos son el resultado. Todo requisito de este documento existe para (a) darle al dominio reglas suficientes que proteger, o (b) permitir ejecutar y medir los experimentos.

### 1.1 Cumplimiento del enunciado

| Exigencia del enunciado | Cómo se cumple |
|---|---|
| Entidades con variantes o tipos | Cargadores `AC`, `DC`, `Wireless`; tarifas `Flat`, `Night`, `Tiered` |
| Estado que cambia con el tiempo | Energía de la batería, estado de la sesión, ocupación del cargador |
| Cálculos de datos | Potencia efectiva, energía suministrada, costo |
| Al menos 3 reglas de negocio | 19 reglas (sección 6) |
| Violar los 4 pilares | EXP-01 a EXP-04 (ver `EXPERIMENTOS.md`) |
| Mostrar el fallo de cada violación | Escenarios ESC-01 a ESC-04 con regla rota y evidencia |

---

## 2. Alcance

### 2.1 Incluido
- Dominio en memoria: vehículos, baterías, cargadores, sesiones, tarifas.
- Versión **correcta** (línea base) y **cuatro versiones rotas**, una por pilar.
- Escenarios de fallo reproducibles y pruebas que corren contra todas las versiones.
- Métricas comparativas (reglas rotas, esfuerzo de extensión).
- CLI mínima o `Demo` que ejecuta los escenarios.

### 2.2 Excluido
Frontend web o móvil, persistencia, hardware, OCPP, pagos, facturación, geolocalización, usuarios/autenticación, concurrencia, reservas por fecha y hora, menús interactivos extensos, edición de entidades registradas.

> **Aclaración sobre "disponibilidad":** significa que el cargador no tiene una sesión activa. No es una *reserva futura*, que está excluida.

---

## 3. Actores

| Actor | Responsabilidad |
|---|---|
| Operador / Evaluador | Ejecuta escenarios y revisa resultados desde la CLI o los tests |
| Sistema EV Charge | Valida operaciones, administra sesiones y calcula resultados |

---

## 4. Modelo conceptual (versión correcta)

| Concepto | Tipo | Responsabilidad | Pilar que lo pone a prueba |
|---|---|---|---|
| `Battery` | Objeto de valor / entidad interna | Capacidad y energía; protege sus límites | Encapsulamiento |
| `Vehicle` | Entidad | Identidad, batería, conectores y potencia máxima | — |
| `Charger` | Abstracción (interfaz o clase abstracta) | Contrato: conector, potencia máxima, disponibilidad, potencia efectiva | Abstracción |
| `ACCharger`, `DCCharger`, `WirelessCharger` | Implementaciones independientes | Variantes concretas del cargador | Herencia |
| `TariffPolicy` | Interfaz / estrategia | Calcula costo de una energía | Polimorfismo |
| `FlatTariff`, `NightTariff`, `TieredTariff` | Implementaciones | Variantes de tarifa | Polimorfismo |
| `ChargingSession` | Entidad | Ciclo de vida, energía acumulada, tarifa congelada, costo | Encapsulamiento / estados |
| `ChargingService` | Servicio de aplicación | Coordina inicio, simulación, cierre | Abstracción |
| `StationFacade` | Interfaz de pruebas | Contrato común que implementa **cada versión** para correr las mismas pruebas | — |

**Decisiones de simplificación** (sobre-ingeniería eliminada):
- Sin interfaces `*Repository`: un `Map` interno basta (cada una tendría una sola implementación).
- Sin `CompatibilityPolicy` separada: la compatibilidad es un método de `Charger`/`Vehicle`.
- Sin estado `CREATED`: crear una sesión **reserva el cargador e inicia la carga**.
- Dos capas suficientes: `domain` y `app` (CLI/Demo).

### 4.1 Atributos mínimos
- **Battery:** `capacityKWh`, `currentEnergyKWh`
- **Vehicle:** `id`, `brand`, `model`, `battery`, `connectorTypes`, `maxChargingPowerKw`
- **Charger:** `id`, `connectorType`, `maxPowerKw`, `operationalStatus`, `occupied`
- **ChargingSession:** `id`, `vehicleId`, `chargerId`, `status`, `startedAt`, `endedAt`, `energyDeliveredKWh`, `appliedTariff` (congelada), `totalCost`
- **TariffPolicy:** `calculateCost(energyKWh, context)`, `describe()`

Conectores y estados se modelan con `enum`, nunca con cadenas sueltas. **Excepción deliberada:** la versión rota de EXP-04 usa cadenas para demostrar el defecto.

---

## 5. Requisitos funcionales

### 5.1 Núcleo del dominio (necesarios para tener reglas que violar)

| ID | Requisito | Prioridad |
|---|---|---|
| RF-01 | Registrar un vehículo con id, marca, modelo, batería, conectores y potencia máxima | Alta |
| RF-02 | Registrar un cargador (AC, DC o Wireless) con id, conector, potencia máxima y estado operativo | Alta |
| RF-03 | Determinar compatibilidad vehículo–cargador por tipo de conector | Alta |
| RF-04 | Iniciar una sesión asociando vehículo y cargador; rechazar si el cargador está ocupado o fuera de servicio, si hay incompatibilidad o si la batería está completa | Alta |
| RF-05 | Calcular la potencia efectiva: `min(P vehículo, P cargador)` | Alta |
| RF-06 | Simular suministro de energía en un intervalo, limitado al espacio libre de la batería | Alta |
| RF-07 | Finalizar una sesión: calcular costo, cerrar y liberar el cargador | Alta |
| RF-08 | Cancelar una sesión activa: conservar energía entregada, cobrarla y liberar el cargador | Alta |
| RF-09 | Aplicar una política de tarifa intercambiable y congelarla en la sesión al iniciarla | Alta |
| RF-10 | Impedir que una sesión terminal (completada/cancelada) vuelva a recibir energía | Alta |
| RF-11 | Informar errores de negocio con excepciones identificables sin dejar el dominio en estado inválido | Alta |
| RF-12 | Consultar historial y detalle de sesión por id | Media |

### 5.2 Requisitos de experimentación (corazón de la POC)

| ID | Requisito | Prioridad |
|---|---|---|
| RF-X01 | Existir una versión **correcta** y **cuatro versiones rotas** (una por pilar), cada una con **un único defecto** respecto de la correcta | Alta |
| RF-X02 | Todas las versiones implementan el mismo contrato `StationFacade` para que las **mismas pruebas** corran contra todas | Alta |
| RF-X03 | Cada experimento debe tener un escenario reproducible (ESC-01 a ESC-04) que dispare el fallo | Alta |
| RF-X04 | Cada escenario debe identificar la(s) RN/INV incumplida(s) y clasificar el fallo como **ruidoso** (lanza error) o **silencioso** (datos incorrectos sin error) | Alta |
| RF-X05 | Existir al menos un fallo **silencioso** demostrado | Alta |
| RF-X06 | Generar una **matriz regla × versión** (✅/❌) a partir de la ejecución real de las pruebas | Alta |
| RF-X07 | Medir el **esfuerzo de extensión**: archivos y líneas a modificar para agregar `WirelessCharger` y `NightTariff` en la versión correcta y en la rota correspondiente | Alta |
| RF-X08 | Ejecutar todos los escenarios con un comando (`Demo` o CLI) mostrando antes/después | Media |

### 5.3 Requisitos de soporte (mínimos)

| ID | Requisito | Prioridad |
|---|---|---|
| RF-S01 | CLI mínima: ejecutar demo, listar escenarios, ejecutar uno | Baja |

Se eliminan como requisitos independientes los CRUD de consulta, el menú completo y los casos de uso de consulta extensos del documento v1.0: no aportan evidencia a la tesis.

---

## 6. Reglas de negocio

La columna **Pilar que la expone** indica qué violación la rompe.

| ID | Regla | Pilar que la expone |
|---|---|---|
| RN-01 | Solo se inicia una sesión si el conector del cargador es compatible con el vehículo | Herencia |
| RN-02 | Un cargador atiende como máximo una sesión activa a la vez | Encapsulamiento / Abstracción |
| RN-03 | El cargador debe estar operativo y libre para iniciar una sesión | Encapsulamiento |
| RN-04 | La capacidad de la batería es mayor que cero | Encapsulamiento |
| RN-05 | La energía almacenada está entre 0 y la capacidad total | Encapsulamiento |
| RN-06 | La potencia máxima de vehículo y cargador es mayor que cero | Encapsulamiento |
| RN-07 | Potencia efectiva = `min(P vehículo, P cargador)` | Abstracción / Herencia |
| RN-08 | Energía del intervalo = potencia efectiva (kW) × tiempo (h) | — |
| RN-09 | La energía suministrada no supera el espacio libre de la batería | Herencia (copia) |
| RN-10 | La energía acumulada de la sesión nunca es negativa y solo aumenta | Encapsulamiento |
| RN-11 | Costo = energía (kWh) × tarifa aplicable (según política) | Polimorfismo |
| RN-12 | La tarifa es cero o positiva | Polimorfismo |
| RN-13 | Una sesión solo recibe energía en estado `CHARGING` | Encapsulamiento |
| RN-14 | `COMPLETED` y `CANCELLED` son estados terminales | Encapsulamiento |
| RN-15 | Finalizar o cancelar libera el cargador | Abstracción / Encapsulamiento |
| RN-16 | Al cancelar se conserva la energía entregada y **se cobra** | — |
| RN-17 | Los identificadores son únicos por tipo de entidad | — |
| RN-18 | El costo usa la tarifa congelada al iniciar la sesión; un cambio posterior no altera el histórico | Polimorfismo |
| RN-19 | Una sesión no puede referenciar un vehículo o cargador inexistente | — |

*(La regla de precisión decimal, antes RN-20, pasa a RNF-05: es un atributo de calidad, no una regla de negocio.)*

### 6.1 Fórmulas

```
P efectiva  = min(P vehículo, P cargador)
E intervalo = P efectiva × (minutos / 60)
E real      = min(E intervalo, capacidad − energía actual)
Costo       = tarifa.calculateCost(E acumulada, contexto)
```

**Ejemplo de referencia (todos los experimentos usan estos datos):**
- Batería: 60 kWh, energía inicial 10 kWh. Vehículo: 7,4 kW. Cargador AC: 11 kW.
- Intervalo: 30 min, tarifa plana 0,25/kWh.
- Resultado: P efectiva 7,4 kW → energía 3,7 kWh → costo 0,925.

---

## 7. Invariantes

Condiciones que deben cumplirse **siempre**, no solo al validar entradas. Cada invariante tiene una **clase guardiana**: la violación de encapsulamiento consiste precisamente en quitarle esa custodia.

| ID | Invariante | Guardián | Regla asociada |
|---|---|---|---|
| INV-01 | `0 ≤ currentEnergyKWh ≤ capacityKWh` | `Battery` | RN-05 |
| INV-02 | `capacityKWh > 0` | `Battery` | RN-04 |
| INV-03 | Potencias máximas de vehículo y cargador `> 0` | `Vehicle`, `Charger` | RN-06 |
| INV-04 | `energyDeliveredKWh ≥ 0` y no decrece | `ChargingSession` | RN-10 |
| INV-05 | Un cargador no tiene más de una sesión `CHARGING` | `Charger` + `ChargingService` | RN-02 |
| INV-06 | Una sesión `CHARGING` tiene su cargador marcado como ocupado | `ChargingSession` | RN-02, RN-13 |
| INV-07 | Una sesión terminal no vuelve a estado activo | `ChargingSession` | RN-14 |
| INV-08 | Una sesión terminal tiene `endedAt` y su cargador está libre | `ChargingSession` | RN-15 |
| INV-09 | `totalCost ≥ 0` y corresponde a energía y tarifa registradas | `ChargingSession` | RN-11, RN-18 |
| INV-10 | No hay identificadores duplicados | `ChargingService` | RN-17 |

---

## 8. Estados de la sesión

Estados: `CHARGING`, `COMPLETED`, `CANCELLED`.

| Estado actual | Acción | Siguiente |
|---|---|---|
| (nueva) | Iniciar (reserva el cargador) | `CHARGING` |
| `CHARGING` | Simular carga | `CHARGING` |
| `CHARGING` | Finalizar | `COMPLETED` |
| `CHARGING` | Batería llena | `COMPLETED` |
| `CHARGING` | Cancelar | `CANCELLED` |

Desde `COMPLETED` y `CANCELLED` no hay transiciones.

```text
 (iniciar) ──> CHARGING ──finalizar / batería llena──> COMPLETED
                  │
                  └────────────cancelar────────────> CANCELLED
```

---

## 9. Criterios de aceptación

**Del dominio (versión correcta):**
- **CA-01:** Ninguna operación pública deja una batería fuera de `[0, capacidad]`.
- **CA-02:** Un cargador ocupado o incompatible rechaza el inicio de sesión.
- **CA-03:** La potencia efectiva es el menor límite entre vehículo y cargador, para **todos** los tipos de cargador.
- **CA-04:** El costo corresponde a la energía y a la tarifa congelada, para **todas** las políticas.
- **CA-05:** Una sesión terminal no vuelve a cargar; finalizar o cancelar libera el cargador.

**De la POC (lo que demuestra la tesis):**
- **CA-06:** Cada versión rota incumple al menos una RN/INV que la correcta cumple, demostrado por una prueba.
- **CA-07:** Existe al menos un fallo silencioso documentado y reproducible.
- **CA-08:** La matriz regla × versión se genera desde la ejecución real, no se redacta a mano.
- **CA-09:** Cada versión rota difiere de la correcta **solo** en el defecto del pilar correspondiente.
- **CA-10:** Se midió el esfuerzo de extensión en versión correcta y rota.

---

## 10. Decisiones cerradas (antes pendientes)

| # | Decisión | Resolución |
|---|---|---|
| 1 | Conectores admitidos | `TYPE2`, `CCS2`, `INDUCTIVE` (enum) |
| 2 | Moneda | Unidad monetaria genérica (`UM`) |
| 3 | Escala y redondeo | Energía: 3 decimales; costo: 2 decimales; `RoundingMode.HALF_UP` |
| 4 | Costo de sesión cancelada | Se cobra la energía entregada (RN-16) |
| 5 | Cuándo se reserva el cargador | Al crear la sesión (no existe `CREATED`) |
| 6 | Edición de entidades | Solo alta y consulta |
| 7 | Finalizar sin energía entregada | Permitido; energía y costo = 0 |