# EV Charge — POC "Romper los pilares a propósito" (POO)

Mini POC de la formación: una aplicación pequeña que **viola a propósito los 4 pilares de la POO** (abstracción, encapsulamiento, herencia y polimorfismo) para observar qué regla de negocio falla, cuándo y por qué. El dominio es la carga de vehículos eléctricos.

## Contenido

| Carpeta o archivo | Qué contiene |
|---|---|
| `docs/RF.md` | Épica, requisitos funcionales, modelo conceptual, reglas de negocio, invariantes y criterios de aceptación |
| `docs/RNF.md` | Requisitos no funcionales, restricciones y supuestos |
| `docs/experimentos.md` | Los cuatro experimentos (uno por pilar), esfuerzo de extensión y conclusiones |
| `docs/trazabilidad.md` | Matriz de reglas rotas y relación requisito, clase y prueba |
| `docs/glosario.md` | Términos del dominio, de POO y de pruebas |
| `docs/diagrama-clases.md` | Diagrama de clases de la versión rota y del diseño esperado (Mermaid) |
| `code/` | Versión rota en Java 21 con API HTTP (ver `code/README.md`) |
| `code/postman/` | Colección de Postman que confirma cada daño (ver `code/postman/README.md`) |

## Inicio rápido

```bash
cd code
mvn clean package
java -jar target/ev-charge-broken-1.0.0.jar
```

Luego importa la colección y el entorno de `code/postman` en Postman y ejecuta **Run collection**. Un test **DAÑO** en verde significa que el daño se confirmó.
