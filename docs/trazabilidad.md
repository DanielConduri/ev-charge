# Notif POC · Trazabilidad

## 1. Reglas, violaciones y comprobaciones

| Regla | Pilar violado | Experimento | Dónde está la violación | Comprobación en `Main` | Resultado |
|---|---|---|---|---|---|
| R1 No enviar a un desuscrito | Abstracción | EXP-01 | `ServicioNotificaciones.enviar` (rama `else`) | `abstraccion()` | ROTA con WhatsApp; Email y Push sí la cumplen |
| R2 No superar la cuota | Encapsulamiento | EXP-02 | `Usuario.usadas` público | `encapsulamiento()` | ROTA |
| R3 No reenviar una entregada | Encapsulamiento | EXP-02 | `Notificacion.estado` público | `encapsulamiento()` | ROTA |
| INV-02 Entregada no cambia de estado | Encapsulamiento | EXP-02 | `Email.fallar` sobrescribe `estado` | `encapsulamiento()` | ROTA |
| R4 SMS máximo 160 caracteres | Herencia | EXP-03 | `Sms extends Email`; `Email.enviar` agrega `pieDeBaja()` | `herencia()` | ROTA: un SMS de 120 sale con 165 |
| R5 Total = suma de costos | Polimorfismo | EXP-04 | `CalculadoraCostos.costo` | `polimorfismo()` | ROTA |

**Resultado:** las cinco reglas quedan incumplidas y cada pilar rompe al menos una.

## 2. Requisitos y criterios

| Criterio | Regla | Experimento | RF relacionado |
|---|---|---|---|
| CA-01 | R1 | EXP-01 | RF-03 |
| CA-02 | R2, R3 | EXP-02 | RF-03, RF-04 |
| CA-03 | R4 | EXP-03 | RF-03 |
| CA-04 | R5 | EXP-04 | RF-05 |

## 3. Reglas e invariantes

| Invariante | Regla | Se rompe en |
|---|---|---|
| INV-01 Envíos usados no superan la cuota | R2 | EXP-02 |
| INV-02 Entregada no vuelve a pendiente ni pasa a fallida | R3 | EXP-02 (`Main` resetea a PENDIENTE; `Email.fallar` la pasa a FALLIDA) |
| INV-03 Costo único por canal | R5 | EXP-04 |

## 4. Pruebas automáticas (`Pruebas.java`)

| Prueba | Tipo | Regla | Experimento |
|---|---|---|---|
| WhatsApp se entrega a un desuscrito | Daño | R1 | EXP-01 |
| Email rechaza a un desuscrito | Control | R1 | EXP-01 |
| Push no revisa la cuota | Daño | R2 | EXP-01 |
| Campos públicos permiten reenviar con cuota 1 | Daño | R2, R3 | EXP-02 |
| Sin tocar los campos, el segundo envío se rechaza | Control | R2, R3 | EXP-02 |
| Rechazar un reenvío pasa una entregada a FALLIDA | Daño | R3 (INV-02) | EXP-02 |
| SMS válido de 120 caracteres sale con más de 160 por el pie heredado | Daño | R4 | EXP-03 |
| SMS de 300 caracteres se rechaza (el límite propio sí se usa) | Control | R4 | EXP-03 |
| Email de más de 10.000 caracteres se rechaza | Control | R4 | EXP-03 |
| Campaña con WhatsApp da 0.06 y no 0.22 | Daño | R5 | EXP-04 |
| Campaña sin WhatsApp se calcula bien | Control | R5 | EXP-04 |

Hallazgo que apareció al probar: Push tampoco respeta la cuota (R2), porque su rama del servicio solo copió la regla R1.

## 5. Archivos por pilar

| Pilar | Archivos |
|---|---|
| Abstracción | `ServicioNotificaciones.java`, `WhatsApp.java`, `Push.java` |
| Encapsulamiento | `Usuario.java`, `Notificacion.java`, `Email.java` (`fallar`) |
| Herencia | `Email.java`, `Sms.java` |
| Polimorfismo | `CalculadoraCostos.java` |
