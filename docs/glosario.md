# EV Charge — Glosario

**Versión:** 2.0 · Términos ordenados por área. Dentro de cada área, por orden de aparición lógico.

Las definiciones del dominio eléctrico están **simplificadas para la POC**; la nota "en la POC" indica cómo se usa cada término en el proyecto.

---

## 1. Dominio: carga de vehículos eléctricos

| Término | Definición | En la POC |
|---|---|---|
| **EV** (*Electric Vehicle*) | Vehículo eléctrico que almacena energía en una batería. | Entidad `Vehicle`. |
| **Estación de carga** | Lugar con uno o más cargadores. | No se modela como entidad; es el contexto del sistema. |
| **Cargador** (*EVSE*) | Equipo que suministra energía eléctrica al vehículo. | Abstracción `Charger`. |
| **Carga AC** (corriente alterna) | El cargador entrega corriente alterna y el **cargador interno del vehículo** (*on-board charger*) la convierte a continua. Es más lenta; típicamente de 3,7 a 22 kW. Usual en hogar y lugares de estacionamiento. | `ACCharger`, conector `TYPE2`. |
| **Carga DC** (corriente continua) | El cargador convierte la corriente y entrega **continua directamente a la batería**, sin pasar por el conversor del vehículo. Es rápida; típicamente de 50 a 350 kW. | `DCCharger`, conector `CCS2`. |
| **Carga inalámbrica** (inductiva) | Transferencia de energía por inducción electromagnética, sin cable. Potencias bajas a medias. | `WirelessCharger`, conector `INDUCTIVE`. Se usa como **variante de extensión** en los experimentos. |
| **Conector** | Interfaz física (o inductiva) entre cargador y vehículo. | `enum ConnectorType`. |
| **Type 2** (Mennekes) | Conector estándar para carga AC, muy usado en Europa. | `TYPE2`. |
| **CCS2** (*Combined Charging System*) | Conector que combina el Type 2 con dos pines DC adicionales; permite carga AC y DC. | `CCS2`. Simplificación: en la POC se trata como conector DC. |
| **Compatibilidad** | Condición de que el conector del cargador esté entre los admitidos por el vehículo. | RN-01. Se decide **solo por conector**. |
| **Disponibilidad** | El cargador está operativo y no tiene una sesión activa. | No es *reserva*; las reservas están excluidas. |
| **Estado operativo** | Si el cargador funciona (`IN_SERVICE`) o está fuera de servicio (`OUT_OF_SERVICE`). | RN-03. |
| **Ocupado / libre** | Indica si el cargador atiende una sesión activa. | Invariante INV-05, INV-08. |

## 2. Magnitudes y cálculos

| Término | Definición | En la POC |
|---|---|---|
| **kW** (kilovatio) | Unidad de **potencia**: ritmo al que se entrega energía. | `maxPowerKw`, `maxChargingPowerKw`. |
| **kWh** (kilovatio-hora) | Unidad de **energía**: potencia sostenida durante una hora. 1 kW durante 1 h = 1 kWh. | `capacityKWh`, `energyDeliveredKWh`. |
| **Capacidad de batería** | Energía total que la batería puede almacenar. | `Battery.capacityKWh`; debe ser > 0 (RN-04). |
| **Energía actual** | Energía almacenada en un momento dado. | `Battery.currentEnergyKWh`; entre 0 y la capacidad (INV-01). |
| **Espacio libre** | `capacidad − energía actual`. | Límite de la energía suministrable (RN-09). |
| **Potencia máxima del vehículo** | Mayor potencia que el vehículo acepta. | RN-06. |
| **Potencia máxima del cargador** | Mayor potencia que el cargador entrega. | RN-06. |
| **Potencia efectiva** | Potencia real de la sesión: `min(P vehículo, P cargador)`. | RN-07. |
| **Energía suministrada** | Energía entregada durante un intervalo: `potencia efectiva × horas`, limitada por el espacio libre. | RN-08, RN-09. |
| **Intervalo de simulación** | Tiempo simulado de carga, ingresado como dato en minutos. | No se usa `Thread.sleep`. |
| **Tarifa** | Precio de la energía, en UM por kWh. | `TariffPolicy`. |
| **UM** | Unidad monetaria genérica de la POC. | No representa moneda real. |
| **Costo** | Importe de una sesión: energía × tarifa. | RN-11. |
| **Tarifa plana** (`FlatTariff`) | Mismo precio por kWh siempre. | Ej.: 0,25 UM/kWh. |
| **Tarifa nocturna** (`NightTariff`) | Precio reducido en una franja horaria. | Variante para el experimento de extensión. |
| **Tarifa por tramos** (`TieredTariff`) | El precio cambia según la cantidad de kWh consumida. | Ej.: 0,25 hasta 5 kWh, 0,35 después. |
| **Tarifa congelada** | Política de tarifa fijada al iniciar la sesión, que no cambia aunque la tarifa general cambie después. | RN-18. |
| **`BigDecimal`** | Tipo de Java para decimales exactos; evita errores de precisión binaria de `double`. | RNF-05. |
| **`RoundingMode.HALF_UP`** | Redondeo "al más cercano; el .5 sube". | Energía: 3 decimales; costo: 2. |

