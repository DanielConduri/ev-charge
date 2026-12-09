# EV Charge — Diagrama de clases

**Versión:** 3.0

Dos diagramas: la **versión rota** que está en `code/` y el **diseño esperado** de `RF.md` (sección 5), que no se implementa. Se escriben en Mermaid; GitHub, GitLab y VS Code (con una extensión de Mermaid) los muestran como imagen.

## 1. Versión rota

Las notas marcan dónde está cada violación.

```mermaid
classDiagram
    direction LR

    class ServicioDeCarga {
        -Map~String,Vehiculo~ vehiculos
        -Map~String,Object~ cargadores
        -Map~String,SesionDeCarga~ sesiones
        +registrarCargador(type, id, conector, potenciaMaximaKw, estado) Object
        +iniciarSesion(idVehiculo, idCargador, tarifa) SesionDeCarga
        +finalizarSesion(idSesion, minutos) SesionDeCarga
        +esCompatible(Object cargador, Vehiculo v) boolean
        -calcularCosto(String tarifa, energia) BigDecimal
        -estaOcupado(Object c) boolean
        -marcarOcupado(Object c, boolean value)
    }

    class CargadorLento {
        +String id
        +TipoConector conector
        +BigDecimal potenciaMaximaKw
        +EstadoOperativo estado
        +boolean ocupado
        +esCompatibleCon(Vehiculo v) boolean
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
        +limitarEnergia(energia, Bateria b) BigDecimal
        +cerrarRele()
        +cargarConCorrienteAlterna()
    }

    class CargadorRapido {
        +negociarConexion()
        +cargarConCorrienteAlterna() lanza UnsupportedOperationException
    }

    class CargadorInalambrico {
        +String id
        +TipoConector conector
        +BigDecimal potenciaMaximaKw
        +EstadoOperativo estado
        +boolean ocupado
        +esCompatibleCon(Vehiculo v) boolean
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
        +limitarEnergia(energia, Bateria b) BigDecimal
        +detenerInduccion()
    }

    class Vehiculo {
        +String id
        +Bateria bateria
        +List~TipoConector~ conectores
        +BigDecimal potenciaMaximaVehiculoKw
    }

    class Bateria {
        +BigDecimal capacidadKWh
        +BigDecimal energiaActualKWh
    }

    class SesionDeCarga {
        +String id
        +String idVehiculo
        +String idCargador
        +String tarifa
        +EstadoSesion estado
        +BigDecimal energiaEntregadaKWh
        +BigDecimal costo
    }

    CargadorLento <|-- CargadorRapido : EXP-03A herencia sin es-un
    ServicioDeCarga ..> CargadorLento : instanceof
    ServicioDeCarga ..> CargadorInalambrico : instanceof y cast
    ServicioDeCarga o-- Vehiculo
    ServicioDeCarga o-- SesionDeCarga
    Vehiculo *-- Bateria

    note for ServicioDeCarga "EXP-01 Abstracción: guarda cargadores como Object, usa instanceof y un else por defecto.<br>EXP-04 Polimorfismo: calcularCosto decide la tarifa con if sobre un texto."
    note for CargadorInalambrico "EXP-03B: copia de CargadorLento sin herencia; limitarEnergia conserva el bug (no limita)."
    note for Bateria "EXP-02 Encapsulamiento: campos públicos sin validación."
    note for SesionDeCarga "EXP-02 Encapsulamiento: estado y energía públicos, sin métodos de transición."
```

## 2. Diseño esperado

El servicio depende solo de dos contratos, `Cargador` y `PoliticaDeTarifa`. Agregar un cargador o una tarifa es crear una clase, sin tocar el servicio.

```mermaid
classDiagram
    direction LR

    class ServicioDeCarga {
        -Map~String,Vehiculo~ vehiculos
        -Map~String,Cargador~ cargadores
        -Map~String,SesionDeCarga~ sesiones
        +iniciarSesion(idVehiculo, idCargador, PoliticaDeTarifa tarifa) SesionDeCarga
        +finalizarSesion(idSesion, minutos) SesionDeCarga
    }

    class Cargador {
        <<abstract>>
        -String id
        -TipoConector conector
        -BigDecimal potenciaMaximaKw
        -EstadoOperativo estado
        -boolean ocupado
        +esCompatibleCon(Vehiculo v) boolean
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
        +limitarEnergia(energia, Bateria b) BigDecimal
        +estaDisponible() boolean
        +ocupar()
        +liberar()
    }

    class CargadorLento {
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
    }
    class CargadorRapido {
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
    }
    class CargadorInalambrico {
        +potenciaEfectivaKw(Vehiculo v) BigDecimal
    }

    class PoliticaDeTarifa {
        <<interface>>
        +calcularCosto(BigDecimal energiaKWh) BigDecimal
    }
    class TarifaPlana
    class TarifaNocturna
    class TarifaPorTramos

    class Vehiculo {
        -String id
        -Bateria bateria
        -Set~TipoConector~ conectores
        -BigDecimal potenciaMaximaVehiculoKw
        +capacidadLibreKWh() BigDecimal
    }

    class Bateria {
        -BigDecimal capacidadKWh
        -BigDecimal energiaActualKWh
        +Bateria(capacidad, actual) valida 0 ≤ actual ≤ capacidad
        +cargar(BigDecimal energia)
        +capacidadLibreKWh() BigDecimal
    }

    class SesionDeCarga {
        -String id
        -Vehiculo vehiculo
        -Cargador cargador
        -PoliticaDeTarifa tarifa
        -EstadoSesion estado
        -BigDecimal energiaEntregadaKWh
        -BigDecimal costo
        +finalizar(minutos)
        +estado() EstadoSesion
    }

    Cargador <|-- CargadorLento
    Cargador <|-- CargadorRapido
    Cargador <|-- CargadorInalambrico
    PoliticaDeTarifa <|.. TarifaPlana
    PoliticaDeTarifa <|.. TarifaNocturna
    PoliticaDeTarifa <|.. TarifaPorTramos

    ServicioDeCarga --> Cargador : solo el contrato
    ServicioDeCarga o-- Vehiculo
    ServicioDeCarga o-- SesionDeCarga
    SesionDeCarga --> Cargador
    SesionDeCarga --> PoliticaDeTarifa : delega el costo
    SesionDeCarga --> Vehiculo
    Vehiculo *-- Bateria

    note for Cargador "Abstracción y herencia: lógica común (límite de energía, ocupar, liberar) en un solo lugar; cada hijo solo redefine lo propio."
    note for PoliticaDeTarifa "Polimorfismo: cada tarifa calcula su costo; un tipo de tarifa desconocido no compila."
    note for Bateria "Encapsulamiento: campos privados; cargar() rechaza energía fuera de rango."
```

## 3. Qué cambia entre los dos diagramas

| Pilar | Versión rota | Diseño esperado |
|---|---|---|
| Abstracción (EXP-01) | `ServicioDeCarga` guarda `Object` y pregunta el tipo con `instanceof` | `ServicioDeCarga` depende solo de `Cargador` |
| Encapsulamiento (EXP-02) | `Bateria` y `SesionDeCarga` con campos públicos | Campos privados; `Bateria.cargar()` y `SesionDeCarga.finalizar()` custodian el estado |
| Herencia (EXP-03A y 03B) | `CargadorRapido extends CargadorLento`; `CargadorInalambrico` es una copia | Los tres cargadores extienden un `Cargador` abstracto con la lógica común |
| Polimorfismo (EXP-04) | La tarifa es un `String` y `calcularCosto` usa `if` | `PoliticaDeTarifa` con una clase por tarifa; la sesión delega `calcularCosto` |
