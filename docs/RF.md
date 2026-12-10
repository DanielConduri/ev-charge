# notif-poc — Requisitos funcionales, reglas e invariantes

**Proyecto:** notif-poc — Mini POC A "Romper los pilares a propósito" (POO)
**Versión:** 4.0 · **Plataforma:** Java 11+ · Maven · ejecución por consola

---

## 1. Épica EP-01 — Contexto de la POC

### 1.1 Contexto

Esta mini POC construye una aplicación pequeña que **viola intencionalmente los pilares de la Programación Orientada a Objetos** para observar qué falla, cuándo falla y por qué. Los pilares son abstracción, encapsulamiento, herencia y polimorfismo.

Para poder violar los cuatro pilares hace falta un dominio con variantes, estado que cambia y cálculos. Se eligió un **sistema de notificaciones**: un usuario tiene una suscripción y una cuota mensual de envíos, cada notificación pasa por estados, y se envía por distintos canales (Email, SMS, Push y WhatsApp), cada uno con su costo y su límite de caracteres.

### 1.2 Historia de usuario

**Como** estudiante de ingeniería de software, **quiero** construir un sistema que envía notificaciones por varios canales y romper a propósito cada pilar de la POO, **para** demostrar con un escenario ejecutable qué regla de negocio se incumple en cada violación y entender por qué el diseño esperado la previene.

### 1.3 Objetivos

1. Modelar un dominio con reglas de negocio que protejan el estado (suscripción, cuota, estado de la notificación).
2. Construir **una versión rota** que viole los **cuatro pilares de la POO**, una vez cada uno.
3. Reproducir el fallo de cada pilar con un escenario de datos fijos en `Main`, que imprime `[OK]` si la regla se cumple y `[ROTA]` si se incumple.
4. Distinguir los fallos **ruidosos** (lanzan error) de los **silenciosos** (dan datos incorrectos sin avisar).

### 1.4 Qué se construye

| Pieza | Descripción |
|---|---|
| Versión rota | Paquete `poc` con cuatro violaciones marcadas con `// VIOLACIÓN`: EXP-01 abstracción, EXP-02 encapsulamiento, EXP-03 herencia, EXP-04 polimorfismo |
| Escenarios | ESC-01 a ESC-04 con datos fijos, uno por método de `Main` |
| Verificación | `Main.verificar(...)` compara el resultado con la regla y lo marca `[OK]` o `[ROTA]` |
| Documentación | Experimentos, trazabilidad y conclusiones por pilar |

### 1.5 Criterios de éxito de la épica

- La versión rota incumple, por cada pilar violado, al menos una regla de negocio, y `Main` lo muestra con `[ROTA]`.
- Existe al menos un fallo silencioso documentado.
- Se puede explicar, para cada pilar, qué se rompió, por qué y cómo lo evita el diseño esperado.

### 1.6 Qué no es esta POC

No es un sistema de notificaciones real. No se envían correos, SMS ni mensajes: el envío se simula imprimiendo en consola. El dominio es el medio y los experimentos son el resultado.

### 1.7 Cumplimiento del enunciado

| Exigencia del enunciado | Cómo se cumple |
|---|---|
| Entidades con variantes o tipos | Canales Email, SMS, Push y WhatsApp |
| Estado que cambia con el tiempo | Estado de la notificación, envíos usados del usuario, suscripción, reintentos |
| Cálculos de datos | Costo por canal y total de una campaña |
| Al menos 3 reglas de negocio | 5 reglas (sección 6) |
| Violar los 4 pilares | Experimentos EXP-01 a EXP-04 |
| Mostrar el fallo de cada violación | Escenarios ESC-01 a ESC-04 con la regla rota |

## 2. Alcance

**Incluido:** dominio en memoria (usuarios, notificaciones, canales, costos), una versión rota que viola los 4 pilares y un programa de consola (`poc.Main`) que ejecuta los escenarios.

**Excluido:** envío real por proveedores externos, API HTTP, base de datos, pantalla web o móvil, autenticación, plantillas de mensaje, programación de envíos, reinicio mensual de la cuota, concurrencia.

## 3. Actores

| Actor | Responsabilidad |
|---|---|
| Operador | Registra usuarios, crea notificaciones, las envía por un canal y calcula el costo de una campaña |
| Sistema notif-poc | Valida el envío, actualiza estado y cuota, calcula costos |

## 4. Requisitos funcionales

| ID | Nombre | Requisito |
|---|---|---|
| RF-01 | Registrar usuario | El operador registra un usuario con nombre y cuota mensual de envíos. Empieza suscrito y con 0 envíos usados. |
| RF-02 | Cancelar suscripción | El operador marca a un usuario como desuscrito; desde entonces no recibe notificaciones. |
| RF-03 | Crear notificación | El operador crea una notificación con destinatario y mensaje. Empieza en `PENDIENTE` con 0 reintentos. |
| RF-04 | Enviar notificación | El operador envía una notificación por un canal (Email, SMS, Push o WhatsApp). Si pasa las validaciones queda `ENTREGADA` y suma un envío usado al usuario; si no, queda `FALLIDA` y suma un reintento. |
| RF-05 | Calcular costo de campaña | El sistema calcula el total de una campaña como la suma del costo de cada canal usado. |

### 4.1 Criterios de aceptación de RF-04

