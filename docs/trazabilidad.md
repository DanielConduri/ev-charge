# EV Charge — Trazabilidad y matriz regla × versión

**Versión:** 2.0

Este documento tiene dos partes: la **matriz esperada** (hipótesis de diseño) y la **trazabilidad** requisito → clase → prueba.

> **Importante:** la matriz de la sección 1 es la **predicción**. Al implementar, la matriz real se genera automáticamente desde la ejecución de las pruebas (RNF-06). Si difiere de la predicción, ese hallazgo es parte de las conclusiones.

Leyenda: ✅ se cumple · ❌ se incumple · ➖ no afectada

---

## 1. Matriz esperada regla × versión

| Regla / Invariante | Correcta | EXP-01 Abstracción | EXP-02 Encapsulamiento | EXP-03 Herencia | EXP-04 Polimorfismo |
|---|---|---|---|---|---|
| RN-01 Compatibilidad de conector | ✅ | ➖ | ➖ | ❌ | ➖ |
| RN-02 Un cargador, una sesión activa | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-03 Cargador operativo y libre | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-04 Capacidad > 0 | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-05 Energía entre 0 y capacidad | ✅ | ➖ | ❌ | ❌ | ➖ |
| RN-06 Potencias > 0 | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-07 Potencia efectiva = mínimo | ✅ | ❌ | ➖ | ❌ | ➖ |
| RN-08 Energía = P × t | ✅ | ➖ | ➖ | ➖ | ➖ |
| RN-09 Energía ≤ espacio libre | ✅ | ➖ | ➖ | ❌ | ➖ |
| RN-10 Energía de sesión ≥ 0 y creciente | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-11 Costo = energía × tarifa | ✅ | ➖ | ❌ | ➖ | ❌ |
| RN-12 Tarifa ≥ 0 | ✅ | ➖ | ➖ | ➖ | ❌ |
| RN-13 Energía solo en `CHARGING` | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-14 Estados terminales | ✅ | ➖ | ❌ | ➖ | ➖ |
| RN-15 Liberar cargador al cerrar | ✅ | ❌ | ➖ | ➖ | ➖ |
| RN-16 Cancelar conserva y cobra energía | ✅ | ➖ | ➖ | ➖ | ➖ |
| RN-17 IDs únicos | ✅ | ➖ | ➖ | ➖ | ➖ |
| RN-18 Tarifa congelada en sesión | ✅ | ➖ | ➖ | ➖ | ❌ |
| RN-19 Referencias existentes | ✅ | ➖ | ➖ | ➖ | ➖ |
| INV-01 Batería en `[0, cap]` | ✅ | ➖ | ❌ | ❌ | ➖ |
| INV-04 Energía de sesión ≥ 0 | ✅ | ➖ | ❌ | ➖ | ➖ |
| INV-07 Estado terminal irreversible | ✅ | ➖ | ❌ | ➖ | ➖ |
| INV-08 Terminal ⇒ cargador libre | ✅ | ❌ | ➖ | ➖ | ➖ |
| INV-09 Costo coherente | ✅ | ➖ | ❌ | ➖ | ❌ |

**Cómo leerla:** cada columna rota debe tener ❌ **concentrados en las reglas de su pilar**. Si una versión rota rompe reglas ajenas a su pilar, el defecto no está aislado (viola REST-14).

### 1.1 Resumen esperado

| Versión | Reglas/INV rotas (predicción) | Tipo dominante |
|---|---|---|
| Correcta | 0 | — |
| EXP-01 | 3 | Silencioso |
| EXP-02 | 12 | Silencioso |
| EXP-03 | 5 | Silencioso + ruidoso |
| EXP-04 | 5 | Silencioso |

*Nota:* EXP-02 rompe muchas reglas porque el encapsulamiento custodia casi todos los invariantes. Es un hallazgo valioso en sí mismo.

---

## 2. Matriz de escenarios

| Escenario | Pilar | Datos clave | Resultado esperado (correcta) | Resultado obtenido (rota) | Fallo |
|---|---|---|---|---|---|
| ESC-01 | Abstracción | `WirelessCharger` 7 kW, vehículo 7,4 kW, 30 min | 3,5 kWh; cargador libre | 3,7 kWh; cargador ocupado | Silencioso |
| ESC-02 | Encapsulamiento | Batería 60 kWh, escribir 9999 | Excepción | Aceptado | Silencioso |
| ESC-03A | Herencia (LSP) | DC 150 kW, vehículo 100 kW | 100 kW efectivos | 22 kW | Silencioso |
| ESC-03B | Herencia (copia) | Batería 59/60 kWh, carga DC | 1 kWh | > 1 kWh | Silencioso |
| ESC-04 | Polimorfismo | Tarifa `TIERED`, 3,7 kWh | 0,93 UM | 0,00 UM | Silencioso |

---

## 3. Trazabilidad requisito → clase → prueba

| Requisito | Reglas | Clase responsable (correcta) | Prueba |
|---|---|---|---|
| RF-01 Registrar vehículo | RN-04, RN-06, RN-17 | `Vehicle`, `Battery` | `RN04_shouldRejectNonPositiveCapacity` |
| RF-02 Registrar cargador | RN-06, RN-17 | `Charger` y subtipos | `RN06_shouldRejectNonPositivePower` |
| RF-03 Compatibilidad | RN-01 | `Charger.isCompatibleWith` | `RN01_shouldRejectIncompatibleConnector` |
| RF-04 Iniciar sesión | RN-02, RN-03, RN-19 | `ChargingService`, `Charger` | `RN02_shouldRejectSecondActiveSession` |
| RF-05 Potencia efectiva | RN-07 | `Charger.effectivePowerKw` | `RN07_shouldUseMinimumChargingPower` |
| RF-06 Simular energía | RN-08, RN-09, RN-10, RN-13 | `ChargingSession`, `Battery` | `RN09_shouldNotExceedFreeSpace` |
| RF-07 Finalizar | RN-15, INV-08 | `ChargingSession` | `RN15_shouldReleaseChargerOnFinish` |
| RF-08 Cancelar | RN-15, RN-16 | `ChargingSession` | `RN16_shouldKeepAndBillEnergyOnCancel` |
| RF-09 Tarifa | RN-11, RN-12, RN-18 | `TariffPolicy` y subtipos | `RN18_shouldFreezeTariffInSession` |
| RF-10 Sesión terminal | RN-14, INV-07 | `ChargingSession` | `RN14_shouldNotRestartTerminalSession` |
| RF-11 Errores sin corrupción | INV-01…INV-10 | Todas | `INV01_shouldNeverExceedCapacity` |
| RF-X01…X05 Experimentos | todas | `broken/*` | `ESC01…ESC04` |
| RF-X06 Matriz | todas | `report/` | `MatrixGeneratorTest` |
| RF-X07 Extensión | RNF-10 | `correct`, `broken` | `ExtensionEffortTest` |

---

## 4. Regla de completitud

Cada fila de la matriz debe tener:
1. Al menos **una prueba positiva** (se cumple en la correcta).
2. Al menos **una prueba negativa** (el caso inválido es rechazado).
3. Una **celda real** (✅/❌) por versión, generada automáticamente.

Cuando la celda real difiere de la esperada, se documenta el motivo en las conclusiones del experimento.