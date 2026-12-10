# notif-poc — Experimentos de violación de pilares

**Versión:** 4.0 · Documento central de la POC

Hay una sola versión rota (paquete `poc`) que viola los **cuatro pilares** de la POO. Cada experimento corresponde a un pilar: muestra qué regla de negocio falla en la versión rota y cómo se corregiría con el diseño esperado.

## 1. Resumen

| Exp. | Pilar violado | Defecto | Reglas rotas | Tipo de fallo | Dónde |
|---|---|---|---|---|---|
| EXP-01 | Abstracción | No existe `Canal`: el servicio recibe `Object` y usa `instanceof`; WhatsApp cae en el `else` sin validar | RN-01, INV-03 | Silencioso | `ServicioNotificaciones.enviar` |
| EXP-02 | Encapsulamiento | `estado`, `usadas` y `suscrito` son campos públicos que cualquiera reescribe | RN-02, RN-03, INV-01, INV-02 | Silencioso | `Usuario`, `Notificacion`, `Main.encapsulamiento` |
| EXP-03 | Herencia | `Sms extends Email` sin relación "es-un"; hereda un `enviar()` con el límite fijo de Email | RN-04, INV-04 | Silencioso | `Sms`, `Email.enviar` |
| EXP-04 | Polimorfismo | El costo se decide con `if` sobre el texto del canal en vez de `canal.costo()` | RN-05, INV-05 | Silencioso | `CalculadoraCostos.costo` |

### 1.1 Diferencia entre EXP-01 y EXP-04

| | EXP-01 Abstracción | EXP-04 Polimorfismo |
|---|---|---|
| ¿Qué falla? | El consumidor conoce tipos concretos y cómo se envía por cada uno | El consumidor pregunta una etiqueta en vez de delegar el cálculo |
| Síntoma | `canal instanceof Email`, `canal instanceof Push`, conversión `(WhatsApp) canal` en el `else` | `if (canal.equals("SMS"))` |
| Ámbito | Envío y validación de reglas | Cálculo del costo |

## 2. Metodología

1. **Una violación por pilar:** la versión rota contiene cuatro violaciones, cada una marcada con `// VIOLACIÓN (pilar)`. Cada escenario usa su propio usuario (Ana, Beto, Caro) para que cada fallo se observe por separado.
2. **Escenario determinista:** datos fijos, sin tiempo ni aleatoriedad.
3. **Verificación del comportamiento esperado:** `Main.verificar(descripción, condición)` evalúa la regla, no el código defectuoso. Imprime `[OK]` si se cumple y `[ROTA]` si no.
4. **Evidencia:** resultado esperado, resultado obtenido y regla rota.
5. **Clasificación:** ruidoso (lanza error) o silencioso (dato incorrecto sin error). El silencioso es el más peligroso.

**Cómo ejecutar:** `mvn -q compile exec:java` desde `notif-poc/`.

## 3. EXP-01 — Violación de Abstracción

**Diseño defectuoso:** no existe un contrato `Canal`. `ServicioNotificaciones.enviar(Object canal, Notificacion n)` pregunta el tipo con `instanceof` y llama a un método distinto por canal (`enviar`, `notificar`, `mandar`). Las reglas quedan repartidas: Email las valida dentro de su clase, Push solo valida la suscripción en el servicio, y WhatsApp, que llegó después, cae en el `else` y se envía sin ninguna validación.

**ESC-01** (`Main.abstraccion`): Ana, cuota 10, desuscrita. Se le envía "Oferta" por Email y por WhatsApp.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Email a desuscrita | Rechazado | Rechazado `[OK]` |
| WhatsApp a desuscrita | Rechazado | **Entregado** `[ROTA]` |
| Error | — | Ninguno |

**Corrección:** interfaz `Canal` con `enviar(notificacion)`; una clase base aplica las reglas comunes antes de delegar el envío al canal; el servicio solo conoce el contrato.
**Métricas:** `instanceof` en el servicio: esperado 0, obtenido 2 más una conversión forzada. Archivos a modificar para agregar un canal: esperado 1, obtenido 2 o más.
**Conclusión:** sin un contrato, cada canal nuevo obliga a modificar al consumidor, y si nadie lo hace, el canal queda fuera de las reglas sin que el compilador avise.