Se rechaza el envío si:
- el usuario canceló la suscripción (RN-01);
- el usuario ya agotó su cuota mensual (RN-02);
- la notificación ya fue entregada (RN-03);
- el mensaje supera el límite de caracteres del canal: 160 en SMS (RN-04), 10.000 en Email.

### 4.2 Estados de la notificación

```text
                 ┌──(envío válido)──> ENTREGADA
 PENDIENTE ──────┤
                 └──(rechazo)───────> FALLIDA
```

Desde `ENTREGADA` no hay más transiciones. `ENVIADA` está declarado en el código pero ninguna operación lo usa (decisión 4).

## 5. Modelo conceptual (diseño esperado)

Es el diseño que aplica bien los 4 pilares. No se implementa como versión aparte: la versión rota se aparta de él en cuatro puntos concretos (ver `experimentos.md`).

| Concepto | Tipo | Responsabilidad | Pilar que lo pone a prueba |
|---|---|---|---|
| `Usuario` | Entidad | Nombre, suscripción y cuota; protege que no se supere la cuota | Encapsulamiento |
| `Notificacion` | Entidad | Destinatario, mensaje, estado y reintentos; controla sus transiciones | Encapsulamiento |
| `Canal` | Abstracción | Contrato: `enviar(notificacion)`, `costo()`, `limiteCaracteres()` | Abstracción |
| `CanalBase` | Clase abstracta | Aplica una sola vez las reglas comunes (RN-01 a RN-03) y el límite propio de cada canal | Herencia |
| `Email`, `Sms`, `Push`, `WhatsApp` | Implementaciones | Variantes de canal; cada una declara su costo y su límite | Herencia / Polimorfismo |
| `ServicioNotificaciones` | Servicio | Envía a través del contrato `Canal`, sin conocer tipos concretos | Abstracción |
| `CalculadoraCostos` | Servicio | Suma `canal.costo()` de cada envío | Polimorfismo |

En el diseño esperado los estados se modelan con un `enum` y los canales de una campaña como objetos `Canal`, no como texto.

### 5.1 Canales

| Canal | Costo (USD) | Límite de caracteres |
|---|---|---|
| Email | 0,01 | 10.000 |
| SMS | 0,05 | 160 |
| Push | 0,00 | sin límite |
| WhatsApp | 0,08 | sin límite |

## 6. Reglas de negocio

| ID | Alias en el código | Nombre | Regla | Pilar que la expone |
|---|---|---|---|---|
| RN-01 | R1 | Solo suscritos | No se envía a un usuario que canceló la suscripción | Abstracción |
| RN-02 | R2 | Cuota mensual | Un usuario no recibe más envíos que su cuota mensual | Encapsulamiento |
| RN-03 | R3 | No reenviar entregada | Una notificación `ENTREGADA` no se vuelve a enviar | Encapsulamiento |
| RN-04 | R4 | Límite de SMS | Un SMS tiene como máximo 160 caracteres | Herencia |
| RN-05 | R5 | Costo de campaña | El total de una campaña es la suma del costo de cada canal usado | Polimorfismo |

### 6.1 Fórmula

```
Total de campaña = Σ costo(canal) para cada envío de la campaña
```

**Ejemplo de referencia:** campaña con EMAIL, SMS, WHATSAPP y WHATSAPP → 0,01 + 0,05 + 0,08 + 0,08 = **0,22 USD**.

## 7. Invariantes

Condiciones que se cumplen **siempre**. Cada una tiene una clase guardiana en el diseño esperado.

| ID | Nombre | Invariante | Guardián | Regla |
|---|---|---|---|---|
| INV-01 | Cuota respetada | `0 ≤ usadas ≤ cuotaMensual` | `Usuario` | RN-02 |
| INV-02 | Entregada es final | Una notificación `ENTREGADA` no vuelve a `PENDIENTE` | `Notificacion` | RN-03 |
| INV-03 | Entregada a suscrito | Toda notificación `ENTREGADA` tenía un destinatario suscrito al enviarse | `CanalBase` | RN-01 |
| INV-04 | Mensaje dentro del límite | Toda notificación `ENTREGADA` cumple el límite de caracteres de su canal | `CanalBase` + cada canal | RN-04 |
| INV-05 | Costo coherente | El total de una campaña es `≥ 0` y coincide con la suma de los costos de sus canales | `CalculadoraCostos` + `Canal` | RN-05 |

## 8. Criterios de aceptación de la POC

- **CA-01:** Enviar por Email o por WhatsApp a un usuario desuscrito es rechazado.
- **CA-02:** Con cuota 1, una misma notificación se entrega como máximo una vez, aunque se intente reenviar.
- **CA-03:** Un SMS de 300 caracteres es rechazado.
- **CA-04:** La campaña EMAIL, SMS, WHATSAPP, WHATSAPP cuesta 0,22 USD.

## 9. Decisiones cerradas

| # | Decisión | Resolución |
|---|---|---|
| 1 | Canales | Email, SMS, Push, WhatsApp |
| 2 | Moneda | Dólares estadounidenses (USD) |
| 3 | Envío real | No existe; el envío se simula imprimiendo en consola |
| 4 | Estado `ENVIADA` | Declarado pero sin uso; una notificación pasa directo de `PENDIENTE` a `ENTREGADA` o `FALLIDA` |
| 5 | Reinicio de la cuota | Fuera de alcance; la cuota no se reinicia durante la ejecución |
| 6 | Verificación | Por consola con `[OK]` / `[ROTA]`; no hay framework de pruebas |
