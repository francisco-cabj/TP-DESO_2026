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
| **CU 20 / 21 / 22 / 23** | Gestionar, alta, modificar y baja de pregunta | `GET /api/preguntas` · `POST` · `PUT /{id}` · `DELETE /{id}` |
| **CU 21** | Factores de la competencia elegida (pantalla de alta de pregunta) | `GET /api/preguntas/factores?idCompetencia=` |
| **CU 24 / 29** | Gestionar y dar de alta opciones de respuesta | `GET /api/opciones-respuesta?nombre=` · `POST /api/opciones-respuesta` |
| **CU 25** | Evaluar candidatos (generar claves y cuestionarios) | `POST /api/evaluaciones` |
| **CU 26** | Completar cuestionario (wizard por bloques) | `GET /api/cuestionarios/{id}/bloque-actual` · `POST /api/cuestionarios/{id}/respuestas` |
| **CU 28** | Emitir orden de mérito | `GET /api/reportes/orden-merito?codigoPuesto=...` |

---

## Notas de Diseño: Preguntas y Opciones de Respuesta (CU 21, CU 24 y CU 29)

- **Pantallas:** `/preguntas/nueva` (CU 21), `/opciones-respuesta` (CU 24) y `/opciones-respuesta/nueva` (CU 29).
- **Tablas `conjunto_opciones` e `item_conjunto`:** no figuran en el DER. Guardan las opciones de respuesta reutilizables que se administran en CU 24 y CU 29. `opcion_respuesta` conserva las opciones ya ponderadas de cada pregunta.
- **`GestorPreguntas.darDeAltaPregunta`:** recibe un parámetro `conjunto` que no está en el diagrama, para guardar en `pregunta.id_conjunto_opciones` de qué opción de respuesta se partió. Sirve para saber si una opción está en uso.
- **Ponderaciones:** hay una por cada opción del conjunto, ninguna negativa, y deben sumar 10.
- **Tipo de pregunta:** `TipoPregunta` está en el diagrama de clases, pero el enunciado no lo pide en la pantalla de CU 21 ni le asocia reglas. Las preguntas nuevas se guardan como `OPCION_MULTIPLE`; el endpoint acepta otro valor en `tipo`.
- **Bajas lógicas:** la unicidad de nombres solo se controla entre registros activos, así que el nombre de uno dado de baja se puede volver a usar.

---

## Gestión de preguntas (CU 020, CU 022 y CU 023)

En [Gestionar Preguntas](http://localhost:3000/preguntas), seleccioná una fila para habilitar **Modificar** y **Eliminar**. Al cancelar se conservan los filtros, la selección y los resultados.

| CU | Endpoint | Comportamiento |
| --- | --- | --- |
| **CU 020** | `GET /api/preguntas?competencia=proy&factor=alcance&nombrePregunta=wbs` | Requiere al menos un filtro. Combina los criterios con AND, admite coincidencias parciales sin distinguir mayúsculas y trata `%` y `_` como texto literal. La pregunta, el factor y la competencia deben estar activos. |
| **CU 022** | `GET /api/preguntas/{id}` | Devuelve el detalle y las opciones activas ordenadas. |
| **CU 022** | `PUT /api/preguntas/{id}` | Actualiza nombre, enunciado, descripción, conjunto y ponderaciones. Conserva la competencia, el factor y el tipo. **Volver a preguntas** repite la búsqueda con los mismos filtros. |
| **CU 023** | `DELETE /api/preguntas/{id}` | Requiere una sesión de consultor. **ELIMINAR** confirma la baja lógica. El mensaje de éxito permanece hasta que se presiona una tecla y luego se actualiza la grilla con los mismos filtros. |

- **Modificación (CU 022).** El nombre y el enunciado son obligatorios, admiten hasta 150 y 1000 caracteres y deben ser únicos entre las demás preguntas activas del factor. La descripción es opcional y admite hasta 500 caracteres. Cada opción del conjunto debe tener un puntaje por `orden` y el total debe sumar 10.
- **Sesión y auditoría (CU 023).** Para la baja, conservá la cookie de `POST /api/login` y enviá el `DELETE` sin cuerpo. `POST /api/logout` cierra la sesión. La baja marca `pregunta.activo = false` y conserva las opciones. En la misma transacción se guarda la fecha y hora, el detalle, la entidad y el consultor en `registro_auditoria`. Si la base es anterior al CU 023, agregá esa tabla desde [schema.sql](database/schema.sql).
- **Respuesta del DELETE.** Devuelve `200 OK` con `mensaje`, `400 Bad Request` si la pregunta no está disponible o el ID no es válido, y `401 Unauthorized` si falta la sesión. Los errores se devuelven en `errores`.

### Pruebas de gestión de preguntas

Desde `api`, para ejecutar únicamente [GestorPreguntasTest](api/src/test/java/com/example/demo/service/GestorPreguntasTest.java) y [ServicioAuditoriaTest](api/src/test/java/com/example/demo/service/ServicioAuditoriaTest.java) sin PostgreSQL, usá el siguiente comando.

```bash
./mvnw test "-Dtest=GestorPreguntasTest,ServicioAuditoriaTest"
```

### Recorrido manual con los datos iniciales

En una base de prueba recién cargada con [seed.sql](database/seed.sql), ingresá como consultor y limpiá los filtros entre búsquedas independientes.

| Acción | Resultado esperado |
| --- | --- |
| Buscar solo con espacios. | Se solicita al menos un criterio. |
| Buscar `proy` en competencia y después agregar `alcance` en factor. | La grilla pasa de 4 preguntas a 2. |
| Buscar `WbS` por nombre, modificar el nombre y cancelar. | Se conserva **WBS EN LA DEFINICIÓN DEL ALCANCE** y la selección original. |
| Cambiar los puntajes de **VERDADERO / FALSO** de 10 y 0 a 8 y 1. | Se informa que la suma es 9. Al corregir a 8 y 2, guardar y volver a abrir, se ven los puntajes actualizados. Restablecé 10 y 0 al terminar. |
| Crear una pregunta de prueba sin filtros y elegir **NO**. | La grilla busca el nombre creado. |
| Seleccionar esa pregunta, cancelar la baja y luego confirmarla. | Al cancelar, la fila permanece. Al confirmar y presionar una tecla, deja de aparecer y se mantienen los filtros. |

---

## División de Módulos y Flujo de Trabajo (Git)

Cada integrante trabaja en su propia rama (`feat/<modulo>`) y abre un Pull Request hacia `main`:

1. **Módulo Puestos y Orden de Mérito (`feat/cu08-09-28-puestos-merito`):** CU 08, CU 09, CU 28.
2. **Módulo Competencias y Evaluaciones (`feat/cu12-13-25-evaluaciones`):** CU 12, CU 13, CU 25.
3. **Módulo Factores (`feat/cu16-17-factores`):** CU 16, CU 17 *(y CU 33 opcional)*.
4. **Módulo Alta Preguntas y Opciones (`feat/cu21-24-29-opciones`):** CU 21, CU 24, CU 29.
5. **Módulo Gestión Preguntas (`feat/cu20-22-23-preguntas`):** CU 20, CU 22, CU 23.
6. **Módulo Acceso, Importación y Cuestionario (`feat/cu01-06-26-cuestionario`):** CU 01, CU 06, CU 26.
