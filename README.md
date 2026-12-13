# Capit@l Humano — Sistema de Evaluación de Candidatos (TP 2026)

Trabajo Práctico Integrador de **Desarrollo de Software** (UTN - Facultad Regional Santa Fe), basado en el diseño orientado a objetos realizado en **Diseño de Sistemas de Información**.

## Stack Tecnológico

- **Backend (`/api`):** Java 21, Spring Boot, Maven, Spring Data JPA / Hibernate (patrón DAO + `DAOFactory`), JUnit 5 y Mockito.
- **Frontend (`/frontend`):** Next.js (React).
- **Base de Datos (`/database`):** PostgreSQL.

### Patrones de Diseño Seleccionados

1. **Factory Method:** `DAOFactory` para instanciar y desacoplar los DAOs (`FactorDAO`, `CompetenciaDAO`, `PuestoDAO`, `PreguntaDAO`, etc.).
2. **Bridge:** Reportes (`ReporteComparativo`, `ReporteOrdenMerito`) separados de su formato de salida.
3. **State:** Ciclo de vida de `Cuestionario` (`PENDIENTE`, `ACTIVO`, `EN_CURSO`, `COMPLETADO`, `INCOMPLETO`, `SIN_CONTESTAR`).
4. **Strategy:** Exportación e importación de archivos (`ExportadorCSV`, `ExportadorExcel`, `ImportadorCandidatosCSV`).

---

## Estructura del Proyecto

- `/api`: Código fuente del servidor REST (controladores, gestores/servicios, DAOs, entidades y DTOs).
- `/frontend`: Interfaz web en Next.js.
- `/database`: Scripts `schema.sql` (DDL) y `seed.sql` (DML con datos de prueba).
- `/diagramas`: Diagramas de Clases, Entidad-Relación y Secuencia elaborados en Diseño de Sistemas.

---

## Instrucciones de Ejecución Local

### 1. Base de Datos y carga de datos (`seed`)

1. Crear una base de datos vacía llamada `capital_humano`.
2. Ejecutar el script de creación de tablas y luego el script de datos iniciales:

```bash
psql -U postgres -c "CREATE DATABASE capital_humano;"
psql -U postgres -d capital_humano -f database/schema.sql
psql -U postgres -d capital_humano -f database/seed.sql
```

### 2. Backend (`/api`)

1. Configurar las credenciales de conexión en `api/src/main/resources/application.properties` (o mediante variables de entorno).
2. Levantar el servidor Spring Boot:

```bash
cd api
./mvnw spring-boot:run
```

La API quedará disponible en `http://localhost:8080`.

### 3. Frontend (`/frontend`)

1. Instalar dependencias y levantar el servidor de desarrollo:

```bash
cd frontend
npm install
npm run dev
```

La aplicación web quedará disponible en `http://localhost:3000`.

---

## Pruebas Unitarias y Cobertura

Para ejecutar los tests unitarios con JUnit 5 y Mockito en la capa de servicios:

```bash
cd api
./mvnw test
```

`DemoApplicationTests` necesita la base de datos levantada. Para correr solo los tests de la capa de servicios:

```bash
./mvnw test "-Dtest=Gestor*Test"
```

El reporte de cobertura de JaCoCo se genera en `api/target/site/jacoco/index.html`.

*(Nota: El proyecto requiere al menos un 80% de cobertura en 3 clases de servicio: `GestorPuestos`, `GestorReportes` y `GestorPreguntas`/`GestorCuestionarios`).*

---

## Endpoints por Caso de Uso

