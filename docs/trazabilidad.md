# EV Charge — Trazabilidad

**Versión:** 3.0

Leyenda: ✅ la regla se cumple · ❌ la regla se incumple. Los resultados salen de ejecutar la versión rota (sección 0).

## 0. Cómo se verificó

- **Fecha:** 8 de diciembre de 2026.
- **Compilación:** `mvn clean package` con JDK 21 termina bien y genera `target/ev-charge-broken-1.0.0.jar`.
- **Colección:** `EV-Charge-pilares.postman_collection.json` ejecutada 3 veces seguidas con Newman (la línea de comandos de Postman): 69 requests y 71 tests por corrida, **0 fallos**, unos 4 segundos por corrida. Las 3 corridas dan el mismo resultado (RNF-02, RNF-03 y RNF-08 se cumplen).
- **Comprobación manual:** INV-04 e INV-05 no tienen request en la colección; se comprobaron con `curl` (ver nota de RN-02).

## 1. Resultados en la versión rota

| Regla / Invariante | ¿Se cumple? | Pilar(es) que la rompen | Evidencia |
|---|---|---|---|
| RN-01 Conector compatible | ❌ | Herencia | Carpeta 04: el DC acepta un vehículo solo TYPE2 |
| RN-02 Un cargador, una sesión | ❌ (solo tras reactivar) | Encapsulamiento | En el flujo normal se cumple (carpeta 01). Tras reactivar una sesión con `PUT /sessions/{id}`, el cargador queda libre y acepta otra sesión: dos sesiones `CARGANDO` en el mismo cargador (`curl`) |
| RN-03 Cargador operativo y libre | ✅ | — | Carpeta 01: rechazo RN-03 |
| RN-04 Capacidad no negativa | ❌ | Encapsulamiento | Carpeta 03: capacidad −5 aceptada |
| RN-05 Energía dentro de límites | ❌ | Encapsulamiento, Herencia | Carpeta 03 (9999 kWh) y carpeta 05 (inalámbrico supera 60 kWh) |
| RN-06 Potencia efectiva | ❌ | Abstracción, Herencia | Carpeta 02 (3,7 en vez de 3,5 kWh) y carpeta 04 (11 en vez de 50 kWh) |
| RN-07 Energía del intervalo | ✅ | — | Carpeta 01: CA-02 = 3,7 kWh |
| RN-08 Límite por espacio libre | ❌ | Herencia | Carpeta 05: el inalámbrico entrega 3,7 kWh pudiendo 1 |
| RN-09 Energía de sesión válida | ❌ | Encapsulamiento | Carpeta 03: energía −10 aceptada |
| RN-10 Costo de la sesión | ❌ | Polimorfismo | Carpeta 06: `TIERED` y `night` cobran 0,00 USD |
| RN-11 Tarifa no negativa | ✅ | — | No hay forma de ingresar una tarifa negativa |
| RN-12 Carga solo si está cargando | ✅ | — | Carpeta 01: no se finaliza una sesión `FINALIZADA` |
| RN-13 Sesión finalizada es final | ❌ | Encapsulamiento | Carpeta 03: la sesión vuelve a `CARGANDO` y cobra otra vez |
| RN-14 Liberar cargador | ❌ | Abstracción | Carpeta 02: el inalámbrico queda ocupado |
| RN-15 Referencias existentes | ✅ | — | Carpeta 01: rechazo RN-15 |
| RN-16 Batería con espacio | ✅ | — | Carpeta 01: rechazo RN-16 |
| INV-01 Batería en rango | ❌ | Encapsulamiento, Herencia | Igual que RN-05 |
| INV-02 Capacidad válida | ❌ | Encapsulamiento | Carpeta 03: capacidad −5 al escribir y al registrar |
| INV-03 Energía de sesión válida | ❌ | Encapsulamiento | Igual que RN-09 |
| INV-04 Un cargador, una sesión | ❌ | Encapsulamiento | Igual que RN-02 (`curl`) |
| INV-05 Sesión activa, cargador ocupado | ❌ | Encapsulamiento | Sesión reactivada en `CARGANDO` con `occupied = false` (`curl`) |
| INV-06 Finalizada no se reactiva | ❌ | Encapsulamiento | Igual que RN-13 |
| INV-07 Finalizada libera el cargador | ❌ | Abstracción | Igual que RN-14 |
| INV-08 Costo coherente | ❌ | Polimorfismo | Igual que RN-10 |

**Resultado:** la versión rota incumple 18 de 24 reglas e invariantes, y cada pilar aparece al menos una vez en la tercera columna. La predicción anterior era 14 de 21: no incluía INV-02, INV-04 ni INV-05, y no anticipaba que reactivar una sesión (EXP-02) también rompe RN-02. Las reglas que aparecen con dos pilares están explicadas en `experimentos.md`, sección 2.1.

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
| EXP-02 Encapsulamiento | RN-02, RN-04, RN-05, RN-09, RN-13, INV-01 a INV-06 | 03 EXP-02 (RN-02, INV-04 e INV-05 comprobados con `curl`) |
| EXP-03A Herencia incorrecta | RN-01, RN-06 | 04 EXP-03A |
| EXP-03B Copy-paste | RN-05, RN-08, INV-01 | 05 EXP-03B |
| EXP-04 Polimorfismo | RN-10, INV-08 | 06 EXP-04 |

Las reglas que no aparecen en una violación (RN-03, 07, 11, 12, 15 y 16) se mantienen y las verifican los controles de la carpeta 01. RN-02 se cumple en el flujo normal, pero se rompe al reactivar una sesión (EXP-02).
