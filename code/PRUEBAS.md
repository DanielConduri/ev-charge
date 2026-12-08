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
Ese archivo trae las requests en orden y los tests que confirman cada daño.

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

- Carpetas **EXP-01 a EXP-04**: un test en verde significa que **el daño se confirmó**. El nombre del test dice qué regla se rompe.
- Tests **CONTROL** y carpeta **01**: reglas que **sí** se cumplen.
- Cada carpeta empieza con `POST /reset`, así que puedes repetirla cuantas veces quieras.

| Carpeta | Pilar | Daño que se confirma |
|---|---|---|
| 01 | — | RF-01 a RF-06 y reglas que sí funcionan |
| 02 EXP-01 | Abstracción | El cargador inalámbrico entrega de más y queda ocupado para siempre |
| 03 EXP-02 | Encapsulamiento | Batería con 9999 kWh, capacidad negativa, sesión finalizada que se reactiva |
| 04 EXP-03A | Herencia | El cargador DC acepta un vehículo TYPE2 y carga a 22 kW en vez de 100 kW |
| 05 EXP-03B | Herencia (copia) | El inalámbrico supera la capacidad de la batería |
| 06 EXP-04 | Polimorfismo | La tarifa `TIERED` o `night` cobra 0,00 sin error |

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