## 3. Sesión de carga

| Término | Definición | En la POC |
|---|---|---|
| **Sesión de carga** | Operación que asocia un vehículo y un cargador durante un periodo de carga. | `ChargingSession`. |
| **`CHARGING`** | Sesión activa que recibe energía. | Estado inicial al crear la sesión. |
| **`COMPLETED`** | Sesión finalizada, por el operador o por batería llena. | Terminal. |
| **`CANCELLED`** | Sesión interrumpida antes de completarse. | Terminal; se cobra la energía entregada (RN-16). |
| **Estado terminal** | Estado del que no hay transición posible. | RN-14, INV-07. |
| **Transición** | Cambio permitido de un estado a otro. | Sección 8 de `RF.md`. |
| **Reservar el cargador** | Marcarlo como ocupado. | Ocurre al crear la sesión. |
| **Liberar el cargador** | Marcarlo como libre. | Al finalizar o cancelar (RN-15). |
| **Historial** | Sesiones registradas durante la ejecución. | Solo en memoria. |

---

## 4. Programación orientada a objetos

| Término | Definición | En la POC |
|---|---|---|
| **POO** | Paradigma que organiza el programa en objetos que combinan datos y comportamiento. | Paradigma elegido (POC A). |
| **Clase / objeto** | Plantilla / instancia concreta de esa plantilla. | `Battery` / una batería de 60 kWh. |
| **Pilar de la POO** | Cada uno de los cuatro principios fundamentales: abstracción, encapsulamiento, herencia, polimorfismo. | Los cuatro se violan a propósito. |
| **Abstracción** | Exponer **qué** hace un objeto mediante un contrato, ocultando **cómo** lo hace. | `Charger` oculta las diferencias AC/DC/inalámbrico. Violación: EXP-01. |
| **Encapsulamiento** | Ocultar el estado interno y permitir cambiarlo solo mediante operaciones que validan. | `Battery` sin setters. Violación: EXP-02. |
| **Herencia** | Que una clase reutilice y especialice a otra, modelando una relación real "es-un". | Violación: EXP-03. |
| **Polimorfismo** | Que distintos objetos respondan al mismo mensaje con comportamientos propios. | `TariffPolicy.calculateCost`. Violación: EXP-04. |
| **Interfaz** | Contrato de métodos sin implementación. | `TariffPolicy`, `StationFacade`. |
| **Clase abstracta** | Clase que no se instancia y puede aportar comportamiento común. | Posible forma de `Charger`. |
| **Implementación concreta** | Clase que cumple un contrato. | `ACCharger`, `FlatTariff`. |
| **Composición** | Construir un objeto a partir de otros ("tiene-un") en lugar de heredar. | `Vehicle` tiene `Battery`. |
| **Relación "es-un"** | Prueba de herencia: ¿el hijo puede usarse en todo lugar donde se usa el padre? | `DCCharger` no "es un" `ACCharger`. |
| **Invariante** | Condición que debe cumplirse **siempre** durante la vida de un objeto, no solo al validar una entrada. | INV-01…INV-10. |
| **Guardián (de un invariante)** | Clase responsable de que el invariante nunca se rompa. | `Battery` guarda INV-01. |
| **Objeto de valor** | Objeto definido por su valor, no por su identidad, generalmente inmutable. | `Battery` (o una medida de energía). |
| **Entidad** | Objeto con identidad propia que persiste en el tiempo. | `Vehicle`, `Charger`, `ChargingSession`. |
| **Estrategia** (*Strategy*) | Patrón: encapsular algoritmos intercambiables tras una interfaz. | `TariffPolicy`. |
| **`instanceof`** | Operador que pregunta el tipo concreto de un objeto. | Síntoma de la violación de abstracción. |
| **Setter** | Método que asigna directamente un atributo. | Los setters sin validación violan el encapsulamiento. |
| **Copy-paste** | Duplicar código en lugar de compartirlo. | EXP-03B. |
| **Fachada** (*Facade*) | Objeto que ofrece una interfaz simple sobre un subsistema. | `StationFacade`. |

## 5. Principios de diseño