## 4. EXP-02 — Violación de Encapsulamiento

**Diseño defectuoso:** `Usuario.usadas`, `Usuario.suscrito` y `Notificacion.estado` son públicos. `estado` es un `String` sin transiciones controladas.

**ESC-02** (`Main.encapsulamiento`): Beto, cuota 1. Se envía "Tu factura" por Email. Después, código externo hace `n.estado = "PENDIENTE"` y `beto.usadas = 0`, y se envía de nuevo.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Envíos con cuota 1 | 1 | **2** `[ROTA]` |
| Veces que se entrega la misma notificación | 1 | **2** `[ROTA]` |
| Error | — | Ninguno |

**Corrección:** campos privados; `Usuario.registrarEnvio()` que rechaza superar la cuota; `Notificacion.marcarEntregada()` y `marcarFallida()` como únicas transiciones, con `ENTREGADA` como estado terminal; `estado` como `enum`.
**Métrica:** reglas que se saltan desde fuera de la clase: esperado 0, obtenido 2 en este escenario (y cualquier otra, porque `suscrito` también es público).
**Conclusión:** el encapsulamiento hace que las invariantes sean propiedad del objeto y no un acuerdo entre programadores. Email valida bien la cuota y el estado, pero la validación no sirve si cualquiera puede reescribir los datos que valida.

## 5. EXP-03 — Violación de Herencia

**Diseño defectuoso:** `Sms extends Email` solo para reutilizar `enviar()`. Un SMS no "es un" Email. `Sms` sobrescribe `limiteCaracteres()` con 160, pero `Email.enviar()` compara contra el número fijo `10_000` y nunca llama a `limiteCaracteres()`. Además, como `Sms` es subtipo de `Email`, el servicio lo atrapa en la rama `instanceof Email`.

**ESC-03** (`Main.herencia`): Caro, cuota 10. Se envía por SMS un mensaje de 300 caracteres.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| SMS de 300 caracteres | Rechazado | **Entregado** `[ROTA]` |
| Error | — | Ninguno |

**Corrección:** clase abstracta `CanalBase` con las reglas comunes y un método abstracto `limiteCaracteres()` que cada canal define; `Email` y `Sms` son hermanos, no padre e hijo.
**Métrica:** lugares que deciden el límite de caracteres de un SMS: esperado 1, obtenido 2 (la sobrescritura, que no tiene efecto, y el número fijo en `Email.enviar`).
**Conclusión:** heredar sin relación "es-un" arrastra reglas ajenas: el SMS hereda el límite del Email. La sobrescritura da una falsa sensación de que la regla existe.

## 6. EXP-04 — Violación de Polimorfismo

**Diseño defectuoso:** el costo se decide así:
```java
if (canal.equals("EMAIL")) return 0.01;
if (canal.equals("SMS"))   return 0.05;
if (canal.equals("PUSH"))  return 0.00;
return 0; // falta "WHATSAPP"
```

**ESC-04** (`Main.polimorfismo`): campaña con EMAIL, SMS, WHATSAPP y WHATSAPP.

| | Esperado | Obtenido en la versión rota |
|---|---|---|
| Total de la campaña | 0,22 USD | **0,06 USD** `[ROTA]` |
| Costo de un `"whatsapp"` en minúscula u otro texto no previsto | Imposible (el canal es un objeto) | **0,00 USD** |
| Error | — | Ninguno |

**Corrección:** `Canal.costo()`; cada canal declara su precio y `CalculadoraCostos` suma `canal.costo()` sin preguntar por el tipo.
**Métricas:** archivos tocados para agregar un canal: esperado 1, obtenido 2 o más. Ramas `if` por tipo: esperado 0, obtenido 3.
**Conclusión:** con etiquetas, el compilador no avisa cuando falta un caso. Es el fallo más caro: la campaña se cobra de menos sin ningún error.

