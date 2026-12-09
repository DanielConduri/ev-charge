# Pruebas de Postman — daños a los pilares

## Cómo usarlas

1. Arranca la API (`java -jar target/ev-charge-broken-1.0.0.jar`, ver `../README.md`).
2. En Postman, **Import** y elige los dos archivos de esta carpeta:
   - `EV-Charge-pilares.postman_collection.json`
   - `EV-Charge-local.postman_environment.json` (selecciónalo como entorno; si usas otro puerto, cambia `baseUrl`).
3. Abre la colección, **Run collection** (Collection Runner) y ejecútala en orden.

## Cómo leer los resultados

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
