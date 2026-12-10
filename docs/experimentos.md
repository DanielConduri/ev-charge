# Notif POC · Experimentos

Cada experimento tiene una violación, un escenario, lo esperado y lo obtenido. Se ejecutan con `Main`.

## Resumen

| ID | Pilar | Qué se rompe a propósito | Regla rota |
|---|---|---|---|
| EXP-01 | Abstracción | No existe el concepto `Canal`: el servicio recibe `Object` y usa `instanceof` | R1 |
| EXP-02 | Encapsulamiento | `estado`, `usadas` y `suscrito` son campos públicos; `Email.fallar` sobrescribe el estado | R2 y R3 (INV-02) |
| EXP-03 | Herencia | `Sms extends Email` solo para reutilizar `enviar()`; hereda el pie de baja del email | R4 |
| EXP-04 | Polimorfismo | El costo se decide con `if` sobre un texto, no con `canal.costo()` | R5 |

## EXP-01 · Abstracción

**Violación:** `ServicioNotificaciones.enviar` recibe un `Object` y pregunta el tipo con `instanceof`. Email y Push tienen su rama; WhatsApp llegó después y nadie agregó la suya, así que cae en el `else` y se envía **sin validar**.

**Escenario:** Ana está desuscrita; se le envía la misma oferta por Email y por WhatsApp.

| | Email | WhatsApp |
|---|---|---|
| Esperado (R1) | Rechazado | Rechazado |
| Obtenido | Rechazado | **Enviado** |

**Por qué falla:** la regla R1 vive repartida en cada rama, y el canal que falta no tiene ninguna validación.

**Diseño esperado:** una interfaz `Canal` y una sola validación en el servicio para todos.

## EXP-02 · Encapsulamiento

**Violación:** `Usuario.usadas`, `Usuario.suscrito` y `Notificacion.estado` son públicos. Desde fuera se puede escribir `n.estado = "PENDIENTE"` y `usadas = 0`.

**Escenario:** Beto tiene cuota 1. Se envía una notificación, se resetea su estado y su cuota a mano, y se vuelve a enviar.

| | Esperado | Obtenido |
|---|---|---|
| Envíos con cuota 1 (R2) | 1 | **2** |
| Misma notificación entregada (R3) | 1 vez | **2 veces** |

**Por qué falla:** nadie protege el estado; las reglas dependen de que cada llamador se porte bien.

**Segundo escenario (INV-02):** Eva recibe una notificación y se intenta reenviar. El reenvío se rechaza bien (R3), pero `Email.fallar` escribe `n.estado = "FALLIDA"` sin mirar el estado anterior.

| | Esperado | Obtenido |
|---|---|---|
| Estado tras rechazar el reenvío (INV-02) | ENTREGADA | **FALLIDA** |

**Por qué falla:** como `Notificacion` no controla sus transiciones, cualquier clase la cambia a su gusto, incluso el propio canal y sin mala intención. Una notificación que sí llegó al usuario queda registrada como fallida.

**Diseño esperado:** campos privados con métodos como `consumirCuota()`, `marcarEntregada()` y `marcarFallida()`, que rechazan lo inválido (por ejemplo, `marcarFallida()` no hace nada si ya está entregada).

## EXP-03 · Herencia

**Violación:** `Sms extends Email` solo para reutilizar `enviar()`. Un SMS no es un Email. `Email.enviar()` valida con `limiteCaracteres()`, que `Sms` redefine en 160, así que el límite sí se respeta. Pero `Email.enviar()` también agrega `pieDeBaja()` (unos 45 caracteres), un requisito que solo tiene sentido en un correo, y `Sms` lo hereda sin pedirlo.

**Escenario:** se envía un SMS válido de 120 caracteres.

| | Esperado (R4) | Obtenido |
|---|---|---|
| SMS de 120 caracteres | Se entrega con 120 | Se entrega con **165** |
| SMS de 300 caracteres (control) | Rechazado | Rechazado |

**Por qué falla:** el hijo hereda todo el comportamiento del padre, no solo lo que le sirve. Nada en `Sms` está mal y aun así rompe R4: el error viene de la relación "es un", no de un número mal escrito. Si mañana Email agrega otra cosa propia del correo, el SMS también la heredará.

**Diseño esperado:** `Sms` y `Email` implementan `Canal` y cada uno aplica su propio límite.

## EXP-04 · Polimorfismo

**Violación:** `CalculadoraCostos.costo(String canal)` decide con `if` sobre el texto. Falta `"WHATSAPP"` y devuelve 0 en silencio.

**Escenario:** campaña con Email, SMS y dos WhatsApp.

| | Esperado (R5) | Obtenido |
|---|---|---|
| Total | 0.22 USD (0.01 + 0.05 + 0.08 + 0.08) | **0.06 USD** |

**Por qué falla:** cada canal nuevo obliga a editar la calculadora; si se olvida, el costo es cero y nadie lo nota.

**Diseño esperado:** `canal.costo()`; la calculadora solo suma.

## Conclusión

Los cuatro fallos son silenciosos: el programa no lanza ningún error, solo produce resultados incorrectos. Por eso `Main` compara contra lo esperado y marca cada regla como `OK` o `ROTA`.
