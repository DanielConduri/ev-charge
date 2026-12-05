# EV Charge — Experimentos de violación de pilares

**Versión:** 2.0 · Este es el **documento central** de la POC.

Cada experimento rompe **un solo pilar** de la POO, demuestra qué regla de negocio falla, y muestra la corrección.

---

## 1. Resumen

| Exp. | Pilar violado | Defecto | Reglas / invariantes rotas | Tipo de fallo |
|---|---|---|---|---|
| EXP-01 | Abstracción | El servicio conoce tipos concretos y orquesta detalles internos del cargador | RN-07, RN-15, INV-08 | **Silencioso** |
| EXP-02 | Encapsulamiento | `Battery` y `ChargingSession` con estado público y sin validación | RN-05, RN-10, INV-01, INV-04 | Silencioso |
| EXP-03 | Herencia | `DCCharger extends ACCharger` sin relación real "es-un" + variante copy-paste | RN-01, RN-07, RN-09 | Silencioso y ruidoso |
| EXP-04 | Polimorfismo | Tarifas resueltas por `if` sobre cadenas en vez de delegar | RN-11, RN-12, RN-18 | **Silencioso** |

### 1.1 Cómo se distinguen EXP-01 y EXP-04

Ambos usan condicionales, pero violan cosas distintas:

| | EXP-01 Abstracción | EXP-04 Polimorfismo |
|---|---|---|
| ¿Qué falla? | El consumidor **conoce tipos concretos y sus detalles internos** | El consumidor **pregunta una etiqueta** en vez de delegar el cálculo |
| Síntoma | `instanceof ACCharger`, llamadas a `closeRelay()` desde el servicio | `if (tariffType.equals("NIGHT"))` |
| Dependencia rota | Servicio → clases concretas | Servicio → códigos de texto |
| Ámbito | Ciclo de vida y potencia del cargador | Cálculo de costo |

---

## 2. Metodología (aplica a los 4)

1. **Una sola variación:** cada versión rota es copia de `correct` con **únicamente** el defecto de su pilar (diff mínimo).
2. **Mismo contrato:** todas implementan `StationFacade`; las pruebas de reglas se parametrizan por versión.
3. **Escenario determinista:** datos fijos, sin `Thread.sleep`, el tiempo es dato de entrada.
4. **Evidencia triple:** (a) resultado esperado vs. obtenido, (b) regla rota, (c) métrica de esfuerzo.
5. **Clasificación del fallo:** ruidoso (excepción) o silencioso (dato incorrecto sin error). El silencioso es el más peligroso en producción y el más valioso de mostrar.

**Datos base compartidos:** batería 60 kWh con 10 kWh; vehículo 7,4 kW (`TYPE2`); cargador AC 11 kW; intervalo 30 min; tarifa plana 0,25 UM/kWh → esperado: 3,7 kWh y 0,93 UM (0,925 con redondeo `HALF_UP` a 2 decimales).

---

## 3. EXP-01 — Violación de Abstracción

**Objetivo:** mostrar que cuando el consumidor depende de tipos concretos y detalles internos, agregar una variante rompe reglas sin avisar.

**Diseño defectuoso**
- No existe contrato `Charger`; hay clases `ACCharger` y `DCCharger` sin interfaz común.
- `ChargingService` usa `instanceof` y orquesta pasos internos: `ac.closeRelay()`, `dc.negotiateHandshake()`, `charger.markFree()`.
- La potencia efectiva se calcula en el servicio, con una rama por tipo concreto y un `else` por defecto.

**Escenario ESC-01**
1. Se agrega `WirelessCharger` de 7 kW (vehículo 7,4 kW).
2. Se inicia sesión, se simula 30 min y se finaliza.

| | Versión correcta | EXP-01 rota |
|---|---|---|
| Potencia efectiva | 7,0 kW (min) | 7,4 kW (cae en `else`, ignora el límite del cargador) |
| Energía | 3,5 kWh | 3,7 kWh |
| Cargador tras finalizar | Libre | **Ocupado** (el servicio no conoce la secuencia de liberación del tipo nuevo) |
| Error lanzado | — | **Ninguno** |

**Reglas rotas:** RN-07 (potencia efectiva), RN-15 y INV-08 (cargador no liberado).
**Fallo:** silencioso.
**Consecuencia:** el cliente recibe más energía de la que el cargador entrega, y el cargador queda bloqueado para siempre.

