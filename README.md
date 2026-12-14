# Capit@l Humano — Sistema de Evaluación de Candidatos (TP 2026)

Trabajo Práctico Integrador de **Desarrollo de Software** (UTN - Facultad Regional Santa Fe), basado en el diseño orientado a objetos realizado en **Diseño de Sistemas de Información**.

## Stack Tecnológico

- **Backend (`/api`):** Java 21, Spring Boot, Maven, Spring Data JPA / Hibernate (patrón DAO + `DAOFactory`), JUnit Jupiter y Mockito.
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

En una base vacía, [seed.sql](database/seed.sql) carga 8 preguntas con 23 opciones en total. Al repetir la carga, solo se agregan opciones a las preguntas nuevas. Se conservan las bajas y las ponderaciones editadas.

Si ya usabas el esquema de los CU 20 y 21 integrados, agregá la tabla `registro_auditoria` de [schema.sql](database/schema.sql) antes de iniciar el backend. Si tu base es anterior a esa integración, usá una base de prueba nueva o revisá la migración de `competencia.codigo`, `pregunta.id_conjunto_opciones`, los límites de texto, las ponderaciones y los duplicados por factor. `CREATE TABLE IF NOT EXISTS` conserva las tablas existentes.

### 2. Backend (`/api`)

1. Configurar la conexión en `api/src/main/resources/application.properties` o mediante `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.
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

Con Java 21, ejecutá la suite completa desde la raíz del proyecto. `DemoApplicationTests` requiere PostgreSQL con el esquema actualizado.

```bash
cd api
./mvnw test
```

Desde `api` podés ejecutar las pruebas unitarias de servicios sin PostgreSQL o limitar la ejecución a preguntas y auditoría.

```bash
# Todos los servicios
./mvnw test "-Dtest=Gestor*Test,ServicioAuditoriaTest"

