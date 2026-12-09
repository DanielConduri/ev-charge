# EV Charge — Requisitos funcionales, reglas e invariantes

**Proyecto:** EV Charge — POC "Romper los pilares a propósito" (POO)
**Versión:** 3.0 · **Plataforma:** Java 21 · Maven · Postman

---

## 1. Épica EP-01 — Contexto de la POC

### 1.1 Contexto

Esta es la segunda mini POC de la formación: construir una aplicación pequeña que **viole intencionalmente los pilares de un paradigma de programación** para observar qué falla, cuándo falla y por qué. Se eligió la **POC A, Programación Orientada a Objetos**, cuyos pilares son abstracción, encapsulamiento, herencia y polimorfismo.

Para poder violar los cuatro pilares hace falta un dominio con variantes, estado que cambia y cálculos. Se eligió la **carga de vehículos eléctricos**: una estación tiene cargadores de distintos tipos (AC, DC e inalámbrico), los vehículos tienen una batería que se llena con el tiempo y cada sesión de carga se cobra con una tarifa.

### 1.2 Historia de usuario

**Como** estudiante de ingeniería de software, **quiero** construir un sistema que administra vehículos, cargadores y sesiones de carga, y romper a propósito cada pilar de la POO, **para** demostrar con pruebas qué regla de negocio se incumple en cada violación y entender por qué el diseño esperado la previene.

### 1.3 Objetivos

1. Modelar un dominio con reglas de negocio que protejan el estado (batería, sesión, cargador).
2. Construir **una versión rota** que viole los **cuatro pilares de la POO** (abstracción, encapsulamiento, herencia y polimorfismo).
3. Reproducir el fallo de cada pilar con un escenario de datos fijos y una request de Postman cuyo test **DAÑO** confirma la regla rota y nombra el valor que daría el diseño esperado.
4. Distinguir los fallos **ruidosos** (lanzan error) de los **silenciosos** (dan datos incorrectos sin avisar).

### 1.4 Qué se construye

| Pieza | Descripción |
|---|---|
| Versión rota | Una sola versión que viola los cuatro pilares con cinco violaciones marcadas: EXP-01 abstracción, EXP-02 encapsulamiento, EXP-03A y EXP-03B herencia, EXP-04 polimorfismo |
| Escenarios | ESC-01 a ESC-04 con datos fijos |
| Pruebas | Colección de Postman (`code/postman`): 7 requests con tests **DAÑO** que confirman las violaciones (un test DAÑO en verde significa que el daño se reprodujo); los controles de las reglas que se cumplen quedaron en la colección larga del historial de git |
| Documentación | Experimentos, trazabilidad y conclusiones por pilar |

### 1.5 Criterios de éxito de la épica

- La versión rota incumple, por cada pilar violado, al menos una regla de negocio, demostrado por un test DAÑO de Postman.
- Existe al menos un fallo silencioso documentado.
- Se puede explicar, para cada pilar, qué se rompió, por qué y cómo lo evita el diseño esperado.

### 1.6 Qué no es esta POC

No es una estación de carga completa. El dominio es el medio y los experimentos son el resultado, así que todo requisito existe para darle reglas al dominio o para poder ejecutar los experimentos.

### 1.7 Cumplimiento del enunciado

| Exigencia del enunciado | Cómo se cumple |
|---|---|
| Entidades con variantes o tipos | Cargadores AC, DC e inalámbrico; tarifas plana, nocturna y por tramos |
| Estado que cambia con el tiempo | Energía de la batería, estado de la sesión, ocupación del cargador |
| Cálculos de datos | Potencia efectiva, energía suministrada, costo |
| Al menos 3 reglas de negocio | 16 reglas (sección 6) |
| Violar los 4 pilares | Experimentos EXP-01 a EXP-04 |
| Mostrar el fallo de cada violación | Escenarios ESC-01 a ESC-04 con la regla rota |

## 2. Alcance

**Incluido:** dominio en memoria (vehículos, baterías, cargadores, sesiones, tarifas), una versión rota que viola los 4 pilares, escenarios reproducibles, una API HTTP mínima y una colección de Postman (`code/postman`) que confirma los daños.

**Excluido:** pantalla web o móvil, base de datos, hardware real, pagos, usuarios y autenticación, concurrencia, reservas por fecha y hora, cancelación de sesiones, historial de sesiones.

> "Disponible" significa que el cargador no tiene una sesión activa. No es una reserva futura.

## 3. Actores

