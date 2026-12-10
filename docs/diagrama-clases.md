# Notif POC · Diagrama de clases

Se escriben en Mermaid; GitHub y VS Code (con una extensión de Mermaid) los muestran como imagen.

## 1. Versión rota (la que está en `src/`)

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
        +componer(Notificacion) String
        +nombre() String
        #limiteCaracteres() int
        #pieDeBaja() String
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
    Email <|-- Sms : EXP-03 herencia forzada
    Notificacion --> Usuario
    ServicioNotificaciones ..> Email : instanceof
    ServicioNotificaciones ..> Push : instanceof
    ServicioNotificaciones ..> WhatsApp : cast en else

    note for ServicioNotificaciones "EXP-01 Abstracción: recibe Object y usa instanceof; WhatsApp cae en el else sin validar."
    note for Usuario "EXP-02 Encapsulamiento: campos públicos."
    note for Notificacion "EXP-02 Encapsulamiento: estado público."
    note for Sms "EXP-03 Herencia: hereda pieDeBaja(); un SMS de 120 sale con 165."
    note for CalculadoraCostos "EXP-04 Polimorfismo: if sobre un texto; falta WHATSAPP."
```

## 2. Diseño esperado (no implementado)

```mermaid
classDiagram
    class Canal {
        <<interface>>
        +nombre() String
        +costo() double
        +limiteCaracteres() int
    }
    class Email
    class Sms
    class Push
    class WhatsApp
    class ServicioNotificaciones {
        +enviar(Canal, Notificacion) boolean
    }
    class Usuario {
        -String nombre
        -boolean suscrito
        -int cuotaMensual
        -int usadas
        +consumirCuota()
    }
    class Notificacion {
        -EstadoNotificacion estado
        +marcarEntregada()
    }
    class CalculadoraCostos {
        +totalCampana(List~Canal~) double
    }
    Canal <|.. Email
    Canal <|.. Sms
    Canal <|.. Push
    Canal <|.. WhatsApp
    ServicioNotificaciones --> Canal
    ServicioNotificaciones --> Usuario
    CalculadoraCostos --> Canal
    Notificacion --> Usuario
```

## 3. Qué cambia

| Pilar | Versión rota | Diseño esperado |
|---|---|---|
| Abstracción | El servicio recibe `Object` y usa `instanceof` | Depende solo de `Canal` |
| Encapsulamiento | Campos públicos | Campos privados con métodos que validan |
| Herencia | `Sms extends Email` | Ambos implementan `Canal` |
| Polimorfismo | `costo(String)` con `if` | `canal.costo()` |