| Término | Definición | En la POC |
|---|---|---|
| **SOLID** | Cinco principios de diseño orientado a objetos. | Referencia de calidad. |
| **SRP** (*Single Responsibility*) | Una clase debe tener una sola razón para cambiar. | Clases cohesionadas (RNF). |
| **OCP** (*Open/Closed*) | Abierto a extensión, cerrado a modificación: se agregan variantes sin tocar consumidores. | Agregar `WirelessCharger` sin modificar `ChargingService`. |
| **LSP** (*Liskov Substitution*) | Un subtipo debe poder usarse donde se espera su tipo base sin romper el comportamiento esperado. | Se viola en EXP-03A. |
| **ISP** (*Interface Segregation*) | Interfaces pequeñas y específicas. | `Charger` no obliga a métodos que no todos usan. |
| **DIP** (*Dependency Inversion*) | Los módulos de alto nivel dependen de abstracciones, no de clases concretas. | `ChargingService` depende de `Charger` y `TariffPolicy`. |
| **Cohesión** | Grado en que los elementos de una clase pertenecen juntos. | RNF-12. |
| **Acoplamiento** | Grado de dependencia entre clases. | Alto en las versiones rotas. |
| **Sobre-ingeniería** | Agregar capas o abstracciones sin necesidad. | Se evita (repositorios, capas vacías). |

---

## 6. Experimentación y calidad

| Término | Definición | En la POC |
|---|---|---|
| **POC** (*Proof of Concept*) | Prueba de concepto: construcción mínima para demostrar una idea. | El proyecto completo. |
| **Versión correcta** (`correct`) | Implementación que aplica bien los 4 pilares; línea base. | Referencia de comparación. |
| **Versión rota** (`broken`) | Copia de la correcta con **un** pilar violado. | `exp1`…`exp4`. |
| **EXP-0X** | Experimento de violación de un pilar. | `EXPERIMENTOS.md`. |
| **ESC-0X** | Escenario determinista que dispara el fallo de un experimento. | Datos fijos. |
| **Fallo ruidoso** | Falla que lanza una excepción o error visible. | Fácil de detectar. |
| **Fallo silencioso** | Falla que no lanza error pero produce datos incorrectos. | El más peligroso en producción. |
| **Aislamiento del defecto** | Que la versión rota difiera de la correcta únicamente en el defecto del pilar. | REST-14, RNF-01. |
| **Diff mínimo** | Diferencia de código mínima entre versiones. | Se verifica con `git diff`. |
| **Matriz regla × versión** | Tabla que indica qué reglas cumple o incumple cada versión. | `TRAZABILIDAD.md`. |
| **Esfuerzo de extensión** | Archivos y líneas a modificar para agregar una variante. | Experimento transversal. |
| **Trazabilidad** | Vínculo entre requisito, clase y prueba. | `TRAZABILIDAD.md`. |
| **Prueba unitaria** | Prueba automática de una unidad pequeña de código. | JUnit 5. |
| **Prueba parametrizada** | Misma prueba ejecutada con distintos datos o implementaciones. | `@ParameterizedTest` sobre las 5 versiones. |
| **Prueba positiva / negativa** | Verifica que lo válido funcione / que lo inválido se rechace. | RNF-04. |
| **Caso límite** | Valor en el borde de lo permitido. | Capacidad cero, batería llena, tiempo ≤ 0. |
| **Determinismo** | Mismo resultado en cada ejecución. | RNF-03. |
| **Definición de terminado (DoD)** | Lista de condiciones para dar el trabajo por concluido. | Sección 10 de `RNF.md`. |
| **Monolito modular** | Una sola aplicación organizada en módulos internos. | Un módulo Maven con paquetes. |
| **CLI** | Interfaz de línea de comandos. | Mínima o `Demo`. |

---

## 7. Identificadores de los documentos

| Prefijo | Significa | Documento |
|---|---|---|
| **RF-** | Requisito funcional | `RF.md` |
| **RF-X** | Requisito funcional de experimentación | `RF.md` |
| **RN-** | Regla de negocio | `RF.md` |
| **INV-** | Invariante del dominio | `RF.md` |
| **CA-** | Criterio de aceptación | `RF.md` |
| **RNF-** | Requisito no funcional | `RNF.md` |
| **REST-** | Restricción | `RNF.md` |
| **ENT-** | Entregable | `RNF.md` |
| **EXP-** | Experimento | `EXPERIMENTOS.md` |
| **ESC-** | Escenario | `EXPERIMENTOS.md` |

## 8. Términos fuera de alcance (para evitar confusiones)

| Término | Definición | Por qué está fuera |
|---|---|---|
| **OCPP** | *Open Charge Point Protocol*: protocolo de comunicación entre cargadores y sistemas de gestión. | No hay hardware real (REST-08). |
| **ISO 15118** | Estándar de comunicación vehículo–cargador (*Plug & Charge*). | Fuera de alcance. |
| **RFID** | Tarjeta de identificación para autorizar carga. | Sin usuarios ni autenticación. |
| **Tarifa dinámica** | Precio variable según demanda u horario en tiempo real. | Solo tarifas fijas por política. |
| **Curva de carga** | Variación de la potencia según el nivel de batería. | Potencia constante por intervalo. |
| **Reserva** | Apartar un cargador para una fecha y hora futuras. | Excluida (REST-11). |