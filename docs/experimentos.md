# EV Charge — Experimentos de violación de pilares

**Versión:** 3.0 · Documento central de la POC

Hay una sola versión rota (el código de `code/`, que se empaqueta como `ev-charge-broken`) que viola los **cuatro pilares** de la POO. Cada experimento corresponde a un pilar: muestra qué regla de negocio falla en la versión rota y cómo se corregiría con el diseño esperado.

## 1. Resumen

| Exp. | Pilar violado | Defecto | Reglas rotas | Tipo de fallo |
|---|---|---|---|---|
| EXP-01 | Abstracción | El servicio conoce tipos concretos y orquesta detalles del cargador | RN-06, RN-14, INV-07 | Silencioso |
| EXP-02 | Encapsulamiento | `Bateria` y `SesionDeCarga` con estado público y sin validación | RN-02, RN-04, RN-05, RN-09, RN-13, INV-01 a INV-06 | Silencioso |
| EXP-03 | Herencia | `CargadorRapido extends CargadorLento` sin relación real "es-un" y una copia con código duplicado | RN-01, RN-05, RN-06, RN-08, INV-01 | Silencioso y ruidoso |
| EXP-04 | Polimorfismo | Tarifas decididas con `if` sobre texto en vez de delegar | RN-10, INV-08 | Silencioso |

### 1.1 Diferencia entre EXP-01 y EXP-04

| | EXP-01 Abstracción | EXP-04 Polimorfismo |
|---|---|---|
| ¿Qué falla? | El consumidor conoce tipos concretos y detalles internos | El consumidor pregunta una etiqueta en vez de delegar el cálculo |
| Síntoma | `instanceof CargadorLento`, llamadas a `cerrarRele()` desde el servicio | `if (tariffType.equals("NIGHT"))` |
| Ámbito | Ciclo de vida y potencia del cargador | Cálculo del costo |

## 2. Metodología

1. **Un experimento por pilar:** la versión rota contiene cinco violaciones marcadas con `// VIOLACIÓN EXP-0X`: una por pilar, y herencia en dos variantes (EXP-03A herencia incorrecta y EXP-03B copia sin herencia). Los escenarios usan datos distintos para que cada fallo se pueda observar por separado (ver 2.1).
2. **Una versión, una colección:** solo existe la versión rota. La colección de Postman corre contra ella; cada test DAÑO confirma el defecto y nombra en su título el valor que daría el diseño esperado.
3. **Escenario determinista:** datos fijos; el tiempo es dato de entrada.
4. **Evidencia:** resultado esperado, resultado obtenido y regla rota.
5. **Clasificación:** ruidoso (lanza error) o silencioso (dato incorrecto sin error). El silencioso es el más peligroso.

### 2.1 Cruces entre pilares

Algunas reglas se rompen por más de un pilar. Cada escenario se diseñó para que solo uno actúe:

| Regla | Pilares que la rompen | Cómo se aísla en los escenarios |
|---|---|---|
| RN-06 Potencia efectiva | EXP-01 (el `else` ignora el límite del inalámbrico) y EXP-03A (el DC hereda el tope de 22 kW) | ESC-01 usa solo un inalámbrico; ESC-03A usa solo un DC |
| RN-05 / INV-01 Batería en rango | EXP-02 (escritura directa) y EXP-03B (la copia no limita la energía) | ESC-02 escribe el campo por la API; ESC-03B solo carga y compara AC contra inalámbrico |
| `CargadorInalambrico` | EXP-01 (el servicio no lo libera) y EXP-03B (límite de energía sin corregir) | ESC-01 parte con la batería casi vacía, así que el límite no actúa; ESC-03B parte con 59 de 60 kWh |

La colección de Postman actual junta varias violaciones en una sola llamada (la 6 confirma EXP-01, EXP-03B y EXP-04 con un inalámbrico, un vehículo de 20 de 60 kWh y tarifa `TIERED`), así que ahí cada pilar se distingue por el test y no por el escenario. Los escenarios ESC-01 a ESC-04 por separado se reprodujeron con la colección larga (commit `544720d`).

**Datos base:** batería de 60 kWh con 10 kWh; vehículo de 7,4 kW (`TYPE2`); cargador AC de 11 kW; 30 minutos; tarifa plana de 0,25 USD/kWh → 3,7 kWh y 0,93 USD (0,925 redondeado).

