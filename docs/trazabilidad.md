# EV Charge — Trazabilidad

**Versión:** 3.0

Leyenda: ✅ la regla se cumple · ❌ la regla se incumple. Es una **predicción**: al implementar se comprueba con las pruebas.

## 1. Matriz esperada de la versión rota

| Regla / Invariante | ¿Se cumple en la versión rota? | Pilar(es) que la rompen |
|---|---|---|
| RN-01 Conector compatible | ❌ | Herencia |
| RN-02 Un cargador, una sesión | ✅ | — |
| RN-03 Cargador operativo y libre | ✅ | — |
| RN-04 Capacidad no negativa | ❌ | Encapsulamiento |
| RN-05 Energía dentro de límites | ❌ | Encapsulamiento, Herencia |
| RN-06 Potencia efectiva | ❌ | Abstracción, Herencia |
| RN-07 Energía del intervalo | ✅ | — |
| RN-08 Límite por espacio libre | ❌ | Herencia |
| RN-09 Energía de sesión válida | ❌ | Encapsulamiento |
| RN-10 Costo de la sesión | ❌ | Encapsulamiento, Polimorfismo |
| RN-11 Tarifa no negativa | ❌ | Polimorfismo |
| RN-12 Carga solo si está cargando | ❌ | Encapsulamiento |
| RN-13 Sesión finalizada es final | ❌ | Encapsulamiento |
| RN-14 Liberar cargador | ❌ | Abstracción |
| RN-15 Referencias existentes | ✅ | — |
| RN-16 Batería con espacio | ✅ | — |
| INV-01 Batería en rango | ❌ | Encapsulamiento, Herencia |
| INV-03 Energía de sesión válida | ❌ | Encapsulamiento |
| INV-06 Finalizada no se reactiva | ❌ | Encapsulamiento |
| INV-07 Finalizada libera el cargador | ❌ | Abstracción |
| INV-08 Costo coherente | ❌ | Encapsulamiento, Polimorfismo |

Predicción: la versión rota incumple 16 de 21 reglas e invariantes, y que cada pilar aparezca al menos una vez en la última columna. Si una regla falla por un pilar que no le corresponde, las violaciones se están mezclando (REST-06).

## 2. Requisito → clase → prueba

| Requisito | Reglas | Clase responsable | Prueba |
|---|---|---|---|
| RF-01 Registrar vehículo | RN-04, RN-05 | `Vehicle`, `Battery` | `RN04_shouldRejectNegativeCapacity` |
| RF-02 Registrar cargador | — | `Charger` y subtipos | `RF02_shouldRegisterCharger` |
| RF-03 Consultar compatibilidad | RN-01 | `Charger.isCompatibleWith` | `RN01_shouldRejectIncompatibleConnector` |
| RF-04 Iniciar sesión | RN-01, RN-02, RN-03, RN-15, RN-16 | `ChargingService` | `RN02_shouldRejectSecondActiveSession`, `RN16_shouldRejectFullBattery` |
| RF-05 Finalizar sesión | RN-06 a RN-11, RN-14 | `ChargingSession`, `Charger`, `TariffPolicy` | `RN06_shouldUseMinimumPower`, `RN10_shouldCalculateCost`, `RN14_shouldReleaseCharger` |
| RF-06 Bloquear sesión finalizada | RN-12, RN-13 | `ChargingSession` | `RN13_shouldNotFinishTwice` |

Cada regla e invariante debe tener al menos una prueba que pasa y una que verifica el rechazo.
