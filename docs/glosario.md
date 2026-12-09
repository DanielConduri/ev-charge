# EV Charge — Glosario

**Versión:** 3.0 · Las definiciones eléctricas están simplificadas para la POC.

## 1. Dominio: carga de vehículos eléctricos

| Término | Definición | En la POC |
|---|---|---|
| **EV** | Vehículo eléctrico con batería | `Vehiculo` |
| **Cargador** | Equipo que entrega energía al vehículo | `Cargador` |
| **Carga AC** | El cargador entrega corriente alterna y el vehículo la convierte. Más lenta, de 3,7 a 22 kW | `CargadorLento`, conector `TYPE2` |
| **Carga DC** | El cargador entrega corriente continua directo a la batería. Rápida, de 50 a 350 kW | `CargadorRapido`, conector `CCS2` |
| **Carga inalámbrica** | Transferencia por inducción, sin cable | `CargadorInalambrico`, conector `INDUCTIVE`; variante para los experimentos |
| **Conector** | Interfaz entre cargador y vehículo | `enum TipoConector` |
| **Compatibilidad** | El conector del cargador está entre los que acepta el vehículo | RN-01 |
| **Disponibilidad** | El cargador funciona y no tiene sesión activa | RN-03 |
| **Estado del cargador** | `EN_SERVICIO` o `FUERA_DE_SERVICIO` | RF-02 |

## 2. Magnitudes y cálculos

| Término | Definición | En la POC |
|---|---|---|
| **kW** | Potencia: ritmo de entrega de energía | `potenciaMaximaKw` |
| **kWh** | Energía: 1 kW durante 1 hora | `capacityKWh`, `energyDeliveredKWh` |
| **Capacidad de batería** | Energía total que cabe; mayor o igual a 0 | RN-04 |
| **Espacio libre** | Capacidad menos energía actual | RN-08 |
| **Potencia efectiva** | El menor entre la potencia del vehículo y la del cargador | RN-06 |
| **Energía entregada** | Potencia efectiva × horas, limitada por el espacio libre | RN-07, RN-08 |
| **Tarifa** | Precio de la energía en USD por kWh | `PoliticaDeTarifa` |
| **USD** | Dólar estadounidense, moneda de la POC | REST-07 |
| **Tarifa plana / nocturna / por tramos** | Mismo precio siempre / precio reducido en una franja / precio que cambia según los kWh | `TarifaPlana`, `TarifaNocturna`, `TarifaPorTramos` |
| **Costo** | Energía × tarifa | RN-10 |
| **`BigDecimal`** | Tipo de Java para decimales exactos | RNF-01 |
| **`HALF_UP`** | Redondeo al más cercano; la mitad sube | Energía 3 decimales, costo 2 |

## 3. Sesión de carga

| Término | Definición | En la POC |
|---|---|---|
| **Sesión de carga** | Periodo en que un vehículo se carga en un cargador | `SesionDeCarga` |
| **`CARGANDO`** | Sesión activa | Estado inicial |
| **`FINALIZADA`** | Sesión terminada | Estado terminal (RN-13) |
| **Ocupar / liberar el cargador** | Marcarlo en uso / libre | Al iniciar / al finalizar |

## 4. Programación orientada a objetos

| Término | Definición | En la POC |
|---|---|---|
| **Pilar de la POO** | Abstracción, encapsulamiento, herencia, polimorfismo | Los cuatro se violan a propósito |
| **Abstracción** | Mostrar qué hace un objeto con un contrato y ocultar cómo | `Cargador`. Violación: EXP-01 |
| **Encapsulamiento** | Ocultar el estado y cambiarlo solo con operaciones que validan | `Bateria` sin setters. Violación: EXP-02 |
| **Herencia** | Reutilizar y especializar una clase con una relación real "es-un" | Violación: EXP-03 |
| **Polimorfismo** | Distintos objetos responden al mismo mensaje a su manera | `PoliticaDeTarifa.calcularCosto`. Violación: EXP-04 |
| **Interfaz / clase abstracta** | Contrato sin implementación / clase que no se instancia y aporta lo común | `PoliticaDeTarifa`, `Cargador` |
| **Composición** | Un objeto "tiene" otros | `Vehiculo` tiene `Bateria` |
| **Invariante** | Condición que se cumple siempre | INV-01 a INV-08 |
| **Estrategia (Strategy)** | Algoritmos intercambiables tras una interfaz | `PoliticaDeTarifa` |
| **`instanceof`** | Pregunta el tipo concreto de un objeto | Síntoma de EXP-01 |

## 5. Principios de diseño

| Término | Definición |
|---|---|
| **SOLID** | Cinco principios de diseño orientado a objetos |
| **SRP** | Una clase, una razón para cambiar |
| **OCP** | Abierto a extensión, cerrado a modificación |
| **LSP** | Un subtipo se usa donde se espera su tipo base sin romper nada (se viola en EXP-03A) |
| **ISP** | Interfaces pequeñas y específicas |
| **DIP** | Depender de abstracciones, no de clases concretas |
| **Cohesión / acoplamiento** | Qué tan unida está una clase / qué tanto depende de otras |

## 6. Experimentación y pruebas

| Término | Definición | En la POC |
|---|---|---|
| **POC** | Prueba de concepto | El proyecto completo |
| **Versión rota** | Única versión implementada, que viola los 4 pilares a propósito | Código de `code/` (`ev-charge-broken`) |
| **Diseño esperado** | Cómo debería diseñarse el sistema aplicando bien los 4 pilares | Modelo conceptual de `RF.md` |
| **EXP / ESC** | Experimento / escenario con datos fijos | `experimentos.md` |
| **Fallo ruidoso / silencioso** | Lanza error / da datos incorrectos sin avisar | RNF y experimentos |
| **Prueba de API** | Petición HTTP con verificaciones automáticas de la respuesta | Colección de Postman en `code/postman` |
| **Prueba positiva / negativa** | Lo válido funciona / lo inválido se rechaza | Controles y rechazos RN-xx de la colección larga (commit `544720d`) |
| **Test DAÑO / CONTROL** | DAÑO en verde: el defecto se reprodujo. CONTROL en verde: la regla se cumple | DAÑO en la colección de 7; CONTROL en la colección larga |
| **Caso límite** | Valor en el borde de lo permitido | Capacidad 0, batería llena |
| **Marca de violación** | Comentario que señala dónde está cada violación en el código roto | `// VIOLACIÓN EXP-01` |
| **Esfuerzo de extensión** | Archivos y líneas a tocar para agregar una variante | Experimentos, sección 8 |

## 7. Identificadores

| Prefijo | Significa | Documento |
|---|---|---|
| EP- | Épica | `RF.md` |
| RF- / RN- / INV- / CA- | Requisito funcional / regla de negocio / invariante / criterio de aceptación | `RF.md` |
| RNF- / REST- | Requisito no funcional / restricción | `RNF.md` |
| EXP- / ESC- | Experimento / escenario | `experimentos.md` |

## 8. Fuera de alcance

Cancelar sesiones, historial, reservas por fecha y hora, pagos, usuarios, hardware real (OCPP, ISO 15118, RFID), tarifa dinámica, curva de carga.
