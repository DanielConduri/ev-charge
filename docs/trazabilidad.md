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
| RN-10 Costo de la sesión | ❌ | Polimorfismo |
| RN-11 Tarifa no negativa | ✅ | — |
| RN-12 Carga solo si está cargando | ✅ | — |
| RN-13 Sesión finalizada es final | ❌ | Encapsulamiento |
| RN-14 Liberar cargador | ❌ | Abstracción |
| RN-15 Referencias existentes | ✅ | — |
| RN-16 Batería con espacio | ✅ | — |
| INV-01 Batería en rango | ❌ | Encapsulamiento, Herencia |
| INV-03 Energía de sesión válida | ❌ | Encapsulamiento |
| INV-06 Finalizada no se reactiva | ❌ | Encapsulamiento |
| INV-07 Finalizada libera el cargador | ❌ | Abstracción |
| INV-08 Costo coherente | ❌ | Polimorfismo |

Predicción: la versión rota incumple 14 de 21 reglas e invariantes, y que cada pilar aparezca al menos una vez en la última columna. Si una regla falla por un pilar que no le corresponde, las violaciones se están mezclando (REST-06).

## 2. Requisito → clase → prueba de Postman

Colección: `code/postman/EV-Charge-pilares.postman_collection.json`.

| Requisito | Reglas | Clase responsable | Prueba en Postman |
|---|---|---|---|
| RF-01 Registrar vehículo | RN-04, RN-05 | `Vehicle`, `Battery` | Carpeta 01: "RF-01 Registrar vehículo". Daño en carpeta 03 (capacidad -5 y 9999 kWh) |
| RF-02 Registrar cargador | — | `ACCharger`, `DCCharger`, `WirelessCharger` | Carpeta 01: "RF-02 Registrar cargador AC" y "fuera de servicio" |
| RF-03 Consultar compatibilidad | RN-01 | `isCompatibleWith` de cada cargador | Carpeta 01: compatibilidad AC. Daño en carpeta 04 (DC acepta TYPE2) |
| RF-04 Iniciar sesión | RN-01, RN-02, RN-03, RN-15, RN-16 | `ChargingService` | Carpeta 01: "RF-04 Iniciar sesión válida" y los rechazos RN-01, RN-02, RN-03, RN-15 y RN-16 |
| RF-05 Finalizar sesión | RN-06 a RN-10, RN-14 | `ChargingService`, `ChargingSession` | Carpeta 01: "RF-05 Finalizar sesión" (CA-02 y CA-03). Daños en carpetas 02, 04, 05 y 06 |
| RF-06 Bloquear sesión finalizada | RN-12, RN-13 | `ChargingSession` | Carpeta 01: "RF-06 Rechaza finalizar de nuevo". Daño en carpeta 03 (sesión reactivada) |

## 3. Violación → prueba que la confirma

| Violación | Reglas rotas | Carpeta de Postman |
|---|---|---|
| EXP-01 Abstracción | RN-06, RN-14, INV-07 | 02 EXP-01 |
| EXP-02 Encapsulamiento | RN-04, RN-05, RN-09, RN-13, INV-01, INV-03, INV-06 | 03 EXP-02 |
| EXP-03A Herencia incorrecta | RN-01, RN-06 | 04 EXP-03A |
| EXP-03B Copy-paste | RN-05, RN-08, INV-01 | 05 EXP-03B |
| EXP-04 Polimorfismo | RN-10, INV-08 | 06 EXP-04 |

Las reglas que no aparecen en una violación (RN-02, 03, 07, 11, 12, 15 y 16) se mantienen y las verifican los controles de la carpeta 01.