## 3. EXP-01 — Violación de Abstracción

**Diseño defectuoso:** en la versión rota no existe el contrato `Cargador`. `ServicioDeCarga` guarda los cargadores como `Object`, usa `instanceof` y ejecuta pasos internos (`ac.cerrarRele()`). La potencia efectiva se calcula en el servicio con una rama `instanceof CargadorLento` y un `else` por defecto, y al finalizar solo libera los cargadores que entran en esa rama (AC, y DC por herencia).

**ESC-01:** la potencia y la liberación solo contemplan la rama `CargadorLento` (que incluye `CargadorRapido`); se usa `CargadorInalambrico` de 7 kW; vehículo de 7,4 kW; se inicia, se cargan 30 min y se finaliza.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Potencia efectiva | 7,0 kW | 7,4 kW (cae en el `else`) |
| Energía | 3,5 kWh | 3,7 kWh |
| Cargador tras finalizar | Libre | **Ocupado** |
| Error | — | Ninguno |

**Corrección:** interfaz `Cargador` con `potenciaEfectivaKw(vehicle)`, `occupy()` y `release()`; el servicio solo conoce el contrato.
**Métricas:** archivos modificados para agregar `CargadorInalambrico`: esperado 1, obtenido 2 o más. `instanceof` en el servicio: esperado 0, obtenido 2 o más.
**Conclusión:** sin un contrato, cada variante nueva obliga a modificar al consumidor.

## 4. EXP-02 — Violación de Encapsulamiento

**Diseño defectuoso:** en la versión rota, `Bateria` con campos públicos (`capacityKWh`, `currentEnergyKWh`) y `SesionDeCarga` con `status` y `energyDeliveredKWh` públicos.

**ESC-02:** código externo hace `battery.currentEnergyKWh = 9999`, `battery.capacityKWh = -5`, `session.status = CARGANDO` sobre una sesión finalizada y `session.energyDeliveredKWh = -10`.

| Intento | Esperado | Obtenido en la versión rota |
|---|---|---|
| 9999 kWh en 60 kWh | Excepción, estado intacto | **Aceptado** |
| Capacidad −5 | Excepción | **Aceptado** |
| Reactivar sesión finalizada | No hay operación para ello | **Sesión reactivada** |
| Energía de sesión −10 | Imposible | **Energía de sesión negativa aceptada** |
| Abrir otra sesión en el cargador de la sesión reactivada | Rechazada (RN-02) | **Dos sesiones `CARGANDO` en un cargador libre** (INV-04, INV-05; comprobado con `curl`, no está en la colección) |

**Corrección:** campos privados, constructor que valida, `charge(energy)` que rechaza valores inválidos, sesión con método `finish()`.
**Métrica:** reglas que se saltan desde fuera de la clase: esperado 0, obtenido 4 o más.
**Conclusión:** el encapsulamiento hace que las invariantes sean propiedad del objeto y no un acuerdo entre programadores.

## 5. EXP-03 — Violación de Herencia

### 5.1 Variante A — Herencia incorrecta (viola LSP)

**Diseño defectuoso:** en la versión rota, `CargadorRapido extends CargadorLento` solo para reutilizar código. `CargadorLento.esCompatibleCon` acepta cualquier vehículo con `TYPE2` y `potenciaEfectivaKw` limita la potencia a 22 kW; el DC hereda ambas reglas.

**ESC-03A:** cargador DC de 150 kW (`CCS2`), vehículo de 100 kW; batería de 100 kWh con 10 kWh; 30 minutos.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Compatibilidad DC con vehículo `TYPE2` | Rechazada | **Aceptada** |
| Potencia efectiva | 100 kW (50 kWh en 30 min) | **22 kW** (11 kWh) |
| `cargarConCorrienteAlterna()` heredado | No existe en DC | Lanza `UnsupportedOperationException` |

**Fallo:** silencioso (compatibilidad y potencia) y ruidoso (`cargarConCorrienteAlterna()`).

### 5.2 Variante B — Sin herencia, copy-paste

**Diseño defectuoso:** en la versión rota, `CargadorInalambrico` es copia de `CargadorLento` en vez de compartir código; la lógica del límite de energía está duplicada.

