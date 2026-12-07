# EV Charge — Experimentos de violación de pilares

**Versión:** 3.0 · Documento central de la POC

Hay una sola versión rota (`broken`) que viola los **cuatro pilares** de la POO. Cada experimento corresponde a un pilar: muestra qué regla de negocio falla en la versión rota y cómo se corregiría con el diseño esperado.

## 1. Resumen

| Exp. | Pilar violado | Defecto | Reglas rotas | Tipo de fallo |
|---|---|---|---|---|
| EXP-01 | Abstracción | El servicio conoce tipos concretos y orquesta detalles del cargador | RN-06, RN-14, INV-07 | Silencioso |
| EXP-02 | Encapsulamiento | `Battery` y `ChargingSession` con estado público y sin validación | RN-04, RN-05, RN-09, RN-13, INV-01, INV-03, INV-06 | Silencioso |
| EXP-03 | Herencia | `DCCharger extends ACCharger` sin relación real "es-un" y una copia con código duplicado | RN-01, RN-06, RN-08 | Silencioso y ruidoso |
| EXP-04 | Polimorfismo | Tarifas decididas con `if` sobre texto en vez de delegar | RN-10, RN-11 | Silencioso |

### 1.1 Diferencia entre EXP-01 y EXP-04

| | EXP-01 Abstracción | EXP-04 Polimorfismo |
|---|---|---|
| ¿Qué falla? | El consumidor conoce tipos concretos y detalles internos | El consumidor pregunta una etiqueta en vez de delegar el cálculo |
| Síntoma | `instanceof ACCharger`, llamadas a `closeRelay()` desde el servicio | `if (tariffType.equals("NIGHT"))` |
| Ámbito | Ciclo de vida y potencia del cargador | Cálculo del costo |

## 2. Metodología

1. **Una violación por pilar:** la versión rota contiene cuatro violaciones, una por pilar, cada una en su propia clase o método y marcada con `// VIOLACIÓN EXP-0X`. Los escenarios usan datos distintos para que cada fallo se pueda observar por separado.
2. **Mismo contrato:** ambas versiones implementan `StationFacade` para correr las mismas pruebas.
3. **Escenario determinista:** datos fijos; el tiempo es dato de entrada.
4. **Evidencia:** resultado esperado, resultado obtenido y regla rota.
5. **Clasificación:** ruidoso (lanza error) o silencioso (dato incorrecto sin error). El silencioso es el más peligroso.

**Datos base:** batería de 60 kWh con 10 kWh; vehículo de 7,4 kW (`TYPE2`); cargador AC de 11 kW; 30 minutos; tarifa plana de 0,25 USD/kWh → 3,7 kWh y 0,93 USD (0,925 redondeado).

## 3. EXP-01 — Violación de Abstracción

**Diseño defectuoso:** en la versión rota no existe el contrato `Charger`. `ChargingService` usa `instanceof` y ejecuta pasos internos (`ac.closeRelay()`, `dc.negotiateHandshake()`). La potencia efectiva se calcula en el servicio con una rama por tipo y un `else` por defecto.

**ESC-01:** el servicio solo conoce `ACCharger` y `DCCharger`; se usa `WirelessCharger` de 7 kW; vehículo de 7,4 kW; se inicia, se cargan 30 min y se finaliza.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Potencia efectiva | 7,0 kW | 7,4 kW (cae en el `else`) |
| Energía | 3,5 kWh | 3,7 kWh |
| Cargador tras finalizar | Libre | **Ocupado** |
| Error | — | Ninguno |

**Corrección:** interfaz `Charger` con `effectivePowerKw(vehicle)`, `occupy()` y `release()`; el servicio solo conoce el contrato.
**Métricas:** archivos modificados para agregar `WirelessCharger`: esperado 1, obtenido 2 o más. `instanceof` en el servicio: esperado 0, obtenido 2 o más.
**Conclusión:** sin un contrato, cada variante nueva obliga a modificar al consumidor.

## 4. EXP-02 — Violación de Encapsulamiento

**Diseño defectuoso:** en la versión rota, `Battery` con campos públicos (`capacityKWh`, `currentEnergyKWh`) y `ChargingSession` con `status` y `energyDeliveredKWh` públicos.

**ESC-02:** código externo hace `battery.currentEnergyKWh = 9999`, `battery.capacityKWh = -5`, `session.status = CARGANDO` sobre una sesión finalizada y `session.energyDeliveredKWh = -10`.

