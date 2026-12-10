# notif-poc — Trazabilidad

**Versión:** 4.0

Leyenda: ✅ la regla se cumple · ❌ la regla se incumple. Comprobado con la salida de `poc.Main`.

## 1. Matriz de la versión rota

| Regla / Invariante | ¿Se cumple en la versión rota? | Pilar(es) que la rompen | Evidencia en `Main` |
|---|---|---|---|
| RN-01 Solo suscritos | ❌ | Abstracción | `[ROTA] WhatsApp a desuscrita` (Email a desuscrita: `[OK]`) |
| RN-02 Cuota mensual | ❌ | Encapsulamiento | `[ROTA] Entregas con cuota=1 (enviados=2)` |
| RN-03 No reenviar entregada | ❌ | Encapsulamiento | `[ROTA] La misma notificacion se entrego una sola vez` |
| RN-04 Límite de SMS | ❌ | Herencia | `[ROTA] SMS de 300 caracteres rechazado` |
| RN-05 Costo de campaña | ❌ | Polimorfismo | `[ROTA] Total de campana correcto` (esperado 0,22, obtenido 0,06) |
| INV-01 Cuota respetada | ❌ | Encapsulamiento | Igual que RN-02 |
| INV-02 Entregada es final | ❌ | Encapsulamiento | Igual que RN-03 |
| INV-03 Entregada a suscrito | ❌ | Abstracción | Igual que RN-01 |
| INV-04 Mensaje dentro del límite | ❌ | Herencia | Igual que RN-04 |
| INV-05 Costo coherente | ❌ | Polimorfismo | Igual que RN-05 |

Cada pilar aparece al menos una vez en la tercera columna y cada regla falla por un solo pilar, así que las violaciones no se mezclan (REST-06). Las reglas que se cumplen en algún canal (RN-01 con Email) sirven de control: la regla está bien escrita, pero la violación la deja sin efecto en otro camino.

## 2. Requisito → clase → verificación

| Requisito | Reglas | Clase responsable | Verificación en `Main` |
|---|---|---|---|
| RF-01 Registrar usuario | RN-02 | `Usuario` | Todos los escenarios crean su usuario (`new Usuario(nombre, cuota)`) |
| RF-02 Cancelar suscripción | RN-01 | `Usuario` | `abstraccion()`: `ana.suscrito = false` |
| RF-03 Crear notificación | RN-03 | `Notificacion` | Todos los escenarios (`new Notificacion(destinatario, mensaje)`) |
| RF-04 Enviar notificación | RN-01 a RN-04 | `ServicioNotificaciones`, `Email`, `Sms`, `Push`, `WhatsApp` | `abstraccion()`, `encapsulamiento()`, `herencia()` |
| RF-05 Calcular costo de campaña | RN-05 | `CalculadoraCostos` | `polimorfismo()` |

## 3. Violación → escenario que la confirma

| Violación | Marca en el código | Reglas rotas | Escenario |
|---|---|---|---|
| EXP-01 Abstracción | `ServicioNotificaciones.enviar` | RN-01, INV-03 | ESC-01 · `Main.abstraccion()` |
| EXP-02 Encapsulamiento | `Usuario`, `Notificacion` | RN-02, RN-03, INV-01, INV-02 | ESC-02 · `Main.encapsulamiento()` |
| EXP-03 Herencia | `Sms` | RN-04, INV-04 | ESC-03 · `Main.herencia()` |
| EXP-04 Polimorfismo | `CalculadoraCostos.costo` | RN-05, INV-05 | ESC-04 · `Main.polimorfismo()` |

## 4. Criterio de aceptación → escenario

| Criterio | Escenario | Resultado en la versión rota |
|---|---|---|
| CA-01 Rechazar envío a desuscrito | ESC-01 | Email `[OK]`, WhatsApp `[ROTA]` |
| CA-02 Una entrega con cuota 1 | ESC-02 | `[ROTA]` |
| CA-03 Rechazar SMS de 300 caracteres | ESC-03 | `[ROTA]` |
| CA-04 Campaña de 0,22 USD | ESC-04 | `[ROTA]` |