**Corrección:** interfaz `Charger` con `effectivePowerKw(vehicle)`, `occupy()`, `release()`. El servicio solo conoce el contrato.

**Métricas:** archivos modificados para agregar `WirelessCharger` — correcta: **1** (clase nueva); rota: **≥ 2** (clase nueva + `ChargingService`). Cantidad de `instanceof` en el servicio: rota **≥ 2**, correcta **0**.

**Pruebas:** `RN07_effectivePowerIsMinForEveryChargerType` y `RN15_releasesChargerForEveryChargerType`, parametrizadas por versión y tipo de cargador.

**Conclusión técnica:** la abstracción oculta las diferencias entre variantes tras un contrato; sin ella, cada variante nueva exige conocer y modificar al consumidor.

---

## 4. EXP-02 — Violación de Encapsulamiento

**Objetivo:** mostrar que, sin custodia del estado, los invariantes dependen de la disciplina de cada llamador.

**Diseño defectuoso**
- `Battery` con `public double capacityKWh, currentEnergyKWh` (o setters sin validación).
- `ChargingSession` con `public status` y `public energyDeliveredKWh`.

**Escenario ESC-02** (código externo "bien intencionado")
1. `battery.currentEnergyKWh = 9999;` en una batería de 60 kWh.
2. `battery.capacityKWh = -5;`
3. `session.status = CHARGING;` sobre una sesión `COMPLETED`.
4. `session.energyDeliveredKWh = -10;`

| Intento | Correcta | EXP-02 rota |
|---|---|---|
| Energía 9999 en 60 kWh | Excepción, estado intacto | **Aceptado** |
| Capacidad −5 | Excepción en construcción | **Aceptado** |
| Reactivar sesión terminal | No hay operación pública para ello | **Sesión resucitada, vuelve a cobrar** |
| Energía de sesión −10 | Imposible | **Costo negativo** |

**Reglas rotas:** RN-05, RN-04, RN-10, RN-14; INV-01, INV-02, INV-04, INV-07, INV-09.
**Fallo:** silencioso.
**Consecuencia:** "espacio libre" negativo, costos negativos, sesiones terminales reabiertas.

**Corrección:** campos privados, constructor que valida, `charge(energy)` que rechaza valores inválidos y limita al espacio libre; sesión con métodos de transición (`finish()`, `cancel()`).

**Métrica:** número de reglas que se pueden saltar desde fuera de la clase — rota **≥ 4**, correcta **0**. Setters públicos: rota ≥ 4, correcta 0.

**Pruebas:** `INV01_batteryNeverExceedsCapacity`, `INV04_sessionEnergyNeverNegative`, `INV07_terminalSessionCannotReactivate`.

**Conclusión técnica:** el encapsulamiento convierte las invariantes en propiedades del objeto, no en acuerdos entre programadores.

---

## 5. EXP-03 — Violación de Herencia

Dos variantes del mismo pilar: herencia **mal usada** y herencia **ausente**.

### 5.1 Variante A — Herencia incorrecta (viola LSP)

**Diseño defectuoso:** `DCCharger extends ACCharger` solo para reutilizar código. `ACCharger` fija el conector en `TYPE2` y limita la potencia a 22 kW.

**Escenario ESC-03A**
1. Cargador DC de 150 kW con conector `CCS2`; vehículo de 100 kW compatible con `CCS2`.
2. Se consulta compatibilidad con un vehículo `TYPE2` y se carga 30 min.

| | Correcta | EXP-03A rota |
|---|---|---|
| Compatibilidad DC–vehículo `TYPE2` | Rechazada | **Aceptada** (hereda la lógica de conector AC) |
| Potencia efectiva con vehículo de 100 kW | 100 kW | **22 kW** (hereda el tope de AC) |
| Operación heredada `chargeUsingAC()` | No existe en DC | Lanza `UnsupportedOperationException` |

**Reglas rotas:** RN-01 (compatibilidad), RN-07 (potencia).
**Fallo:** silencioso (compatibilidad y potencia) y ruidoso (`chargeUsingAC()`).

### 5.2 Variante B — Sin herencia, copy-paste

**Diseño defectuoso:** `DCCharger` es copia de `ACCharger`; la lógica común (`clamp` al espacio libre) está duplicada.

**Escenario ESC-03B**
1. Se corrige el bug del límite de energía (RN-09) solo en `ACCharger`.
2. Se carga una batería casi llena (59 kWh de 60) con cada tipo.