## 7. Plantilla de cada experimento

1. Objetivo y pilar. 2. Código defectuoso (con su marca `// VIOLACIÓN`). 3. Escenario determinista (método de `Main`). 4. Esperado vs. obtenido. 5. Regla rota y tipo de fallo. 6. Cómo se corrige (descripción del diseño esperado). 7. Verificación del comportamiento esperado, que muestra `[ROTA]` en la versión rota. 8. Métrica. 9. Conclusión.

## 8. Esfuerzo de extensión

Caso analizado: agregar el canal **WhatsApp** (costo 0,08 USD, sin límite).

| Cambio | Archivos | Qué hay que tocar |
|---|---|---|
| Agregar WhatsApp en la versión rota, correctamente | 3 (1 nuevo y 2 modificados) | `WhatsApp.java`; una rama `instanceof` en `ServicioNotificaciones` con las validaciones de suscripción, cuota y estado; un `if` en `CalculadoraCostos` |
| Lo que realmente se hizo en la versión rota | 1 (solo `WhatsApp.java`) | Nada más, y por eso se rompen RN-01 (EXP-01) y RN-05 (EXP-04) |
| Con el diseño esperado (referencia) | 1 nuevo, 0 modificados | `WhatsApp extends CanalBase` con `costo()` y `limiteCaracteres()` |

Con el diseño esperado el servicio y la calculadora no cambian porque dependen de un contrato. En la versión rota, olvidar un archivo no da error de compilación: el canal se envía sin validar y cuesta cero.

## 9. Hallazgos colaterales

Defectos que la versión rota tiene en el código pero que `Main` no ejercita. Son consecuencia de las mismas violaciones:

| Hallazgo | Causa | Regla afectada |
|---|---|---|
| WhatsApp tampoco valida la cuota ni suma envíos usados | EXP-01: cae en el `else` sin reglas | RN-02 |
| Push enviado por el servicio no valida cuota ni estado `ENTREGADA` | EXP-01: cada rama valida cosas distintas | RN-02, RN-03 |
| Push rechazado por desuscripción no pasa a `FALLIDA` ni suma reintento | EXP-01: el rechazo está en el servicio, no en el canal | RF-04 |
| `Sms.limiteCaracteres()` es código muerto | EXP-03 | RN-04 |
| El estado `ENVIADA` nunca se usa | EXP-02: estado como texto libre sin transiciones | — |
| Los costos usan `double` | Fuera del alcance de los pilares; con montos mayores habría errores de redondeo | RN-05 |

## 10. Entregables

- El programa `poc.Main`, que ejecuta ESC-01 a ESC-04 y muestra cada daño con `[ROTA]`.
- Esta página con las conclusiones por pilar.

## 11. Conclusiones por pilar

| Pilar | Qué se rompió | Por qué falla | Cómo lo evita el diseño esperado |
|---|---|---|---|
| Abstracción (EXP-01) | Un WhatsApp se entrega a una usuaria desuscrita | El servicio conoce tipos concretos, recibe `Object` y el canal que no espera cae en un `else` sin reglas | Un contrato `Canal` y una base que aplica las reglas antes de enviar; el servicio solo conoce el contrato |
| Encapsulamiento (EXP-02) | Con cuota 1 la misma notificación se entrega 2 veces | Los campos son públicos: cualquiera resetea el estado y la cuota | Campos privados y métodos que custodian las transiciones y la cuota |
| Herencia (EXP-03) | Se entrega un SMS de 300 caracteres | Heredar sin relación "es-un" arrastra el límite del Email | Una base abstracta con `limiteCaracteres()` abstracto; Email y SMS como hermanos |
| Polimorfismo (EXP-04) | Una campaña de 0,22 USD se calcula en 0,06 | La decisión se toma con `if` sobre un texto y el compilador no avisa cuando falta un caso | `Canal.costo()`; la calculadora delega |

**Hallazgo común:** los cuatro fallos son silenciosos. Ninguno lanza un error; solo se detectan porque `Main` compara el resultado con la regla.
