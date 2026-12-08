# EV Charge — Diagrama de clases

**Versión:** 3.0

Dos diagramas: la **versión rota** que está en `code/` y el **diseño esperado** de `RF.md` (sección 5), que no se implementa. Se escriben en Mermaid; GitHub, GitLab y VS Code (con una extensión de Mermaid) los muestran como imagen. También están exportados como imagen en `diagrama-version-rota.png` y `diagrama-diseno-esperado.png`.

## 1. Versión rota

Las notas marcan dónde está cada violación.

```mermaid
classDiagram
    direction LR

    class ChargingService {
        -Map~String,Vehicle~ vehicles
        -Map~String,Object~ chargers
        -Map~String,ChargingSession~ sessions
        +registerCharger(type, id, connector, maxPowerKw, status) Object
        +startSession(vehicleId, chargerId, tariff) ChargingSession
        +finishSession(sessionId, minutes) ChargingSession
        +isCompatible(Object charger, Vehicle v) boolean
        -costOf(String tariff, energy) BigDecimal
        -isOccupied(Object c) boolean
        -setOccupied(Object c, boolean value)
    }

    class ACCharger {
        +String id
        +ConnectorType connector
        +BigDecimal maxPowerKw
        +OperationalStatus status
        +boolean occupied
        +isCompatibleWith(Vehicle v) boolean
        +effectivePowerKw(Vehicle v) BigDecimal
        +limitEnergy(energy, Battery b) BigDecimal
        +closeRelay()
        +chargeUsingAC()
    }

    class DCCharger {
        +negotiateHandshake()
        +chargeUsingAC() lanza UnsupportedOperationException
    }

    class WirelessCharger {
        +String id
        +ConnectorType connector
        +BigDecimal maxPowerKw
        +OperationalStatus status
        +boolean occupied
        +isCompatibleWith(Vehicle v) boolean
        +effectivePowerKw(Vehicle v) BigDecimal
        +limitEnergy(energy, Battery b) BigDecimal
        +stopInduction()
    }

    class Vehicle {
        +String id
        +Battery battery
        +List~ConnectorType~ connectors
        +BigDecimal maxChargingPowerKw
    }

    class Battery {
        +BigDecimal capacityKWh
        +BigDecimal currentEnergyKWh
    }

    class ChargingSession {
        +String id
        +String vehicleId
        +String chargerId
        +String tariff
        +SessionStatus status
        +BigDecimal energyDeliveredKWh
        +BigDecimal cost
    }

    ACCharger <|-- DCCharger : EXP-03A herencia sin es-un
    ChargingService ..> ACCharger : instanceof
    ChargingService ..> WirelessCharger : instanceof y cast
    ChargingService o-- Vehicle
    ChargingService o-- ChargingSession
    Vehicle *-- Battery

    note for ChargingService "EXP-01 Abstracción: guarda cargadores como Object, usa instanceof y un else por defecto.<br>EXP-04 Polimorfismo: costOf decide la tarifa con if sobre un texto."
    note for WirelessCharger "EXP-03B: copia de ACCharger sin herencia; limitEnergy conserva el bug (no limita)."
    note for Battery "EXP-02 Encapsulamiento: campos públicos sin validación."
    note for ChargingSession "EXP-02 Encapsulamiento: estado y energía públicos, sin métodos de transición."
```

## 2. Diseño esperado

El servicio depende solo de dos contratos, `Charger` y `TariffPolicy`. Agregar un cargador o una tarifa es crear una clase, sin tocar el servicio.

```mermaid
classDiagram
    direction LR

    class ChargingService {
        -Map~String,Vehicle~ vehicles
        -Map~String,Charger~ chargers
        -Map~String,ChargingSession~ sessions
        +startSession(vehicleId, chargerId, TariffPolicy tariff) ChargingSession
        +finishSession(sessionId, minutes) ChargingSession
    }

    class Charger {
        <<abstract>>
        -String id
        -ConnectorType connector
        -BigDecimal maxPowerKw
        -OperationalStatus status
        -boolean occupied
        +isCompatibleWith(Vehicle v) boolean
        +effectivePowerKw(Vehicle v) BigDecimal
        +limitEnergy(energy, Battery b) BigDecimal
        +isAvailable() boolean
        +occupy()
        +release()
    }

    class ACCharger {
        +effectivePowerKw(Vehicle v) BigDecimal
    }
    class DCCharger {
        +effectivePowerKw(Vehicle v) BigDecimal
    }
    class WirelessCharger {
        +effectivePowerKw(Vehicle v) BigDecimal
    }

    class TariffPolicy {
        <<interface>>
        +calculateCost(BigDecimal energyKWh) BigDecimal
    }
    class FlatTariff
    class NightTariff
    class TieredTariff

    class Vehicle {
        -String id
        -Battery battery
        -Set~ConnectorType~ connectors
        -BigDecimal maxChargingPowerKw
        +freeCapacityKWh() BigDecimal
    }

    class Battery {
        -BigDecimal capacityKWh
        -BigDecimal currentEnergyKWh
        +Battery(capacity, current) valida 0 ≤ current ≤ capacity
        +charge(BigDecimal energy)
        +freeCapacityKWh() BigDecimal
    }

    class ChargingSession {
        -String id
        -Vehicle vehicle
        -Charger charger
        -TariffPolicy tariff
        -SessionStatus status
        -BigDecimal energyDeliveredKWh
        -BigDecimal cost
        +finish(minutes)
        +status() SessionStatus
    }

    Charger <|-- ACCharger
    Charger <|-- DCCharger
    Charger <|-- WirelessCharger
    TariffPolicy <|.. FlatTariff
    TariffPolicy <|.. NightTariff
    TariffPolicy <|.. TieredTariff

    ChargingService --> Charger : solo el contrato
    ChargingService o-- Vehicle
    ChargingService o-- ChargingSession
    ChargingSession --> Charger
    ChargingSession --> TariffPolicy : delega el costo
    ChargingSession --> Vehicle
    Vehicle *-- Battery

    note for Charger "Abstracción y herencia: lógica común (límite de energía, ocupar, liberar) en un solo lugar; cada hijo solo redefine lo propio."
    note for TariffPolicy "Polimorfismo: cada tarifa calcula su costo; un tipo de tarifa desconocido no compila."
    note for Battery "Encapsulamiento: campos privados; charge() rechaza energía fuera de rango."
```

## 3. Qué cambia entre los dos diagramas

| Pilar | Versión rota | Diseño esperado |
|---|---|---|
| Abstracción (EXP-01) | `ChargingService` guarda `Object` y pregunta el tipo con `instanceof` | `ChargingService` depende solo de `Charger` |
| Encapsulamiento (EXP-02) | `Battery` y `ChargingSession` con campos públicos | Campos privados; `Battery.charge()` y `ChargingSession.finish()` custodian el estado |
| Herencia (EXP-03A y 03B) | `DCCharger extends ACCharger`; `WirelessCharger` es una copia | Los tres cargadores extienden un `Charger` abstracto con la lógica común |
| Polimorfismo (EXP-04) | La tarifa es un `String` y `costOf` usa `if` | `TariffPolicy` con una clase por tarifa; la sesión delega `calculateCost` |