| Actor | Responsabilidad |
|---|---|
| Operador | Registra vehículos y cargadores, inicia y finaliza sesiones |
| Sistema EV Charge | Valida las operaciones, calcula energía y costo |

## 4. Requisitos funcionales

| ID | Nombre | Requisito |
|---|---|---|
| RF-01 | Registrar vehículo | El operador registra un vehículo con id, marca, modelo, batería (capacidad y energía actual), conectores aceptados y potencia máxima de carga. |
| RF-02 | Registrar cargador | El operador registra un cargador (AC, DC o inalámbrico) con id, conector, potencia máxima y estado (`EN_SERVICIO` o `FUERA_DE_SERVICIO`). |
| RF-03 | Consultar compatibilidad | El sistema indica si un vehículo y un cargador son compatibles según el tipo de conector. |
| RF-04 | Iniciar sesión de carga | El operador asocia un vehículo con un cargador y elige una tarifa. La sesión queda en `CARGANDO` y el cargador queda ocupado. |
| RF-05 | Finalizar sesión de carga | El operador finaliza la sesión indicando los minutos cargados. El sistema calcula la energía entregada y el costo, la sesión pasa a `FINALIZADA` y el cargador queda libre. |
| RF-06 | Bloquear sesión finalizada | Una sesión `FINALIZADA` no vuelve a recibir energía ni se puede finalizar otra vez. |

### 4.1 Criterios de aceptación de RF-04

Se rechaza el inicio de sesión si:
- el cargador está ocupado (RN-02);
- el cargador está fuera de servicio (RN-03);
- el conector del cargador no es compatible con el vehículo (RN-01);
- la batería del vehículo ya está llena (RN-16);
- el vehículo o el cargador no existen (RN-15).

### 4.2 Estados de la sesión

```text
 (iniciar) ──> CARGANDO ──finalizar──> FINALIZADA
```

Desde `FINALIZADA` no hay más transiciones.

## 5. Modelo conceptual (diseño esperado)

Es el diseño que aplica bien los 4 pilares. No se implementa como versión aparte: la versión rota se aparta de él en cuatro puntos concretos (ver `experimentos.md`).

| Concepto | Tipo | Responsabilidad | Pilar que lo pone a prueba |
|---|---|---|---|
| `Bateria` | Objeto de valor | Guarda capacidad y energía; protege sus límites | Encapsulamiento |
| `Vehiculo` | Entidad | Identidad, batería, conectores, potencia máxima | — |
| `Cargador` | Abstracción | Contrato: conector, potencia, disponibilidad, potencia efectiva | Abstracción |
| `CargadorLento`, `CargadorRapido`, `CargadorInalambrico` | Implementaciones | Variantes de cargador | Herencia |
| `PoliticaDeTarifa` | Interfaz (estrategia) | Calcula el costo de una energía | Polimorfismo |
| `TarifaPlana`, `TarifaNocturna`, `TarifaPorTramos` | Implementaciones | Variantes de tarifa | Polimorfismo |
| `SesionDeCarga` | Entidad | Ciclo de vida, energía entregada, costo | Encapsulamiento |
| `ServicioDeCarga` | Servicio | Coordina inicio y fin de la sesión | Abstracción |

El diagrama de clases de la versión rota y del diseño esperado está en `diagrama-clases.md`.

Conectores (`TYPE2`, `CCS2`, `INDUCTIVE`) y estados se modelan con `enum`. Excepción deliberada: la versión rota usa texto en la violación de polimorfismo (EXP-04).

## 6. Reglas de negocio

