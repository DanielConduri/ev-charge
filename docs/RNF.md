# Notif POC · Requisitos no funcionales

| ID | Requisito | Cómo se comprueba |
|---|---|---|
| RNF-01 | **Reproducible:** se compila y ejecuta con Java 11 o superior y un solo comando | `mvn -q compile exec:java` o `javac` y `java` (ver `README.md`) |
| RNF-02 | **Sin dependencias externas:** solo la biblioteca estándar de Java | `pom.xml` sin dependencias |
| RNF-03 | **Salida estable:** cada ejecución imprime el mismo resultado | Se ejecuta dos veces y se compara |
| RNF-04 | **Violaciones visibles:** cada violación está marcada con `// VIOLACIÓN` y dice el pilar y la regla que rompe | Búsqueda de `VIOLACIÓN` en `src/` |
| RNF-05 | **Código fácil de leer:** nombres en español, una clase por archivo y sin lógica ajena a los pilares | Revisión de código |
| RNF-06 | **Documentación alineada:** reglas, experimentos y trazabilidad usan los mismos identificadores (R1 a R5, EXP-01 a EXP-04) | Revisión cruzada de `docs/` |
| RNF-07 | **Resultado claro:** `Main` muestra `OK` o `ROTA` por cada regla | Salida de `Main` |
| RNF-08 | **Verificable:** pruebas automáticas que confirman cada daño y controles que confirman las reglas que sí se cumplen | `java -cp out poc.Pruebas` termina con 11 pruebas en verde |

## Lista de verificación

- [x] RNF-01: la POC compila y corre con `javac` en Java 11 o superior.
- [x] RNF-02: no hay dependencias.
- [x] RNF-04: las violaciones están marcadas en `Usuario`, `Notificacion`, `Email`, `ServicioNotificaciones`, `Sms` y `CalculadoraCostos`.
- [x] RNF-07: `Main` imprime `[OK]` o `[ROTA]` por regla.
- [x] RNF-08: 11 pruebas pasan (6 de daño y 5 de control).