# Solo preguntas y auditoría
./mvnw test "-Dtest=GestorPreguntasTest,ServicioAuditoriaTest"
```

En PowerShell, reemplazá `./mvnw` por `.\mvnw.cmd`.

- [GestorPreguntasTest](api/src/test/java/com/example/demo/service/GestorPreguntasTest.java) agrupa por caso de uso la búsqueda y los filtros (CU 020), el alta (CU 021), la consulta y modificación de opciones y ponderaciones (CU 022) y la baja con auditoría (CU 023).
- [ServicioAuditoriaTest](api/src/test/java/com/example/demo/service/ServicioAuditoriaTest.java) verifica el consultor, la fecha y hora, el detalle y la entidad de cada operación. También cubre datos inválidos y errores de persistencia.

El reporte de JaCoCo se genera en `api/target/site/jacoco/index.html`. El proyecto exige al menos un 80 % de cobertura en `GestorPuestos`, `GestorReportes` y una tercera clase de servicio (`GestorPreguntas` o `GestorCuestionarios`).

---

## Endpoints por Caso de Uso

| CU | Descripción | Método y Endpoint (Ejemplo) |
| :--- | :--- | :--- |
| **CU 01** | Iniciar y cerrar la sesión del consultor | `POST /api/login` · `POST /api/logout` |
| **CU 06** | Importar candidatos desde CSV | `POST /api/candidatos/importar` |
| **CU 08** | Buscar / Gestionar puestos | `GET /api/puestos?codigo=&nombre=&empresa=` |
| **CU 09** | Dar de alta puesto | `POST /api/puestos` |
| **CU 12 / 13** | Gestionar / Dar de alta competencia | `GET /api/competencias` · `POST /api/competencias` |
| **CU 16 / 17** | Gestionar / Dar de alta factor | `GET /api/factores` · `POST /api/factores` |
| **CU 20** | Gestionar preguntas por uno o más criterios | `GET /api/preguntas?competencia=proy&factor=alcance&nombrePregunta=wbs` |
| **CU 21** | Dar de alta una pregunta con ponderaciones | `POST /api/preguntas` |
| **CU 21** | Factores de la competencia elegida (pantalla de alta de pregunta) | `GET /api/preguntas/factores?idCompetencia=` |
| **CU 22** | Consultar el detalle de la pregunta seleccionada | `GET /api/preguntas/{id}` |
| **CU 22** | Guardar los cambios de la pregunta | `PUT /api/preguntas/{id}` |
| **CU 23** | Dar de baja una pregunta y registrar la operación | `DELETE /api/preguntas/{id}` |
| **CU 24 / 29** | Gestionar y dar de alta opciones de respuesta | `GET /api/opciones-respuesta?nombre=` · `POST /api/opciones-respuesta` |
| **CU 25** | Evaluar candidatos (generar claves y cuestionarios) | `POST /api/evaluaciones` |
| **CU 26** | Completar cuestionario (wizard por bloques) | `GET /api/cuestionarios/{id}/bloque-actual` · `POST /api/cuestionarios/{id}/respuestas` |
| **CU 28** | Emitir orden de mérito | `GET /api/reportes/orden-merito?codigoPuesto=...` |

---

## Notas de Diseño — Preguntas y Opciones de Respuesta (CU 20, 21, 22, 23, 24 y 29)

### CU 020 · Gestionar preguntas

- En [Gestionar Preguntas](http://localhost:3000/preguntas) ingresá al menos un criterio entre `competencia`, `factor` y `nombrePregunta`. Se combinan con **AND**. La búsqueda acepta fragmentos sin distinguir mayúsculas y trata `%` y `_` como caracteres literales.
- `buscarPreguntaPorTexto` recibe los textos de la grilla y `buscarPregunta` admite competencia y factor como entidades. Ambas búsquedas requieren que la pregunta, el factor y la competencia estén activos.
- El listado devuelve un arreglo de `PreguntaResumenDTO` con `id`, `nombre`, `enunciado`, `nombreFactor` y `nombreCompetencia`. Sin coincidencias devuelve `[]`. Las validaciones de negocio responden con `400 Bad Request` y un arreglo `errores`.
- **Nuevo** permite iniciar el alta sin buscar. Seleccionar una fila habilita **Modificar** y **Eliminar**. Cancelar conserva los filtros, la selección y la grilla.

### CU 021, 024 y 029 · Alta y opciones de respuesta

- El alta se abre desde la grilla o desde `/preguntas/nueva`. Los conjuntos se gestionan en `/opciones-respuesta` y se crean en `/opciones-respuesta/nueva`. La consulta de factores recibe el `idCompetencia` seleccionado.
- `conjunto_opciones` e `item_conjunto` amplían el DER para guardar opciones reutilizables. `darDeAltaPregunta` recibe el conjunto y guarda su referencia en `pregunta.id_conjunto_opciones`. Cada `opcion_respuesta` conserva su propio puntaje.
- El alta asigna el factor al construir la pregunta. El tipo predeterminado es `OPCION_MULTIPLE`, salvo que se indique otro `tipo` en la API. El servidor responde `201 Created` con `mensaje` y `pregunta`.
- Al volver del alta, la grilla repite la búsqueda. Si no había filtros, usa el último nombre creado. Si se cancela el alta abierta desde el menú, se vuelve al panel del consultor.

### CU 022 · Modificar una pregunta

- `GET /api/preguntas/{id}` devuelve el detalle en `PreguntaDTO` con las opciones activas ordenadas. La modificación conserva el ID, la competencia, el factor y el tipo. JPA excluye `id_factor` de las actualizaciones. El alta y la modificación comparten `FormularioPregunta`.
- `PUT /api/preguntas/{id}` recibe `nombre`, `enunciado`, `descripcion`, `idConjuntoOpciones` y `ponderaciones`. El nombre y el enunciado son obligatorios y admiten hasta 150 y 1000 caracteres. La descripción admite hasta 500 y se borra si se omite o se envía en blanco.
- El gestor recorta los extremos y convierte los textos a mayúsculas. El nombre y el enunciado deben ser únicos por separado entre las preguntas activas del mismo factor, excluyendo la que se modifica.
- Cada opción del conjunto activo debe tener una ponderación por `orden`, sin repeticiones. Cada `puntaje` debe estar entre 0 y 10 y el total debe ser **10**. Si cambia el conjunto, se reutilizan las posiciones existentes, se crean las nuevas y se desactivan las sobrantes.
- Al guardar, la API responde `200 OK` con `mensaje` y `pregunta`. **Volver a preguntas** repite la búsqueda con los filtros originales. Si cambió el nombre, puede dejar de coincidir con el filtro.

### CU 023 · Dar de baja una pregunta

- Iniciá sesión con `POST /api/login` enviando `usuario` y `password` en JSON. Enviá `DELETE /api/preguntas/{id}` sin cuerpo y con la cookie de sesión. El servidor toma el consultor de esa sesión. `POST /api/logout` la invalida. El frontend usa `credentials: "include"` en las tres solicitudes.
- **Eliminar** abre la confirmación con el nombre de la pregunta. **CANCELAR** o **Esc** vuelven a la grilla. **ELIMINAR** confirma la baja. El mensaje permanece hasta que presiones una tecla y luego se repite la búsqueda con los mismos filtros.
- La baja lógica marca `pregunta.activo = false` y conserva los datos y las opciones originales. La misma transacción guarda en `registro_auditoria` la fecha y hora, el detalle con nombre e ID, la entidad `Pregunta` y el consultor. Si falla la auditoría, se revierte la baja.

| Respuesta del `DELETE` | Resultado |
| --- | --- |
| `200 OK` | Por ejemplo, `{"mensaje":"Los datos de la pregunta Asignación de tareas han sido eliminados del sistema."}` |
| `400 Bad Request` | ID no positivo, pregunta inexistente o inactiva, factor o competencia inactivos, o consultor inexistente. El motivo se devuelve en `errores`. |
| `401 Unauthorized` | `{"errores":["Debe iniciar sesión para eliminar una pregunta."]}` |

### Recorrido manual con los datos iniciales

Ingresá como consultor en una base de prueba recién cargada. Limpiá los filtros entre búsquedas independientes.

| Acción | Resultado esperado |
| --- | --- |
| Buscar solo con espacios. | Se solicita al menos un criterio. |
| Buscar `proy` en competencia y después agregar `alcance` en factor. | La grilla pasa de 4 preguntas a 2. |
| Buscar `WbS` por nombre, modificar el nombre y cancelar. | Se conserva **WBS EN LA DEFINICIÓN DEL ALCANCE** y la selección original. |
| Abrir de nuevo **Modificar** y cambiar los puntajes de **VERDADERO / FALSO** de 10 y 0 a 8 y 1. | Se informa que la suma es 9. Al corregir a 8 y 2, guardar y volver a abrir, se ven ambos puntajes actualizados. Restablecé 10 y 0 al terminar. |
| Crear una pregunta con **Nuevo** sin filtros y elegir **NO**. | La grilla busca el nombre creado. Si se elige **SI** y se cancela el alta siguiente, también se muestra la pregunta creada. |
| Seleccionar la pregunta recién creada, cancelar la baja y luego confirmarla. | Al cancelar, la fila permanece. Al confirmar y presionar una tecla, deja de aparecer y se mantienen los filtros. |

---

## División de Módulos y Flujo de Trabajo (Git)

Cada integrante trabaja en su propia rama (`feat/<modulo>`) y abre un Pull Request hacia `main`:

1. **Módulo Puestos y Orden de Mérito (`feat/cu08-09-28-puestos-merito`):** CU 08, CU 09, CU 28.
2. **Módulo Competencias y Evaluaciones (`feat/cu12-13-25-evaluaciones`):** CU 12, CU 13, CU 25.
3. **Módulo Factores (`feat/cu16-17-factores`):** CU 16, CU 17 *(y CU 33 opcional)*.
4. **Módulo Alta Preguntas y Opciones (`feat/cu21-24-29-opciones`):** CU 21, CU 24, CU 29.
5. **Módulo Gestión Preguntas (`feat/cu20-22-23-preguntas`):** CU 20, CU 22, CU 23.
6. **Módulo Acceso, Importación y Cuestionario (`feat/cu01-06-26-cuestionario`):** CU 01, CU 06, CU 26.