**ESC-03B:** se corrige el límite (RN-08) solo en `CargadorLento`, y la copia en `CargadorInalambrico` conserva el error; se carga una batería de 59 de 60 kWh con cada tipo (AC e inalámbrico).

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| AC | 1 kWh | 1 kWh |
| Inalámbrico | 1 kWh | **Supera la capacidad** |

**Corrección:** `Cargador` abstracto con la lógica común en un solo lugar; los hijos extienden solo si hay relación real de sustitución.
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

**Corrección:** `PoliticaDeTarifa.calcularCosto(energy)`; el servicio delega.
**Métricas:** archivos tocados para agregar una tarifa: esperado 1, obtenido 2 o más. Ramas `if/else` por tipo: esperado 0, obtenido 3 o más.
**Conclusión:** con etiquetas, el compilador no avisa cuando falta un caso. Es el fallo más grave: cobra cero sin avisar.

## 7. Plantilla de cada experimento

1. Objetivo y pilar. 2. Código defectuoso (en `code/src/main/java/evcharge`, con su marca `// VIOLACIÓN EXP-0X`). 3. Escenario determinista. 4. Esperado vs. obtenido. 5. Regla rota y tipo de fallo. 6. Cómo se corrige (descripción del diseño esperado). 7. Request de Postman cuyo test DAÑO confirma el defecto y nombra el valor esperado. 8. Métrica. 9. Conclusión.

## 8. Esfuerzo de extensión

Se agregan `CargadorInalambrico` y `TarifaNocturna` en la versión rota, y se registra con `git diff`:

| Cambio | Archivos | Líneas | Condicionales tocados |
|---|---|---|---|
| Agregar `CargadorInalambrico` en la versión rota | 3 (1 nuevo y 2 modificados: `ServicioDeCarga` y `Api`) | 51 (42 en el archivo nuevo y 9 en los modificados) | 7 (1 `case`, 4 `instanceof` en el servicio, 1 `else` con conversión de tipo y 1 `instanceof` en `Api`) |
| Agregar `TarifaNocturna` en la versión rota | 1 (`ServicioDeCarga`) | 1 | 1 (otro `else if` sobre un texto) |
| Con el diseño esperado (referencia) | 1 nuevo, 0 modificados | solo la clase nueva | 0 |

Los números de la versión rota se contaron sobre el código actual, buscando las líneas que mencionan cada variante. Con el diseño esperado el servicio no cambia porque depende de un contrato.

## 9. Entregables

- La colección de Postman (`code/postman`, 7 requests) que confirma al menos un daño por pilar; los escenarios completos están en la colección larga del commit `544720d`.
- Una página de conclusiones por pilar.

## 10. Conclusiones por pilar

| Pilar | Qué se rompió | Por qué falla | Cómo lo evita el diseño esperado |
|---|---|---|---|
| Abstracción (EXP-01) | Un cargador inalámbrico de 7 kW entrega 3,7 kWh en vez de 3,5 y queda ocupado para siempre | El servicio conoce tipos concretos, guarda los cargadores como `Object` y cualquier tipo que no espera cae en un `else` | Un contrato `Cargador` con potencia efectiva, ocupar y liberar; el servicio solo conoce el contrato |
| Encapsulamiento (EXP-02) | Batería con 9999 kWh o capacidad negativa, sesión finalizada que se reactiva y vuelve a cobrar | Los campos son públicos y nadie valida: las reglas dependen de la disciplina de cada llamador | Campos privados, constructor que valida y métodos como `charge()` y `finish()` que custodian el estado |
| Herencia (EXP-03A y 03B) | El DC acepta un vehículo TYPE2 y carga a 22 kW en vez de 100; el inalámbrico supera la capacidad de la batería | Heredar sin relación "es-un" arrastra reglas ajenas; copiar código deja correcciones en un solo lugar | Un `Cargador` abstracto con la lógica común una sola vez, o composición |
| Polimorfismo (EXP-04) | Una tarifa `TIERED` o `night` cobra 0,00 USD sin error | La decisión se toma con `if` sobre un texto y el compilador no avisa cuando falta un caso | Una interfaz `PoliticaDeTarifa` con una clase por tarifa; el servicio delega |

**Hallazgo común:** los cuatro fallos son silenciosos, salvo `charge-using-ac`. Ninguno lanza un error en el momento, y por eso solo los detectan las pruebas que revisan los resultados.
