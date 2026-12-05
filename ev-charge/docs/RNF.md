# EV Charge — Requisitos no funcionales, restricciones y plan de calidad

**Proyecto:** EV Charge — POC "Romper los pilares a propósito" (POO)
**Versión:** 2.0
**Plataforma:** Java 21 · Maven · JUnit 5

---

## 1. Propósito

Definir los atributos de calidad, restricciones y la estrategia de verificación que permiten que los experimentos sean **objetivos, reproducibles y comparables**. La calidad que más importa aquí no es la de un producto comercial, sino la **calidad de la evidencia**.

---

## 2. Requisitos no funcionales

### 2.1 Calidad de la evidencia (prioridad máxima)

| ID | Requisito | Criterio de verificación |
|---|---|---|
| RNF-01 | **Aislamiento del defecto:** cada versión rota difiere de la correcta solo en el defecto de su pilar | `git diff correct/ broken/expN/` muestra únicamente el cambio del experimento |
| RNF-02 | **Mismas pruebas, todas las versiones:** las pruebas de reglas se ejecutan sin modificarse contra cada versión mediante `StationFacade` | Una suite parametrizada por versión; cero copias de pruebas |
| RNF-03 | **Determinismo:** los escenarios dan siempre el mismo resultado | Sin `Thread.sleep`, sin aleatoriedad, sin depender del reloj del sistema (el tiempo y el reloj son datos de entrada) |
| RNF-04 | **Trazabilidad:** cada RN e INV tiene al menos una prueba positiva y una negativa | `TRAZABILIDAD.md` sin filas vacías |
| RNF-05 | **Precisión decimal:** energía y costo usan `BigDecimal` con escala y `RoundingMode.HALF_UP` definidos (energía 3 decimales, costo 2) | Prueba del ejemplo 3,7 kWh → 0,93 UM |
| RNF-06 | **Reporte automático:** la matriz regla × versión se genera desde los resultados reales de las pruebas | Ejecutar `mvn verify` produce el reporte |
| RNF-07 | **Fallos clasificados:** cada fallo queda marcado como ruidoso o silencioso | Campo `tipoFallo` en cada escenario |

### 2.2 Calidad del diseño (solo de la versión correcta)

| ID | Requisito | Criterio de verificación |
|---|---|---|
| RNF-08 | Las entidades protegen sus invariantes; sin setters públicos que las violen | Revisión: `Battery` y `ChargingSession` sin setters |
| RNF-09 | El servicio de carga depende de abstracciones (`Charger`, `TariffPolicy`), no de tipos concretos | Cero `instanceof` ni `if` por tipo en `ChargingService` |
| RNF-10 | Agregar un cargador o tarifa no modifica consumidores existentes | Experimento transversal: 1 archivo nuevo, 0 modificados |
| RNF-11 | La herencia se usa solo con relación de sustitución real | Prueba LSP aplicada a cada subtipo de `Charger` |
| RNF-12 | La lógica de dominio no depende de la CLI | Los tests de dominio corren sin iniciar la CLI |

### 2.3 Operativos

| ID | Requisito | Criterio |
|---|---|---|
| RNF-13 | Compila y ejecuta con Java 21 | `mvn clean verify` correcto con JDK 21 |
| RNF-14 | Corre localmente sin internet ni servicios externos | Sin dependencias de red |
| RNF-15 | Los errores de negocio producen excepciones identificables y mensajes comprensibles | Excepciones propias (`ChargerBusyException`, etc.) |
| RNF-16 | Los datos viven solo en memoria durante la ejecución | Sin persistencia |
| RNF-17 | Nombres de código en inglés; documentación en español; convenciones estándar de Java | Revisión |

---

## 3. Restricciones

### 3.1 Tecnológicas

| ID | Restricción |
|---|---|
| REST-01 | Java 21 |
| REST-02 | Maven (un solo módulo; versiones separadas por paquetes) |
| REST-03 | JUnit 5 (incluye `@ParameterizedTest`) |
| REST-04 | CLI mínima o `Demo`; **no hay frontend** |
| REST-05 | Almacenamiento en memoria |
| REST-06 | Sin frameworks externos (Spring, etc.); solo JUnit |

### 3.2 De alcance

| ID | Restricción |
|---|---|
| REST-07 | Sin frontend web ni móvil: no aporta evidencia sobre los pilares |
| REST-08 | Sin hardware, OCPP, sensores |
| REST-09 | Sin pagos, facturación ni impuestos |
| REST-10 | Sin geolocalización, mapas ni comunicación entre estaciones |
| REST-11 | Sin concurrencia ni reservas por fecha y hora |
| REST-12 | Sin usuarios, autenticación ni permisos |
| REST-13 | Sin persistencia en archivos ni base de datos |

### 3.3 De diseño de los experimentos

| ID | Restricción |
|---|---|
| REST-14 | **Un defecto por versión rota.** No se mezclan violaciones |
| REST-15 | El código roto vive aislado en `broken/` y nunca se importa desde `correct/` |
| REST-16 | Las versiones rotas deben compilar y ejecutarse: el fallo es de comportamiento, no de compilación |
| REST-17 | Los datos de los escenarios son fijos y documentados |

---

## 4. Supuestos

- La carga se simula con intervalos en minutos ingresados como dato.
- La potencia efectiva es constante dentro de un intervalo.
- Energía en kWh, potencia en kW, tarifa en UM/kWh.
- No se modelan curvas de carga, temperatura, pérdidas ni degradación.
- La compatibilidad se decide solo por tipo de conector.
- "Disponible" significa sin sesión activa; no existe reserva futura.

