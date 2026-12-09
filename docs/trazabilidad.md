# EV Charge — Trazabilidad

**Versión:** 3.0

Leyenda: ✅ la regla se cumple · ❌ la regla se incumple. Los resultados salen de ejecutar la versión rota (sección 0).

## 0. Cómo se verificó

- **Fecha:** 8 de diciembre de 2026.
- **Compilación:** `mvn clean package` con JDK 21 termina bien y genera `target/ev-charge-broken-1.0.0.jar`.
- **Colección actual:** `EV-Charge-pilares.postman_collection.json` tiene **7 requests y 12 tests** (una request por violación más la preparación mínima). Se corrió contra el código y los 12 pasan, también al repetirla sin reiniciar, porque registrar de nuevo reemplaza los datos.
- **Colección larga:** la versión anterior, con 69 requests y 71 tests (incluye controles de las reglas que se cumplen y más casos de daño), está en el historial de git, en el commit `544720d`. Se usa como evidencia de lo que la colección de 7 no cubre.
- **Comprobación manual:** RN-02, INV-04 e INV-05 se comprobaron con `curl`, porque no están en ninguna de las dos colecciones.

## 1. Resultados en la versión rota

En la columna Evidencia, **Llamada N** es la request número N de la colección de 7 (1 registrar vehículo, 2 registrar DC, 3 registrar inalámbrico, 4 compatibilidad, 5 iniciar sesión, 6 finalizar sesión, 7 escribir la batería).

| Regla / Invariante | ¿Se cumple? | Pilar(es) que la rompen | Evidencia |
|---|---|---|---|
| RN-01 Conector compatible | ❌ | Herencia | Llamada 4: el DC acepta un vehículo sin CCS2 |
| RN-02 Un cargador, una sesión | ❌ (solo tras reactivar) | Encapsulamiento | `curl`: en el flujo normal se cumple; tras reactivar una sesión con `PUT /sessions/{id}`, el cargador queda libre y acepta otra sesión, y quedan dos sesiones `CARGANDO` en el mismo cargador |
| RN-03 Cargador operativo y libre | ✅ | — | Colección larga: rechazo RN-03 |
| RN-04 Capacidad no negativa | ❌ | Encapsulamiento | Llamada 7: capacidad −5 aceptada |
| RN-05 Energía dentro de límites | ❌ | Encapsulamiento, Herencia | Colección larga: 9999 kWh aceptados y un inalámbrico que supera los 60 kWh. En la llamada 6 se entregan 50 kWh con 40 libres, pero no se consulta la batería |
| RN-06 Potencia efectiva | ❌ | Abstracción, Herencia | Llamada 6: 50 kWh en vez de 3,5 (el inalámbrico ignora su límite de 7 kW). Colección larga: el DC da 11 kWh en vez de 50 por el tope de 22 kW |
| RN-07 Energía del intervalo | ✅ | — | Llamada 6: 100 kW × 0,5 h = 50 kWh |
| RN-08 Límite por espacio libre | ❌ | Herencia | Llamada 6: el inalámbrico entrega 50 kWh con solo 40 libres |
| RN-09 Energía de sesión válida | ❌ | Encapsulamiento | Colección larga: energía −10 aceptada |
| RN-10 Costo de la sesión | ❌ | Polimorfismo | Llamada 6: `TIERED` cobra 0,00 USD. Colección larga: también `night` en minúscula |
| RN-11 Tarifa no negativa | ✅ | — | No hay forma de ingresar una tarifa negativa |
| RN-12 Carga solo si está cargando | ✅ | — | Colección larga: no se finaliza una sesión `FINALIZADA` |
| RN-13 Sesión finalizada es final | ❌ | Encapsulamiento | Colección larga: la sesión vuelve a `CARGANDO` y cobra otra vez |
| RN-14 Liberar cargador | ❌ | Abstracción | Colección larga: el inalámbrico queda ocupado |
| RN-15 Referencias existentes | ✅ | — | Colección larga: rechazo RN-15 |
| RN-16 Batería con espacio | ✅ | — | Colección larga: rechazo RN-16 |
| INV-01 Batería en rango | ❌ | Encapsulamiento, Herencia | Igual que RN-05 |
| INV-02 Capacidad válida | ❌ | Encapsulamiento | Llamada 7 (al escribir); colección larga (también al registrar) |
| INV-03 Energía de sesión válida | ❌ | Encapsulamiento | Igual que RN-09 |
| INV-04 Un cargador, una sesión | ❌ | Encapsulamiento | Igual que RN-02 (`curl`) |
| INV-05 Sesión activa, cargador ocupado | ❌ | Encapsulamiento | `curl`: sesión reactivada en `CARGANDO` con `occupied = false` |
| INV-06 Finalizada no se reactiva | ❌ | Encapsulamiento | Igual que RN-13 |
| INV-07 Finalizada libera el cargador | ❌ | Abstracción | Igual que RN-14 |
| INV-08 Costo coherente | ❌ | Polimorfismo | Igual que RN-10 (llamada 6) |

