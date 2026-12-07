# EV Charge — versión rota (código)

API HTTP mínima, en Java 21 sin frameworks, que **viola a propósito los 4 pilares de la POO**. Cada violación está marcada en el código con un comentario `// VIOLACIÓN EXP-0X`. Los datos viven solo en memoria.

| Pilar | Violación | Dónde |
|---|---|---|
| Abstracción (EXP-01) | No hay contrato `Charger`; el servicio usa `instanceof`, guarda los cargadores como `Object` y un tipo nuevo cae en un `else` | `ChargingService` |
| Encapsulamiento (EXP-02) | Campos públicos y sin validación | `Battery`, `ChargingSession` |
| Herencia (EXP-03A) | `DCCharger extends ACCharger` sin relación "es-un" | `DCCharger` |
| Herencia (EXP-03B) | `WirelessCharger` es copia de `ACCharger` y conserva un bug ya corregido | `WirelessCharger` |
| Polimorfismo (EXP-04) | El costo se decide con `if` sobre un texto | `ChargingService.costOf` |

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
| POST | `/reset` | Reinicia el estado (para repetir pruebas) |
| POST | `/vehicles` | RF-01 |
| GET | `/vehicles/{id}` | Consulta |
| POST | `/chargers` | RF-02 (`type`: `AC`, `DC` o `WIRELESS`) |
| GET | `/chargers/{id}` | Consulta |
| GET | `/chargers/{chargerId}/compatibility/{vehicleId}` | RF-03 |
| POST | `/sessions` | RF-04 (`tariff`: texto, por ejemplo `FLAT` o `NIGHT`) |
| POST | `/sessions/{id}/finish` | RF-05 y RF-06 (cuerpo: `{"minutes": 30}`) |
| GET | `/sessions/{id}` | Consulta |
| PUT | `/vehicles/{id}/battery` | Punto de prueba de EXP-02 |
| PUT | `/sessions/{id}` | Punto de prueba de EXP-02 |
| POST | `/chargers/{id}/charge-using-ac` | Punto de prueba de EXP-03A |

Errores: `{"error": "mensaje", "rule": "RN-xx"}` con 404, 409, 422 o 400.

## Pruebas con Postman

Ver `postman/README.md`.
