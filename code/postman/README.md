# Pruebas de Postman — daños a los pilares

## Cómo usarlas

1. Arranca la API (`java -jar target/ev-charge-broken-1.0.0.jar`, ver `../README.md`).
2. En Postman, **Import** y elige los dos archivos de esta carpeta:
   - `EV-Charge-pilares.postman_collection.json`
   - `EV-Charge-local.postman_environment.json` (selecciónalo como entorno; si usas otro puerto, cambia `baseUrl`).
3. Abre la colección, **Run collection** (Collection Runner) y ejecútala en orden.

## Cómo leer los resultados

- Carpetas **EXP-01 a EXP-04**: un test en **verde** significa que el **daño se confirmó**. El nombre del test dice qué regla se rompe y qué se esperaba (por ejemplo "DAÑO RN-10: cobra 0.00 USD sin avisar (esperado 0.93)"). Si algún día se corrige la violación, ese test se pone en rojo.
- Los tests que empiezan con **CONTROL** y toda la carpeta **01** verifican reglas que **sí se cumplen** en la versión rota.
- Cada carpeta empieza con `POST /reset`, así que se puede ejecutar completa muchas veces.

## Qué demuestra cada carpeta

| Carpeta | Pilar | Daño que se confirma |
|---|---|---|
| 02 EXP-01 (ESC-01) | Abstracción | Cargador inalámbrico de 7 kW entrega 3,7 kWh en vez de 3,5 y queda ocupado para siempre |
| 03 EXP-02 (ESC-02) | Encapsulamiento | Batería con 9999 kWh, capacidad negativa, sesión finalizada que se reactiva y vuelve a cobrar, energía negativa |
| 04 EXP-03A (ESC-03A) | Herencia | DC acepta un vehículo TYPE2, carga a 22 kW en vez de 100 kW y hereda una operación que lanza error |
| 05 EXP-03B (ESC-03B) | Herencia (copia) | El inalámbrico supera la capacidad de la batería; el AC sí la respeta |
| 06 EXP-04 (ESC-04) | Polimorfismo | Tarifa `TIERED` o `night` cobra 0,00 USD sin ningún error |