| CU | Descripción | Método y Endpoint (Ejemplo) |
| :--- | :--- | :--- |
| **CU 01** | Autenticar usuario (Consultor / Candidato) | `POST /api/auth/login` |
| **CU 06** | Importar candidatos desde CSV | `POST /api/candidatos/importar` |
| **CU 08** | Buscar / Gestionar puestos | `GET /api/puestos?codigo=&nombre=&empresa=` |
| **CU 09** | Dar de alta puesto | `POST /api/puestos` |
| **CU 12 / 13** | Gestionar / Dar de alta competencia | `GET /api/competencias` · `POST /api/competencias` |
| **CU 16 / 17** | Gestionar / Dar de alta factor | `GET /api/factores` · `POST /api/factores` |
| **CU 20** | Gestionar preguntas por uno o más criterios | `GET /api/preguntas?competencia=proy&factor=alcance&nombrePregunta=wbs` |
| **CU 21** | Dar de alta una pregunta con ponderaciones | `POST /api/preguntas` |
| **CU 21** | Factores de la competencia elegida (pantalla de alta de pregunta) | `GET /api/preguntas/factores?idCompetencia=` |
| **CU 24 / 29** | Gestionar y dar de alta opciones de respuesta | `GET /api/opciones-respuesta?nombre=` · `POST /api/opciones-respuesta` |
| **CU 25** | Evaluar candidatos (generar claves y cuestionarios) | `POST /api/evaluaciones` |
| **CU 26** | Completar cuestionario (wizard por bloques) | `GET /api/cuestionarios/{id}/bloque-actual` · `POST /api/cuestionarios/{id}/respuestas` |
| **CU 28** | Emitir orden de mérito | `GET /api/reportes/orden-merito?codigoPuesto=...` |

---

## Preguntas y opciones de respuesta (CU 20, CU 21, CU 24 y CU 29)

- En `/preguntas` se busca por fragmentos de competencia, factor o nombre. **Nuevo** abre el alta y, al guardar, actualiza la grilla. La modificación y la baja (CU 22 y CU 23) quedan pendientes.
- La [guía de integración y pruebas](api/src/test/CU020.md) describe los datos esperados y las diferencias con el esquema anterior.
- **Pantallas:** `/preguntas/nueva` (CU 21), `/opciones-respuesta` (CU 24) y `/opciones-respuesta/nueva` (CU 29).
- **Tablas `conjunto_opciones` e `item_conjunto`:** no figuran en el DER. Guardan las opciones de respuesta reutilizables que se administran en CU 24 y CU 29. `opcion_respuesta` conserva las opciones ya ponderadas de cada pregunta.
- **`GestorPreguntas.darDeAltaPregunta`:** recibe un parámetro `conjunto` que no está en el diagrama, para guardar en `pregunta.id_conjunto_opciones` de qué opción de respuesta se partió. Sirve para saber si una opción está en uso.
- **Ponderaciones:** hay una por cada opción del conjunto, ninguna negativa, y deben sumar 10.
- **Tipo de pregunta:** `TipoPregunta` está en el diagrama de clases, pero el enunciado no lo pide en la pantalla de CU 21 ni le asocia reglas. Las preguntas nuevas se guardan como `OPCION_MULTIPLE`; el endpoint acepta otro valor en `tipo`.
- **Bajas lógicas:** la unicidad de nombres solo se controla entre registros activos, así que el nombre de uno dado de baja se puede volver a usar.

---

## División de Módulos y Flujo de Trabajo (Git)

Cada integrante trabaja en su propia rama (`feat/<modulo>`) y abre un Pull Request hacia `main`:

1. **Módulo Puestos y Orden de Mérito (`feat/cu08-09-28-puestos-merito`):** CU 08, CU 09, CU 28.
2. **Módulo Competencias y Evaluaciones (`feat/cu12-13-25-evaluaciones`):** CU 12, CU 13, CU 25.
3. **Módulo Factores (`feat/cu16-17-factores`):** CU 16, CU 17 *(y CU 33 opcional)*.
4. **Módulo Alta Preguntas y Opciones (`feat/cu21-24-29-opciones`):** CU 21, CU 24, CU 29.
5. **Módulo Gestión Preguntas (`feat/cu20-22-23-preguntas`):** CU 20, CU 22, CU 23.
6. **Módulo Acceso, Importación y Cuestionario (`feat/cu01-06-26-cuestionario`):** CU 01, CU 06, CU 26.