| ID | Nombre | Regla | Pilar que la expone |
|---|---|---|---|
| RN-01 | Conector compatible | Solo se inicia una sesión si el conector del cargador es compatible con el vehículo | Herencia |
| RN-02 | Un cargador, una sesión | Un cargador atiende como máximo una sesión activa | Encapsulamiento / Abstracción |
| RN-03 | Cargador operativo y libre | El cargador debe estar en servicio y sin sesión activa para iniciar | Encapsulamiento |
| RN-04 | Capacidad no negativa | La capacidad de la batería es mayor o igual a cero | Encapsulamiento |
| RN-05 | Energía dentro de límites | La energía almacenada está entre 0 y la capacidad | Encapsulamiento |
| RN-06 | Potencia efectiva | Potencia efectiva = el menor entre la potencia del vehículo y la del cargador | Abstracción / Herencia |
| RN-07 | Energía del intervalo | Energía = potencia efectiva (kW) × tiempo (h) | — |
| RN-08 | Límite por espacio libre | La energía entregada no supera el espacio libre de la batería | Herencia (copia) |
| RN-09 | Energía de sesión válida | La energía acumulada de la sesión nunca es negativa | Encapsulamiento |
| RN-10 | Costo de la sesión | Costo = energía (kWh) × tarifa (USD por kWh) | Polimorfismo |
| RN-11 | Tarifa no negativa | La tarifa es cero o positiva | Polimorfismo |
| RN-12 | Carga solo si está cargando | Una sesión solo recibe energía en estado `CARGANDO` | Encapsulamiento |
| RN-13 | Sesión finalizada es final | `FINALIZADA` es un estado terminal | Encapsulamiento |
| RN-14 | Liberar cargador | Finalizar la sesión libera el cargador | Abstracción / Encapsulamiento |
| RN-15 | Referencias existentes | Una sesión no puede usar un vehículo o cargador inexistente | — |
| RN-16 | Batería con espacio | No se inicia una sesión si la batería del vehículo ya está llena | — |

### 6.1 Fórmulas

```
Potencia efectiva = min(potencia del vehículo, potencia del cargador)
Energía del intervalo = potencia efectiva × (minutos / 60)
Energía entregada = min(energía del intervalo, capacidad − energía actual)
Costo = tarifa.calcularCosto(energía entregada)
```

**Ejemplo de referencia:** batería de 60 kWh con 10 kWh; vehículo de 7,4 kW; cargador AC de 11 kW; 30 minutos; tarifa plana de 0,25 USD/kWh → potencia efectiva 7,4 kW → energía 3,7 kWh → costo 0,93 USD (0,925 redondeado).

## 7. Invariantes

Condiciones que se cumplen **siempre**. Cada una tiene una clase guardiana.

| ID | Nombre | Invariante | Guardián | Regla |
|---|---|---|---|---|
| INV-01 | Batería en rango | `0 ≤ energía actual ≤ capacidad` | `Bateria` | RN-05 |
| INV-02 | Capacidad válida | `capacidad ≥ 0` | `Bateria` | RN-04 |
| INV-03 | Energía de sesión válida | `energía entregada ≥ 0` | `SesionDeCarga` | RN-09 |
| INV-04 | Un cargador, una sesión | Un cargador no tiene más de una sesión `CARGANDO` | `Cargador` + `ServicioDeCarga` | RN-02 |
| INV-05 | Sesión activa, cargador ocupado | Una sesión `CARGANDO` tiene su cargador ocupado | `SesionDeCarga` | RN-02, RN-12 |
| INV-06 | Finalizada no se reactiva | Una sesión `FINALIZADA` no vuelve a `CARGANDO` | `SesionDeCarga` | RN-13 |
| INV-07 | Finalizada libera el cargador | Una sesión `FINALIZADA` tiene hora de fin y su cargador está libre | `SesionDeCarga` | RN-14 |
| INV-08 | Costo coherente | `costo ≥ 0` y corresponde a la energía entregada y la tarifa | `SesionDeCarga` | RN-10 |

## 8. Criterios de aceptación de la POC

- **CA-01:** Iniciar una sesión con un cargador ocupado, fuera de servicio, incompatible o con la batería llena es rechazado.
- **CA-02:** Con un vehículo de 7,4 kW, un cargador de 11 kW y 30 minutos desde 10 kWh de 60 kWh, la energía entregada es 3,7 kWh.
- **CA-03:** Con tarifa plana de 0,25 USD/kWh y 3,7 kWh, el costo es 0,93 USD.
- **CA-04:** Finalizar una sesión libera el cargador, y finalizarla de nuevo es rechazado.
- **CA-05:** Poner 9999 kWh en una batería de 60 kWh es rechazado y la batería no cambia.

## 9. Decisiones cerradas

| # | Decisión | Resolución |
|---|---|---|
| 1 | Conectores | `TYPE2`, `CCS2`, `INDUCTIVE` |
| 2 | Moneda | Dólares estadounidenses (USD) |
| 3 | Escala y redondeo | Energía: 3 decimales; costo: 2 decimales; `HALF_UP` |
| 4 | Cancelar sesiones | No existe; solo `CARGANDO` y `FINALIZADA` |
| 5 | Cuándo se ocupa el cargador | Al crear la sesión |
| 6 | Finalizar sin energía | Permitido; energía y costo = 0 |
