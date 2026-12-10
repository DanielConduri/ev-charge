# Notif POC · Requisitos funcionales

## 1. Épica y contexto

**Épica:** construir un sistema de notificaciones sencillo que envía mensajes a usuarios por varios canales (Email, SMS, Push y WhatsApp), y **violarlo a propósito** en los cuatro pilares de la programación orientada a objetos para ver qué regla de negocio se rompe en cada caso.

Es la POC A de la Mini POC de la Semana 2. El objetivo no es un buen sistema: es observar qué falla, cuándo falla y por qué.

### Qué pide la Mini POC y cómo lo cumple este dominio

| Requisito del enunciado | Cómo lo cumple |
|---|---|
| Entidades con variantes o tipos | Cuatro canales: Email, SMS, Push y WhatsApp |
| Estado que cambia con el tiempo | `Notificacion.estado` (PENDIENTE, ENVIADA, ENTREGADA, FALLIDA) y `Usuario.usadas` (envíos usados de la cuota) |
| Cálculos o transformaciones | Costo total de una campaña: suma del costo de cada canal |
| Al menos 3 reglas de negocio | Cinco reglas, R1 a R5 |
| Violar los 4 pilares y mostrar el fallo | Una violación por pilar, cada una rompe una regla (ver `trazabilidad.md`) |

## 2. Modelo del dominio

- **Usuario:** nombre, si está suscrito, cuota mensual de envíos y envíos usados.
- **Notificacion:** destinatario, mensaje, estado y reintentos.
- **Canal:** forma de entregar el mensaje. Cada uno tiene costo y, a veces, un límite de caracteres.

| Canal | Costo | Límite de caracteres |
|---|---|---|
| Email | 0.01 USD | 10.000 |
| SMS | 0.05 USD | 160 |
| Push | 0.00 USD | sin límite |
| WhatsApp | 0.08 USD | sin límite |

Estados de una notificación: `PENDIENTE`, `ENVIADA`, `ENTREGADA`, `FALLIDA`.

## 3. Requisitos funcionales

| ID | Requisito |
|---|---|
| RF-01 | Registrar un usuario con su cuota mensual; empieza suscrito y con cero envíos usados |
| RF-02 | Crear una notificación para un usuario con un mensaje; empieza en `PENDIENTE` |
| RF-03 | Enviar una notificación por un canal (Email, SMS, Push o WhatsApp) |
| RF-04 | Al enviar, actualizar el estado de la notificación y los envíos usados del usuario |
| RF-05 | Calcular el costo total de una campaña según los canales usados |
| RF-06 | Mostrar por consola, para cada regla, si se cumplió (`OK`) o está rota (`ROTA`) |

## 4. Reglas de negocio

| ID | Regla |
|---|---|
| R1 | No enviar a un usuario que canceló la suscripción |
| R2 | No superar la cuota mensual del usuario |
| R3 | No reenviar una notificación ya entregada |
| R4 | Un SMS tiene máximo 160 caracteres |
| R5 | El total de una campaña es la suma del costo de cada canal usado |

## 5. Invariantes

| ID | Invariante | Regla relacionada |
|---|---|---|
| INV-01 | Los envíos usados nunca superan la cuota mensual | R2 |
| INV-02 | Una notificación `ENTREGADA` no vuelve a `PENDIENTE` | R3 |
| INV-03 | El costo de un canal es siempre el mismo, no depende de dónde se calcule | R5 |

## 6. Criterios de aceptación

Cada criterio corresponde a una comprobación de `Main`. En la versión rota, **todos fallan a propósito**.

| ID | Escenario | Resultado esperado | Regla |
|---|---|---|---|
| CA-01 | Enviar por WhatsApp a un usuario desuscrito | Se rechaza | R1 |
| CA-02 | Usuario con cuota 1 envía la misma notificación dos veces | Solo se entrega una vez | R2, R3 |
| CA-03 | Enviar un SMS válido de 120 caracteres | Sale con 120 caracteres (nunca más de 160) | R4 |
| CA-04 | Campaña con Email, SMS y dos WhatsApp | Total 0.22 USD | R5 |

## 7. Diseño esperado (descrito, no implementado)

- Una interfaz `Canal` con `nombre()`, `costo()` y `limiteCaracteres()`; los cuatro canales la implementan.
- `ServicioNotificaciones` recibe un `Canal` y aplica **todas** las reglas en un solo lugar, sin `instanceof`.
- `Usuario` y `Notificacion` con campos privados y métodos que protegen las reglas (por ejemplo `consumirCuota()` y `marcarEntregada()`).
- `Sms` implementa `Canal` y no hereda de `Email`, así que no recibe el pie de baja propio del correo.
- `CalculadoraCostos` suma `canal.costo()`; un canal nuevo trae su propio costo.
