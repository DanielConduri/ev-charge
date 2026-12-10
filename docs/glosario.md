# notif-poc — Glosario

**Versión:** 4.0 · Las definiciones de canales están simplificadas para la POC.

## 1. Dominio: notificaciones

| Término | Definición | En la POC |
|---|---|---|
| **Usuario** | Persona que recibe notificaciones | `Usuario` |
| **Suscripción** | Permiso del usuario para recibir notificaciones; si la cancela, no se le envía nada | `Usuario.suscrito`, RN-01 |
| **Cuota mensual** | Número máximo de envíos que un usuario puede recibir | `Usuario.cuotaMensual`, RN-02 |
| **Envíos usados** | Envíos entregados que ya consumieron cuota | `Usuario.usadas` |
| **Notificación** | Mensaje dirigido a un usuario | `Notificacion` |
| **Canal** | Medio por el que se envía una notificación | Email, SMS, Push, WhatsApp |
| **Email** | Correo electrónico; 0,01 USD, hasta 10.000 caracteres | `Email` |
| **SMS** | Mensaje de texto al móvil; 0,05 USD, hasta 160 caracteres | `Sms`, RN-04 |
| **Push** | Aviso en la aplicación del usuario; sin costo | `Push` |
| **WhatsApp** | Mensaje por WhatsApp; 0,08 USD. Canal agregado al final para los experimentos | `WhatsApp` |
| **Límite de caracteres** | Largo máximo del mensaje en un canal | `limiteCaracteres()` |
| **Reintento** | Contador de envíos rechazados de una notificación | `Notificacion.reintentos` |
| **Campaña** | Conjunto de envíos cuyo costo se suma | `CalculadoraCostos.totalCampana`, RN-05 |
| **USD** | Dólar estadounidense, moneda de la POC | REST-07 |

## 2. Estados de la notificación

| Término | Definición | En la POC |
|---|---|---|
| **`PENDIENTE`** | Creada y aún no enviada | Estado inicial |
| **`ENTREGADA`** | Enviada con éxito | Estado terminal (RN-03) |
| **`FALLIDA`** | El envío fue rechazado por una regla | Suma un reintento |
| **`ENVIADA`** | Declarado en el código, sin uso | Decisión 4 de `RF.md` |

## 3. Programación orientada a objetos

| Término | Definición | En la POC |
|---|---|---|
| **Pilar de la POO** | Abstracción, encapsulamiento, herencia, polimorfismo | Los cuatro se violan a propósito |
| **Abstracción** | Mostrar qué hace un objeto con un contrato y ocultar cómo | `Canal`. Violación: EXP-01 |
| **Encapsulamiento** | Ocultar el estado y cambiarlo solo con operaciones que validan | `Usuario`, `Notificacion`. Violación: EXP-02 |
| **Herencia** | Reutilizar y especializar una clase con una relación real "es-un" | Violación: EXP-03 (`Sms extends Email`) |
| **Polimorfismo** | Distintos objetos responden al mismo mensaje a su manera | `Canal.costo()`. Violación: EXP-04 |
| **Interfaz / clase abstracta** | Contrato sin implementación / clase que no se instancia y aporta lo común | `Canal`, `CanalBase` (diseño esperado) |
| **Sobrescritura (`@Override`)** | Un subtipo redefine un método heredado | `Sms.limiteCaracteres()`, sin efecto en EXP-03 |
| **Composición** | Un objeto "tiene" otros | `Notificacion` tiene un `Usuario` destinatario |
| **Invariante** | Condición que se cumple siempre | INV-01 a INV-05 |
| **`instanceof`** | Pregunta el tipo concreto de un objeto | Síntoma de EXP-01 |
| **Conversión forzada (cast)** | Tratar un `Object` como un tipo concreto | `(WhatsApp) canal` en EXP-01 |

## 4. Principios de diseño

| Término | Definición |
|---|---|
| **SOLID** | Cinco principios de diseño orientado a objetos |
| **SRP** | Una clase, una razón para cambiar |
| **OCP** | Abierto a extensión, cerrado a modificación (se viola en EXP-01 y EXP-04) |
| **LSP** | Un subtipo se usa donde se espera su tipo base sin romper nada (se viola en EXP-03) |
| **ISP** | Interfaces pequeñas y específicas |
| **DIP** | Depender de abstracciones, no de clases concretas (se viola en EXP-01) |
| **Cohesión / acoplamiento** | Qué tan unida está una clase / qué tanto depende de otras |

## 5. Experimentación

| Término | Definición | En la POC |
|---|---|---|
| **POC** | Prueba de concepto | El proyecto completo |
| **Versión rota** | Única versión implementada, que viola los 4 pilares a propósito | Paquete `poc` |
| **Diseño esperado** | Cómo debería diseñarse el sistema aplicando bien los 4 pilares | Modelo conceptual de `RF.md` |
| **EXP / ESC** | Experimento / escenario con datos fijos | `experimentos.md`, métodos de `Main` |
| **Fallo ruidoso / silencioso** | Lanza error / da datos incorrectos sin avisar | Los cuatro fallos son silenciosos |
| **Verificación** | Comparación del resultado con la regla esperada | `Main.verificar`, imprime `[OK]` o `[ROTA]` |
| **Marca de violación** | Comentario que señala dónde está cada violación en el código | `// VIOLACIÓN (abstracción)` |
| **Esfuerzo de extensión** | Archivos a tocar para agregar una variante | Experimentos, sección 8 |
| **Hallazgo colateral** | Defecto presente en el código pero no ejercitado por `Main` | Experimentos, sección 9 |

## 6. Identificadores

| Prefijo | Significa | Documento |
|---|---|---|
| EP- | Épica | `RF.md` |
| RF- / RN- / INV- / CA- | Requisito funcional / regla de negocio / invariante / criterio de aceptación | `RF.md` |
| R1 a R5 | Alias de RN-01 a RN-05 usados en el código y el README | `RF.md`, sección 6 |
| RNF- / REST- | Requisito no funcional / restricción | `RNF.md` |
| EXP- / ESC- | Experimento / escenario | `experimentos.md` |

## 7. Fuera de alcance

Envío real por proveedores (SMTP, operadoras, Firebase, API de WhatsApp), plantillas de mensaje, programación de envíos, reinicio mensual de la cuota, confirmaciones de lectura, preferencias de canal por usuario, API HTTP y base de datos.
