# Notif POC · Conclusiones

## 1. Qué aprendimos

| Pilar | Qué pasó al romperlo | Lección |
|---|---|---|
| Abstracción (EXP-01) | Sin un concepto `Canal`, el servicio tuvo que conocer cada clase con `instanceof`. WhatsApp no tenía rama y se envió a una usuaria desuscrita (R1). | Cuando no hay una abstracción común, las reglas se copian en cada rama y la que falta no protege nada. |
| Encapsulamiento (EXP-02) | Con `estado` y `usadas` públicos, bastaron dos asignaciones para entregar dos veces la misma notificación con cuota 1 (R2 y R3). Y sin mala intención, `Email.fallar` pasó una notificación entregada a FALLIDA (INV-02). | Una regla que depende de que cada llamador "se porte bien" no es una regla. El objeto debe proteger su propio estado. |
| Herencia (EXP-03) | `Sms extends Email` respetó su límite de 160, pero heredó el pie de baja que todo email agrega: un SMS válido de 120 caracteres salió con 165 (R4). Además, `instanceof Email` en el servicio también atrapa a `Sms`. | Heredar solo para reutilizar código trae comportamiento que no corresponde. Un SMS no "es un" Email. |
| Polimorfismo (EXP-04) | El costo se decidió con `if` sobre un texto; faltaba `"WHATSAPP"` y la campaña costó 0.06 en vez de 0.22 (R5). | Si cada objeto no responde por sí mismo, cada tipo nuevo obliga a editar código ajeno y el olvido sale caro. |

### Hallazgos comunes

- **Los cuatro fallos son silenciosos.** Nada lanza una excepción: el programa termina "bien" con resultados incorrectos. Por eso `Main` y `Pruebas` comparan contra lo esperado.
- **Las violaciones se contagian.** Al escribir las pruebas apareció un fallo que no buscábamos: Push tampoco respeta la cuota (R2), porque su rama del servicio solo copió la regla R1. La falta de abstracción provocó un segundo daño.
- **El daño aparece al crecer, no al principio.** Con Email solo, todo funcionaba. Los fallos surgieron al añadir SMS, Push y WhatsApp, que es justo cuando el diseño debe sostenerse.

## 2. Esfuerzo de agregar un canal nuevo

Ejemplo: agregar **Telegram** (costo 0.02 USD, máximo 4.096 caracteres).

| Paso | Versión rota | Diseño esperado |
|---|---|---|
| Crear la clase del canal | `Telegram.java` con su propio método de envío | `Telegram implements Canal` |
| Validar suscripción, cuota y estado (R1 a R3) | Copiar las reglas en una rama nueva de `ServicioNotificaciones.enviar` | Nada: el servicio ya las aplica a cualquier `Canal` |
| Validar el límite de caracteres | Escribirlo en la rama nueva | Devolver 4096 en `limiteCaracteres()` |
| Agregar el costo (R5) | Añadir un `if` con `"TELEGRAM"` en `CalculadoraCostos` | Devolver 0.02 en `costo()` |
| Archivos que se tocan | 3 (clase nueva, servicio y calculadora) | 1 (solo la clase nueva) |
| Qué pasa si se olvida un paso | Se envía sin validar o cuesta 0, sin avisar | El compilador exige implementar los métodos de `Canal` |

**Conclusión:** en la versión rota, agregar un canal obliga a tocar código que ya funcionaba y cada olvido rompe una regla en silencio. Con los pilares bien aplicados, el canal nuevo trae su propio comportamiento y las reglas viven en un solo lugar.

## 3. Cómo se comprobó

- `Main` ejecuta los cuatro experimentos y marca cada regla como `OK` o `ROTA`.
- `Pruebas.java` ejecuta 11 pruebas (6 de daño y 5 de control) y termina con código 1 si alguna falla. Ver `trazabilidad.md`, sección 4.
