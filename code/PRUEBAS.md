# Guía de pruebas — EV Charge (versión rota)

## 1. Requisitos

- JDK 21 o superior
- Maven
- Postman (para la prueba manual) o Node.js (para correr todo desde la terminal)

## 2. Levantar la API

Desde la carpeta `code`:

```powershell
mvn clean package
java -jar target/ev-charge-broken-1.0.0.jar
```

La API queda en `http://localhost:8080`. Para usar otro puerto: `java -jar target/ev-charge-broken-1.0.0.jar 9090`.
Deja esa terminal abierta mientras pruebas.

## 3. Correr todas las pruebas desde un solo archivo

Todas las pruebas ya están en un único archivo: `postman/EV-Charge-pilares.postman_collection.json`.
Ese archivo trae 7 requests en orden: una por cada violación más la preparación mínima.

### Opción A: Postman

1. **Import** de `postman/EV-Charge-pilares.postman_collection.json` y `postman/EV-Charge-local.postman_environment.json`.
2. Elige el entorno local (arriba a la derecha). Si cambiaste el puerto, edita `baseUrl`.
3. Abre la colección y usa **Run collection**.

### Opción B: terminal con Newman (sin abrir Postman)

Newman es el ejecutor de colecciones de Postman por línea de comandos. Con la API levantada, en otra terminal dentro de `code`:

```powershell
npx newman run postman/EV-Charge-pilares.postman_collection.json -e postman/EV-Charge-local.postman_environment.json
```

Al terminar muestra una tabla con cuántos tests pasaron y cuáles fallaron.

### Cómo leer los resultados

La colección tiene 7 llamadas: 3 de preparación y una por violación (la 6 confirma tres a la vez). Un test **DAÑO** en verde significa que el daño se confirmó; su nombre dice qué se esperaba. Si algún día se corrige la violación, ese test se pone en rojo. Se puede ejecutar muchas veces sin reiniciar, porque registrar de nuevo reemplaza los datos.

| # | Llamada | Pilar | Daño que se confirma |
|---|---|---|---|
| 1-3 | Registrar vehículo V1 (TYPE2 e INDUCTIVE, 100 kW, 20/60 kWh), cargador DC1 (CCS2) y cargador inalámbrico W1 (7 kW) | — | Preparación |
| 4 | `GET /chargers/DC1/compatibility/V1` | Herencia (EXP-03A) | El DC acepta un vehículo sin CCS2 porque hereda la lógica de conector de AC |
| 5 | Iniciar sesión V1 en W1 con tarifa `TIERED` | — | Preparación |
| 6 | Finalizar la sesión (30 min) | Abstracción (EXP-01) | Usa los 100 kW del vehículo e ignora el límite de 7 kW: 50 kWh en vez de 3,5 |
| 6 | (misma llamada) | Herencia por copia (EXP-03B) | Entrega 50 kWh con solo 40 kWh libres en la batería |
| 6 | (misma llamada) | Polimorfismo (EXP-04) | La tarifa `TIERED` cobra 0,00 sin error |
| 7 | `PUT /vehicles/V1/battery` con capacidad -5 | Encapsulamiento (EXP-02) | La batería acepta una capacidad negativa |

## 4. Prueba manual paso a paso (Postman)

En cada request: **Body → raw → JSON**.

1. Reiniciar el estado: `POST http://localhost:8080/reset` (sin body)

2. Registrar el vehículo (acepta 100 kW, tiene 10 de 60 kWh): `POST http://localhost:8080/vehicles`

   ```json
   {"id":"V1","brand":"Kia","model":"EV6","capacityKWh":60,"currentEnergyKWh":10,"connectors":["CCS2"],"maxChargingPowerKw":100}
   ```

3. Registrar el cargador DC de 150 kW: `POST http://localhost:8080/chargers`

   ```json
   {"type":"DC","id":"DC1","connector":"CCS2","maxPowerKw":150,"status":"EN_SERVICIO"}
   ```

4. Iniciar la sesión con tarifa TIERED: `POST http://localhost:8080/sessions`

   ```json
   {"vehicleId":"V1","chargerId":"DC1","tariff":"TIERED"}
   ```

   Respuesta: `"id":"S-1"`, `"status":"CARGANDO"`.

5. Finalizar la sesión tras 30 minutos: `POST http://localhost:8080/sessions/S-1/finish`

   ```json
   {"minutes":30}
   ```

   Respuesta esperada: `"energyDeliveredKWh":11.000` y `"cost":0.00`.

   - **EXP-03A (herencia):** lo correcto serían 50 kWh (100 kW × 0,5 h). Da 11 porque `DCCharger` hereda el tope de 22 kW de `ACCharger`.
   - **EXP-04 (polimorfismo):** `TIERED` cobra 0,00 sin error. Con `"tariff":"FLAT"` cobraría 0,25 USD/kWh.

### Extras

| Request | Body | Qué muestra |
|---|---|---|
| `POST /chargers/DC1/charge-using-ac` | — | Error: el DC hereda una operación que no le corresponde (EXP-03A) |
| `PUT /vehicles/V1/battery` | `{"capacityKWh":-5}` | Acepta capacidad negativa (EXP-02) |
| `PUT /sessions/S-1` | `{"status":"CARGANDO"}` | Reactiva una sesión finalizada (EXP-02) |
| `POST /sessions/S-1/finish` (repetido) | `{"minutes":30}` | 409, RN-13: este control sí funciona |

## 5. Endpoints

| Método | Ruta | Qué hace |
|---|---|---|
| POST | `/reset` | Borra todo el estado |
| POST | `/vehicles` | Registra un vehículo (RF-01) |
| GET | `/vehicles/{id}` | Consulta un vehículo |
| PUT | `/vehicles/{id}/battery` | Sobrescribe la batería sin validar (EXP-02) |
| POST | `/chargers` | Registra un cargador `AC`, `DC` o `WIRELESS` (RF-02) |
| GET | `/chargers/{id}` | Consulta un cargador |
| GET | `/chargers/{cid}/compatibility/{vid}` | Compatibilidad de conector (RF-03) |
| POST | `/chargers/{id}/charge-using-ac` | Operación heredada que falla en DC (EXP-03A) |
| POST | `/sessions` | Inicia una sesión (RF-04) |
| POST | `/sessions/{id}/finish` | Finaliza, calcula energía y costo (RF-05, RF-06) |
| GET | `/sessions/{id}` | Consulta una sesión |
| PUT | `/sessions/{id}` | Sobrescribe la sesión sin validar (EXP-02) |

Errores: `{"error": "mensaje", "rule": "RN-xx"}` con 400, 404, 409 o 422.
