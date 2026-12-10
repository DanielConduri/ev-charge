# notif-poc · Mini POC A: romper los pilares de POO

Sistema de notificaciones. Cada pilar de POO se viola una vez
(marcado con `// VIOLACIÓN` en el código) y `Main` muestra qué regla de negocio se rompe.

## Dominio

- **Usuario**: nombre, suscrito, cuota mensual de envíos y envíos usados.
- **Notificacion**: destinatario, mensaje, estado (`PENDIENTE → ENVIADA → ENTREGADA / FALLIDA`) y reintentos.
- **Canales (variantes)**: Email, SMS, Push, WhatsApp, cada uno con costo y límite de caracteres.

| Canal    | Costo  | Límite        |
|----------|--------|---------------|
| Email    | $0.01  | 10.000 car.   |
| SMS      | $0.05  | 160 car.      |
| Push     | $0.00  | —             |
| WhatsApp | $0.08  | —             |

## Reglas de negocio

1. **R1** No enviar a un usuario que canceló la suscripción.
2. **R2** No superar la cuota mensual del usuario.
3. **R3** No reenviar una notificación ya entregada.
4. **R4** Un SMS tiene máximo 160 caracteres.
5. **R5** El total de una campaña es la suma del costo de cada canal usado.

## Pilar → violación → regla rota

| Pilar | Violación | Regla rota | Dónde |
|---|---|---|---|
| Abstracción | No hay concepto `Canal`: el servicio recibe `Object` y usa `instanceof`. WhatsApp no tiene rama y cae en el `else`, que envía sin validar. | **R1**: se envía WhatsApp a un usuario desuscrito. | `ServicioNotificaciones.enviar` |
| Encapsulamiento | `estado`, `usadas` y `suscrito` son públicos. Desde fuera se hace `n.estado = "PENDIENTE"` y `usadas = 0`. | **R2** y **R3**: con cuota 1 la misma notificación se entrega 2 veces. | `Usuario`, `Notificacion`, uso en `Main.encapsulamiento` |
| Herencia | `Sms extends Email` solo para reutilizar `enviar()`. `Email.enviar` valida con su límite fijo de 10.000. | **R4**: se entrega un SMS de 300 caracteres. | `Sms`, `Email.enviar` |
| Polimorfismo | El costo se decide con `if` sobre el texto del canal en lugar de `canal.costo()`. WhatsApp no está en la lista y vale 0. | **R5**: campaña esperada $0.22, calculada $0.06. | `CalculadoraCostos.costo` |

## Diagrama de clases

```mermaid
classDiagram
    class Usuario {
        +String nombre
        +boolean suscrito
        +int cuotaMensual
        +int usadas
    }
    class Notificacion {
        +String estado
        +int reintentos
        +Usuario destinatario
        +String mensaje
    }
    class Email {
        +enviar(Notificacion) boolean
        +nombre() String
        #limiteCaracteres() int
    }
    class Sms {
        +nombre() String
        #limiteCaracteres() int
    }
    class Push { +notificar(Notificacion) }
    class WhatsApp { +mandar(Notificacion) }
    class ServicioNotificaciones { +enviar(Object, Notificacion) }
    class CalculadoraCostos {
        +costo(String) double
        +totalCampana(List~String~) double
    }
    Email <|-- Sms : herencia forzada
    Notificacion --> Usuario
    ServicioNotificaciones ..> Email : instanceof
    ServicioNotificaciones ..> Push : instanceof
    ServicioNotificaciones ..> WhatsApp : cast en else
```

## Cómo ejecutar (Java 11+)

```bash
mvn -q compile exec:java
```

Sin Maven:

```bash
javac -encoding UTF-8 -d out src/main/java/poc/*.java
java -cp out poc.Main
```

## Salida real

```
=== POC A: pilares de POO violados en un sistema de notificaciones ===

--- 1. ABSTRACCION | R1: no enviar a un usuario desuscrito ---
   -> EMAIL rechazado: usuario desuscrito
   -> WHATSAPP enviado a Ana
   [OK  ] Email a desuscrita
   [ROTA] WhatsApp a desuscrita

--- 2. ENCAPSULAMIENTO | R2: no superar la cuota / R3: no reenviar una entregada ---
   -> EMAIL enviado a Beto (10 car.)
   -> EMAIL enviado a Beto (10 car.)
   [ROTA] Entregas con cuota=1 (enviados=2)
   [ROTA] La misma notificacion se entrego una sola vez

--- 3. HERENCIA | R4: SMS maximo 160 caracteres ---
   -> SMS enviado a Caro (300 car.)
   [ROTA] SMS de 300 caracteres rechazado

--- 4. POLIMORFISMO | R5: total de campana = suma del costo por canal ---
   esperado=0.22 obtenido=0.06
   [ROTA] Total de campana correcto
```
