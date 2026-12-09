# EV Charge — versión rota (código)

API HTTP mínima, en Java 21 sin frameworks, que **viola a propósito los 4 pilares de la POO**. Cada violación está marcada en el código con un comentario `// VIOLACIÓN EXP-0X`. Los datos viven solo en memoria.

| Pilar | Violación | Dónde |
|---|---|---|
| Abstracción (EXP-01) | No hay contrato `Cargador`; el servicio usa `instanceof`, guarda los cargadores como `Object` y un tipo nuevo cae en un `else` | `ServicioDeCarga` |
| Encapsulamiento (EXP-02) | Campos públicos y sin validación | `Bateria`, `SesionDeCarga` |
| Herencia (EXP-03A) | `CargadorRapido extends CargadorLento` sin relación "es-un" | `CargadorRapido` |
| Herencia (EXP-03B) | `CargadorInalambrico` es copia de `CargadorLento` y conserva un bug ya corregido | `CargadorInalambrico` |
| Polimorfismo (EXP-04) | El costo se decide con `if` sobre un texto | `ServicioDeCarga.calcularCosto` |

## Cómo ejecutarla

Requiere JDK 21 y Maven.

```bash
mvn clean package
java -jar target/ev-charge-broken-1.0.0.jar        # puerto 8080
java -jar target/ev-charge-broken-1.0.0.jar 9090   # otro puerto
```

Sin Maven también sirve `javac -d out src/main/java/evcharge/*.java` y `java -cp out evcharge.Main`.

## Endpoints

| Método | Ruta | Requisito |
|---|---|---|
| POST | `/vehicles` | RF-01 |
| POST | `/chargers` | RF-02 (`type`: `AC`, `DC` o `WIRELESS`) |
| GET | `/chargers/{chargerId}/compatibility/{vehicleId}` | RF-03 |
| POST | `/sessions` | RF-04 (`tariff`: texto, por ejemplo `FLAT` o `NIGHT`) |
| POST | `/sessions/{id}/finish` | RF-05 y RF-06 (cuerpo: `{"minutes": 30}`) |
| PUT | `/vehicles/{id}/battery` | Punto de prueba de EXP-02 |
| PUT | `/sessions/{id}` | Punto de prueba de EXP-02 |
| POST | `/chargers/{id}/charge-using-ac` | Punto de prueba de EXP-03A |

Errores: `{"error": "mensaje", "rule": "RN-xx"}` con 404, 409, 422 o 400.

## Pruebas con Postman

Ver `postman/README.md`.