---

## 5. Arquitectura y estructura del proyecto

Un solo módulo Maven, tres bloques. Se eliminan las cuatro capas de la v1.0 (innecesarias para una POC) y los repositorios con una sola implementación.

```text
ev-charge/
├── pom.xml
├── README.md
├── docs/
│   ├── RF.md
│   ├── RNF.md
│   ├── EXPERIMENTOS.md
│   └── TRAZABILIDAD.md
└── src/
    ├── main/java/evcharge/
    │   ├── shared/                  # enums, excepciones, StationFacade
    │   ├── correct/                 # versión de referencia (4 pilares bien aplicados)
    │   ├── broken/
    │   │   ├── exp1_abstraction/
    │   │   ├── exp2_encapsulation/
    │   │   ├── exp3_inheritance/
    │   │   └── exp4_polymorphism/
    │   └── demo/                    # Demo / CLI mínima
    └── test/java/evcharge/
        ├── rules/                   # pruebas RN/INV parametrizadas por versión
        ├── scenarios/               # ESC-01..ESC-04
        └── report/                  # generador de la matriz regla × versión
```

### 5.1 Patrón de pruebas

```java
@ParameterizedTest
@MethodSource("allVersions")   // correct, exp1, exp2, exp3, exp4
void RN07_effectivePowerIsMinimum(StationFacade station) { ... }
```

El resultado esperado para la versión correcta es **siempre verde**; para las rotas, **rojo en las reglas del pilar que violan**. Esto se registra como el comportamiento esperado de la matriz.

---

## 6. Estrategia de pruebas

### 6.1 Tres niveles

| Nivel | Qué verifica | Sobre qué versiones |
|---|---|---|
| Reglas | RN-01…RN-19 e INV-01…INV-10 | Las 5 |
| Escenarios | ESC-01…ESC-04 con datos fijos | Correcta vs. su rota |
| Extensión | Agregar `WirelessCharger` y `NightTariff` | Correcta, EXP-01, EXP-04 |

### 6.2 Casos límite obligatorios
Capacidad cero; energía inicial = capacidad; energía solicitada > espacio libre; tiempo cero o negativo; potencia cero o negativa; tarifa negativa; conector incompatible; cargador ocupado; sesión inexistente; finalizar dos veces; cancelar una sesión completada; cargar una sesión terminal; finalizar sin energía entregada.

### 6.3 Convención de nombres
`RN07_shouldUseMinimumChargingPower`, `INV01_shouldNeverExceedCapacity`, `ESC03_dcChargerKeepsOwnPowerLimit`.

---

## 7. Prioridad de entregables

El orden refleja dónde está el valor: **los experimentos primero**.

| Prioridad | ID | Entregable |
|---|---|---|
| 1 | ENT-01 | Matriz regla × versión generada automáticamente |
| 2 | ENT-02 | 4 experimentos documentados con escenario, regla rota y métrica |
| 3 | ENT-03 | Versión correcta (línea base) con pruebas en verde |
| 4 | ENT-04 | 4 versiones rotas aisladas |
| 5 | ENT-05 | Experimento de esfuerzo de extensión |
| 6 | ENT-06 | `Demo` ejecutable de antes/después |
| 7 | ENT-07 | Conclusiones por pilar |
| 8 | ENT-08 | README (compilar, probar, ejecutar) |
| 9 | ENT-09 | RF, RNF y TRAZABILIDAD |

---

## 8. Fases sugeridas

1. **Línea base correcta** + pruebas de reglas en verde.
2. **`StationFacade`** y pruebas parametrizadas.
3. **EXP-02** (encapsulamiento, el más simple) para validar el método.
4. **EXP-04**, **EXP-01**, **EXP-03**.
5. **Generador de matriz** y experimento de extensión.
6. **Demo, conclusiones y README.**

---

## 9. Riesgos

| Riesgo | Mitigación |
|---|---|
| Que la versión rota falle "por casualidad" y no por el defecto | REST-14 y RNF-01: un defecto, diff mínimo |
| Que dos experimentos demuestren lo mismo | Ver sección 1.1 de `EXPERIMENTOS.md` |
| Sobre-ingeniería de la versión correcta | Sin interfaces de una sola implementación; sin capas vacías |
| Mostrar solo fallos ruidosos | RF-X05: al menos un silencioso (en la práctica, EXP-01/02/04) |
| Hacer demasiado dominio y poco experimento | Congelar el dominio tras la línea base |

---

## 10. Definición de terminado

- [ ] `mvn clean verify` termina correctamente con JDK 21.
- [ ] La versión correcta pasa **todas** las pruebas de reglas.
- [ ] Existen 4 versiones rotas, cada una con **un único defecto** (diff verificado).
- [ ] Cada versión rota **falla** al menos una prueba de regla que la correcta pasa.
- [ ] ESC-01…ESC-04 son reproducibles y están documentados con regla rota.
- [ ] Hay al menos un fallo silencioso demostrado.
- [ ] La matriz regla × versión se genera automáticamente.
- [ ] Se midió el esfuerzo de extensión.
- [ ] Cada RN e INV tiene prueba positiva y negativa.
- [ ] No hay frontend ni funcionalidades excluidas.
- [ ] El README permite a otra persona reproducir todo.
- [ ] Hay conclusiones por pilar.