| Intento | Esperado | Obtenido en la versión rota |
|---|---|---|
| 9999 kWh en 60 kWh | Excepción, estado intacto | **Aceptado** |
| Capacidad −5 | Excepción | **Aceptado** |
| Reactivar sesión finalizada | No hay operación para ello | **Sesión reactivada** |
| Energía de sesión −10 | Imposible | **Costo negativo** |

**Corrección:** campos privados, constructor que valida, `charge(energy)` que rechaza valores inválidos, sesión con método `finish()`.
**Métrica:** reglas que se saltan desde fuera de la clase: esperado 0, obtenido 4 o más.
**Conclusión:** el encapsulamiento hace que las invariantes sean propiedad del objeto y no un acuerdo entre programadores.

## 5. EXP-03 — Violación de Herencia

### 5.1 Variante A — Herencia incorrecta (viola LSP)

**Diseño defectuoso:** en la versión rota, `DCCharger extends ACCharger` solo para reutilizar código. `ACCharger` fija el conector en `TYPE2` y limita la potencia a 22 kW.

**ESC-03A:** cargador DC de 150 kW (`CCS2`), vehículo de 100 kW; batería de 100 kWh con 10 kWh; 30 minutos.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Compatibilidad DC con vehículo `TYPE2` | Rechazada | **Aceptada** |
| Potencia efectiva | 100 kW (50 kWh en 30 min) | **22 kW** (11 kWh) |
| `chargeUsingAC()` heredado | No existe en DC | Lanza `UnsupportedOperationException` |

**Fallo:** silencioso (compatibilidad y potencia) y ruidoso (`chargeUsingAC()`).

### 5.2 Variante B — Sin herencia, copy-paste

**Diseño defectuoso:** en la versión rota, `WirelessCharger` es copia de `ACCharger` en vez de compartir código; la lógica del límite de energía está duplicada.

**ESC-03B:** se corrige el límite (RN-08) solo en `ACCharger`, y la copia en `WirelessCharger` conserva el error; se carga una batería de 59 de 60 kWh con cada tipo (AC e inalámbrico).

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| AC | 1 kWh | 1 kWh |
| Inalámbrico | 1 kWh | **Supera la capacidad** |

**Corrección:** `Charger` abstracto con la lógica común en un solo lugar; los hijos extienden solo si hay relación real de sustitución.
**Métricas:** lugares a corregir por un mismo bug: esperado 1, obtenido 2 o más.
**Conclusión:** la herencia sin "es-un" hereda reglas ajenas; sin herencia, las reglas duplicadas divergen.

## 6. EXP-04 — Violación de Polimorfismo

**Diseño defectuoso:** en la versión rota, el costo se decide así:
```java
double cost;
if (tariffType.equals("FLAT"))       cost = energy * 0.25;
else if (tariffType.equals("NIGHT")) cost = energy * 0.15;
else                                 cost = 0; // rama por defecto
```

**ESC-04:** se agrega la tarifa `"TIERED"` (0,25 USD hasta 5 kWh, 0,35 después) y nadie actualiza el `if`; se cargan 3,7 kWh. Luego se escribe `"night"` en minúscula.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Costo `TIERED` con 3,7 kWh | 0,93 USD | **0,00 USD** |
| Costo `"night"` en minúscula | Imposible (el tipo es un objeto) | **0,00 USD** |
| Error | — | Ninguno |

**Corrección:** `TariffPolicy.calculateCost(energy)`; el servicio delega.
**Métricas:** archivos tocados para agregar una tarifa: esperado 1, obtenido 2 o más. Ramas `if/else` por tipo: esperado 0, obtenido 3 o más.
**Conclusión:** con etiquetas, el compilador no avisa cuando falta un caso. Es el fallo más grave: cobra cero sin avisar.

## 7. Plantilla de cada experimento

1. Objetivo y pilar. 2. Código defectuoso (en `broken/`, con su marca `// VIOLACIÓN EXP-0X`). 3. Escenario determinista. 4. Esperado vs. obtenido. 5. Regla rota y tipo de fallo. 6. Cómo se corrige (descripción del diseño esperado). 7. Prueba del comportamiento esperado, que falla en la versión rota. 8. Métrica. 9. Conclusión.

## 8. Esfuerzo de extensión

Se agregan `WirelessCharger` y `NightTariff` en la versión rota, y se registra con `git diff`:

| Versión | Archivos modificados | Líneas cambiadas | Condicionales tocados |
|---|---|---|---|
| Versión rota | | | |

## 9. Entregables

- La colección de Postman (`code/postman`) que ejecuta ESC-01 a ESC-04 y confirma cada daño.
- Una página de conclusiones por pilar.