**Resultado:** la versión rota incumple 18 de 24 reglas e invariantes, y cada pilar aparece al menos una vez en la tercera columna. La colección de 7 requests confirma directamente 7 de esos 18 daños (RN-01, RN-04, RN-06, RN-08, RN-10, INV-02 e INV-08), al menos uno por pilar. El resto se confirmó con la colección larga o con `curl`. Las reglas que aparecen con dos pilares están explicadas en `experimentos.md`, sección 2.1.

## 2. Requisito → clase → prueba de Postman

Colección: `code/postman/EV-Charge-pilares.postman_collection.json` (7 requests).

| Requisito | Reglas | Clase responsable | Prueba en Postman |
|---|---|---|---|
| RF-01 Registrar vehículo | RN-04, RN-05 | `Vehiculo`, `Bateria` | Llamada 1. Daño en la llamada 7 (capacidad −5) |
| RF-02 Registrar cargador | — | `CargadorLento`, `CargadorRapido`, `CargadorInalambrico` | Llamadas 2 y 3 |
| RF-03 Consultar compatibilidad | RN-01 | `esCompatibleCon` de cada cargador | Llamada 4. Daño: el DC acepta un vehículo sin CCS2 |
| RF-04 Iniciar sesión | RN-01, RN-02, RN-03, RN-15, RN-16 | `ServicioDeCarga` | Llamada 5. Los rechazos (RN-01, 02, 03, 15 y 16) solo están en la colección larga |
| RF-05 Finalizar sesión | RN-06 a RN-10, RN-14 | `ServicioDeCarga`, `SesionDeCarga` | Llamada 6. Daños de abstracción, herencia por copia y polimorfismo |
| RF-06 Bloquear sesión finalizada | RN-12, RN-13 | `SesionDeCarga` | Sin request en la colección de 7; está en la colección larga |

## 3. Violación → prueba que la confirma

| Violación | Reglas rotas | Llamada de Postman |
|---|---|---|
| EXP-01 Abstracción | RN-06, RN-14, INV-07 | Llamada 6 (potencia). La liberación del cargador solo está en la colección larga |
| EXP-02 Encapsulamiento | RN-02, RN-04, RN-05, RN-09, RN-13, INV-01 a INV-06 | Llamada 7 (capacidad −5). El resto, en la colección larga o con `curl` |
| EXP-03A Herencia incorrecta | RN-01, RN-06 | Llamada 4 (compatibilidad). El tope de 22 kW y `charge-using-ac` solo están en la colección larga |
| EXP-03B Copy-paste | RN-05, RN-08, INV-01 | Llamada 6 (50 kWh con 40 libres) |
| EXP-04 Polimorfismo | RN-10, INV-08 | Llamada 6 (`TIERED` cobra 0,00 USD) |

Las reglas que no aparecen en una violación (RN-03, 07, 11, 12, 15 y 16) se mantienen. La colección de 7 no tiene controles: sus rechazos solo están en la colección larga. RN-02 se cumple en el flujo normal, pero se rompe al reactivar una sesión (EXP-02).
