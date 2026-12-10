# notif-poc · Mini POC A: romper los pilares de POO

Sistema de notificaciones escrito **mal a propósito**. Cada pilar de la programación orientada a objetos se viola una vez (marcado con `// VIOLACIÓN` en el código) y `Main` muestra qué regla de negocio se rompe.

## Estructura del proyecto

```
notif-poc/
├── README.md                  Este archivo
├── pom.xml                    Maven (sin dependencias)
├── docs/
│   ├── RF.md                  Épica, requisitos, reglas R1 a R5, criterios y diseño esperado
│   ├── RNF.md                 Requisitos no funcionales
│   ├── experimentos.md        EXP-01 a EXP-04: escenario, esperado y obtenido
│   ├── trazabilidad.md        Regla, pilar, archivo y comprobación
│   ├── glosario.md            Términos del dominio y de POO
│   ├── diagrama-clases.md     Versión rota y diseño esperado (Mermaid)
│   └── conclusiones.md        Qué aprendimos y esfuerzo de agregar un canal
├── src/test/java/poc/
│   └── Pruebas.java           11 pruebas automáticas (daño y control)
└── src/main/java/poc/         Código de la versión rota
    ├── Main.java              Ejecuta los 4 experimentos y muestra OK o ROTA
    ├── Usuario.java           EXP-02
    ├── Notificacion.java      EXP-02
    ├── ServicioNotificaciones.java   EXP-01
    ├── Email.java, Sms.java   EXP-03
    ├── Push.java, WhatsApp.java
    └── CalculadoraCostos.java EXP-04
```

## Dominio

- **Usuario:** nombre, suscrito, cuota mensual de envíos y envíos usados.
- **Notificacion:** destinatario, mensaje, estado (`PENDIENTE`, `ENVIADA`, `ENTREGADA`, `FALLIDA`) y reintentos.
- **Canales (variantes):** Email, SMS, Push y WhatsApp, cada uno con costo y límite de caracteres.

| Canal | Costo | Límite |
|---|---|---|
| Email | 0.01 USD | 10.000 car. |
| SMS | 0.05 USD | 160 car. |
| Push | 0.00 USD | sin límite |
| WhatsApp | 0.08 USD | sin límite |

## Reglas de negocio

1. **R1** No enviar a un usuario que canceló la suscripción.
2. **R2** No superar la cuota mensual del usuario.
3. **R3** No reenviar una notificación ya entregada.
4. **R4** Un SMS tiene máximo 160 caracteres.
5. **R5** El total de una campaña es la suma del costo de cada canal usado.

## Pilar, violación y regla rota

| Pilar | Violación | Regla rota | Dónde |
|---|---|---|---|
| Abstracción (EXP-01) | No hay concepto `Canal`: el servicio recibe `Object` y usa `instanceof`. WhatsApp cae en el `else` y se envía sin validar | R1: se envía WhatsApp a un usuario desuscrito | `ServicioNotificaciones.enviar` |
| Encapsulamiento (EXP-02) | `estado`, `usadas` y `suscrito` son públicos y se escriben desde fuera; incluso `Email.fallar` pasa una notificación ENTREGADA a FALLIDA | R2 y R3: con cuota 1 la misma notificación se entrega 2 veces; INV-02: una entregada termina como FALLIDA | `Usuario`, `Notificacion`, `Email.fallar` |
| Herencia (EXP-03) | `Sms extends Email` solo para reutilizar `enviar()`, y hereda también el pie de baja que todo email agrega | R4: un SMS válido de 120 caracteres sale con 165 | `Sms`, `Email.pieDeBaja`, `Email.enviar` |
| Polimorfismo (EXP-04) | El costo se decide con `if` sobre un texto; WhatsApp no está y vale 0 | R5: campaña esperada 0.22, calculada 0.06 | `CalculadoraCostos.costo` |

Detalle en [`docs/experimentos.md`](docs/experimentos.md) y [`docs/trazabilidad.md`](docs/trazabilidad.md). Diagramas en [`docs/diagrama-clases.md`](docs/diagrama-clases.md).

## Cómo ejecutar (Java 11 o superior)

```bash
mvn -q compile exec:java
```

Sin Maven:

```bash
javac -encoding UTF-8 -d out src/main/java/poc/*.java
java -cp out poc.Main
```

## Pruebas automáticas

Sin librerías externas. Una prueba en verde `[OK]` marca daño confirmado; las `CONTROL` confirman una regla que sí se cumple.

```bash
javac -encoding UTF-8 -d out src/main/java/poc/*.java src/test/java/poc/Pruebas.java
java -cp out poc.Pruebas
```

Termina con código 1 si alguna prueba falla.

## Salida esperada de `Main`

```
=== POC A: pilares de POO violados en un sistema de notificaciones ===

--- 1. ABSTRACCION | R1: no enviar a un usuario desuscrito ---
   -> EMAIL rechazado: usuario desuscrito
   -> WHATSAPP enviado a Ana
   [OK  ] Email a desuscrita
   [ROTA] WhatsApp a desuscrita

--- 2. ENCAPSULAMIENTO | R2: no superar la cuota / R3: no reenviar una entregada ---
   -> EMAIL enviado a Beto (55 car.)
   -> EMAIL enviado a Beto (55 car.)
   [ROTA] Entregas con cuota=1 (enviados=2)
   [ROTA] La misma notificacion se entrego una sola vez
   -> EMAIL enviado a Eva (54 car.)
   -> EMAIL rechazado: ya fue entregada
   [ROTA] Tras rechazar el reenvio sigue ENTREGADA (estado=FALLIDA)

--- 3. HERENCIA | R4: SMS maximo 160 caracteres ---
   -> SMS enviado a Caro (165 car.)
   [OK  ] SMS valido de 120 car. se entrega
   [ROTA] SMS entregado con <=160 car. (salieron 165)

--- 4. POLIMORFISMO | R5: total de campana = suma del costo por canal ---
   esperado=0.22 obtenido=0.06
   [ROTA] Total de campana correcto
```

Que cada regla tenga al menos una comprobación `ROTA` es el resultado buscado: muestra que cada violación tiene consecuencias reales.