| | Correcta | EXP-03B rota |
|---|---|---|
| AC | 1 kWh (limitada) | 1 kWh |
| DC | 1 kWh (limitada) | **Supera la capacidad** (copia con el bug original) |

**Reglas rotas:** RN-09, INV-01.
**Fallo:** silencioso, **divergencia entre copias**.

**Corrección:** `Charger` abstracto con la lógica común (potencia efectiva, límite de energía) en un solo lugar; AC, DC y Wireless extienden **solo** si hay relación real de sustitución; o composición con interfaz.

**Métricas:** ubicaciones a corregir por un mismo bug — rota **3**, correcta **1**. Violaciones LSP detectadas — rota **≥ 1**, correcta **0**.

**Pruebas:** `LSP_everyChargerHonorsContract` (misma prueba sobre cada subtipo), `RN09_energyNeverExceedsFreeSpaceForEveryCharger`.

**Conclusión técnica:** la herencia sin "es-un" hereda reglas que no pertenecen; la ausencia de herencia duplica reglas que divergen.

---

## 6. EXP-04 — Violación de Polimorfismo

**Objetivo:** mostrar que decidir por etiqueta en lugar de delegar produce errores silenciosos al agregar variantes.

**Diseño defectuoso**
```java
double cost;
if (tariffType.equals("FLAT"))       cost = energy * 0.25;
else if (tariffType.equals("NIGHT")) cost = energy * 0.15;
else                                 cost = 0; // rama por defecto
```

**Escenario ESC-04**
1. Se agrega la tarifa `"TIERED"` (0,25 hasta 5 kWh, 0,35 después) pero nadie actualiza el `if`.
2. Se cargan 3,7 kWh con `"TIERED"`. Luego se escribe `"night"` en minúsculas.

| | Correcta | EXP-04 rota |
|---|---|---|
| Costo `TIERED` 3,7 kWh | 0,93 UM | **0,00 UM** (cae en `else`) |
| Costo `"night"` (minúscula) | Imposible, el tipo es un objeto | **0,00 UM** |
| Cambio de precio posterior | El histórico no cambia (RN-18) | El histórico **cambia**, porque el precio se lee de una constante global |
| Error lanzado | — | **Ninguno** |

**Reglas rotas:** RN-11 (costo), RN-12 (tarifa válida), RN-18 (tarifa congelada).
**Fallo:** silencioso. **Es el más grave: cobra cero sin avisar.**

**Corrección:** `TariffPolicy.calculateCost(energy, context)`; la sesión guarda **la instancia** de política al iniciar; el servicio delega.

**Métricas:** archivos tocados para agregar una tarifa — correcta **1**, rota **≥ 2**. Ramas `if/else` por tipo en el servicio — rota **≥ 3**, correcta **0**.

**Pruebas:** `RN11_costMatchesEnergyTimesPolicyForEveryTariff`, `RN18_historicalCostUnaffectedByTariffChange`.

**Conclusión técnica:** el polimorfismo traslada la decisión al objeto que sabe cómo calcular; con etiquetas, el compilador no avisa cuando falta un caso.

---

## 7. Plantilla de documentación por experimento

Cada experimento conserva, en este orden:

1. Objetivo y pilar afectado.
2. Código defectuoso (aislado en `broken/expN_*`).
3. Escenario determinista (ESC-0X).
4. Resultado esperado vs. obtenido.
5. Regla(s) / invariante(s) rotas y tipo de fallo (ruidoso / silencioso).
6. Código corregido.
7. Prueba que **falla en la rota y pasa en la correcta**.
8. Métrica de esfuerzo.
9. Conclusión técnica.

---

## 8. Experimento transversal: esfuerzo de extensión

Se agregan **`WirelessCharger`** y **`NightTariff`** en cada versión y se registra:

| Versión | Archivos modificados | Líneas cambiadas | Condicionales tocados | Bugs introducidos |
|---|---|---|---|---|
| Correcta | | | | |
| EXP-01 | | | | |
| EXP-04 | | | | |

La tabla se completa durante la implementación, a partir del `git diff`.

---

## 9. Entregable final de experimentos

- Una **matriz regla × versión** (ver `TRAZABILIDAD.md`) generada por la ejecución de las pruebas.
- Un `Demo` que corre ESC-01…ESC-04 imprimiendo, por cada uno: resultado esperado, resultado obtenido, regla rota.
- Una página de **conclusiones por pilar**: qué se rompió, por qué, y cómo lo previene el diseño correcto.