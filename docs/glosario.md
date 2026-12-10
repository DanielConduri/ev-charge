# Notif POC · Glosario

## Dominio

| Término | Significado |
|---|---|
| Notificación | Mensaje que se envía a un usuario |
| Canal | Forma de entregar el mensaje: Email, SMS, Push o WhatsApp |
| Usuario | Persona que recibe notificaciones; puede estar suscrita o no |
| Suscrito | El usuario aceptó recibir mensajes; si cancela, no se le puede enviar (R1) |
| Cuota mensual | Cantidad máxima de envíos que se pueden hacer a un usuario en el mes (R2) |
| Envíos usados | Cuántos envíos ya se han gastado de la cuota |
| Campaña | Conjunto de envíos por varios canales; su costo es la suma de los costos de cada canal (R5) |
| Estado | PENDIENTE, ENVIADA, ENTREGADA o FALLIDA |
| Reintentos | Cuántas veces falló el envío de una notificación |

## Programación orientada a objetos

| Término | Significado simple | Cómo se rompe aquí |
|---|---|---|
| Abstracción | Cada objeto expone lo que hace y esconde cómo | No hay concepto `Canal`; el servicio usa `instanceof` |
| Encapsulamiento | Los datos de un objeto solo se cambian con reglas | Los campos son públicos y se escriben desde fuera |
| Herencia | Un hijo es un caso más específico de su padre | `Sms extends Email`, pero un SMS no es un Email |
| Polimorfismo | Objetos distintos responden al mismo mensaje a su manera | El costo se decide con `if` sobre un texto |
| `instanceof` | Pregunta de qué tipo es un objeto | Señal de que falta abstracción o polimorfismo |
| Violación | Error puesto a propósito y marcado con `// VIOLACIÓN` | Hay una por pilar |

## Sobre la POC

| Término | Significado |
|---|---|
| POC A | La opción orientada a objetos de la Mini POC |
| EXP-01 a EXP-04 | Los cuatro experimentos, uno por pilar |
| R1 a R5 | Las cinco reglas de negocio |
| `OK` y `ROTA` | Resultado de cada comprobación de `Main` |
