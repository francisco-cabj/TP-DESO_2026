-- =============================================================================
-- Schema de Base de Datos - Capital Humano (PostgreSQL)
-- =============================================================================

CREATE TABLE IF NOT EXISTS competencia (
    id_competencia BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE,
    descripcion VARCHAR(500) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    tipo VARCHAR(50) NOT NULL,
    tecnologia VARCHAR(255),
    comportamiento VARCHAR(255),
    codigo VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS factor (
    id_factor BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE,
    descripcion VARCHAR(500) NOT NULL,
    nro_orden INTEGER NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_competencia BIGINT NOT NULL REFERENCES competencia(id_competencia)
);

-- ============================================================================
-- MÓDULO PUESTOS Y ORDEN DE MÉRITO (CU 008, CU 009, CU 028)
-- ============================================================================

CREATE TABLE IF NOT EXISTS empresa (
    id_empresa BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS puesto (
    codigo VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL UNIQUE,
    descripcion VARCHAR(500) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_empresa BIGINT NOT NULL REFERENCES empresa(id_empresa)
);

CREATE TABLE IF NOT EXISTS competencia_requerida (
    id_competencia_requerida BIGSERIAL PRIMARY KEY,
    codigo_puesto VARCHAR(30) NOT NULL REFERENCES puesto(codigo) ON DELETE CASCADE,
    id_competencia BIGINT NOT NULL REFERENCES competencia(id_competencia),
    puntaje_minimo DOUBLE PRECISION NOT NULL CHECK (puntaje_minimo >= 0 AND puntaje_minimo <= 10),
    UNIQUE (codigo_puesto, id_competencia)
);

CREATE TABLE IF NOT EXISTS consultor (
    id_consultor BIGSERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(15) NOT NULL UNIQUE,
    contrasenia VARCHAR(100) NOT NULL,
    tipo_acceso VARCHAR(30) NOT NULL DEFAULT 'CONSULTOR'
);

-- Auditoría del CU 023. Cada operación conserva la referencia al consultor responsable.
CREATE TABLE IF NOT EXISTS registro_auditoria (
    id_registro_auditoria BIGSERIAL PRIMARY KEY,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detalle_operacion TEXT NOT NULL CHECK (detalle_operacion ~ '[^[:space:]]'),
    entidad_afectada TEXT NOT NULL CHECK (entidad_afectada ~ '[^[:space:]]'),
    id_consultor BIGINT NOT NULL REFERENCES consultor(id_consultor)
);

CREATE TABLE IF NOT EXISTS candidato (
    nro_candidato BIGINT PRIMARY KEY,
    apellido VARCHAR(100) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(10) NOT NULL,
    tipo_documento VARCHAR(10) NOT NULL,
    nro_documento VARCHAR(20) NOT NULL,
    eliminado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_nacimiento DATE NOT NULL,
    escolaridad VARCHAR(100),
    nacionalidad VARCHAR(80),
    email VARCHAR(150),
    UNIQUE (tipo_documento, nro_documento)
);

CREATE TABLE IF NOT EXISTS evaluacion (
    id_evaluacion BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    codigo_puesto VARCHAR(30) NOT NULL REFERENCES puesto(codigo),
    id_consultor BIGINT NOT NULL REFERENCES consultor(id_consultor)
);

CREATE TABLE IF NOT EXISTS cuestionario (
    id_cuestionario BIGSERIAL PRIMARY KEY,
    cant_preguntas_por_factor INTEGER NOT NULL DEFAULT 2,
    cant_preguntas_por_bloque INTEGER NOT NULL DEFAULT 5,
    bloque_actual INTEGER NOT NULL DEFAULT 1,
    fecha_inicio TIMESTAMP,
    fecha_fin TIMESTAMP,
    ultimo_ingreso TIMESTAMP,
    fecha_cambio_estado TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    clave_ingreso VARCHAR(20) NOT NULL,
    cant_accesos INTEGER NOT NULL DEFAULT 0,
    estado VARCHAR(30) NOT NULL,
    id_evaluacion BIGINT NOT NULL REFERENCES evaluacion(id_evaluacion),
    nro_candidato BIGINT NOT NULL REFERENCES candidato(nro_candidato)
);

ALTER TABLE cuestionario
    ADD COLUMN IF NOT EXISTS bloque_actual INTEGER NOT NULL DEFAULT 1;

CREATE TABLE IF NOT EXISTS resultado (
    id_resultado BIGSERIAL PRIMARY KEY,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    cumplimiento BOOLEAN NOT NULL,
    puntaje_total DOUBLE PRECISION NOT NULL DEFAULT 0,
    id_cuestionario BIGINT NOT NULL UNIQUE REFERENCES cuestionario(id_cuestionario)
);

CREATE TABLE IF NOT EXISTS resultado_competencia (
    id_resultado_competencia BIGSERIAL PRIMARY KEY,
    puntaje_obtenido DOUBLE PRECISION NOT NULL,
    cumple_minimo BOOLEAN NOT NULL,
    id_resultado BIGINT NOT NULL REFERENCES resultado(id_resultado),
    id_competencia BIGINT NOT NULL REFERENCES competencia(id_competencia)
);

-- ============================================================================
-- MÓDULO ALTA DE PREGUNTAS Y OPCIONES DE RESPUESTA (CU 021, CU 024, CU 029)
-- ============================================================================

-- conjunto_opciones e item_conjunto no figuran en los diagramas; se agregan para el CU 029.
-- La baja es lógica: el índice único es parcial para poder reutilizar el nombre de un conjunto dado de baja.
CREATE TABLE IF NOT EXISTS conjunto_opciones (
    id_conjunto_opciones BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_conjunto_opciones_nombre_activo
    ON conjunto_opciones (nombre) WHERE activo;

CREATE TABLE IF NOT EXISTS item_conjunto (
    id_item_conjunto BIGSERIAL PRIMARY KEY,
    orden INTEGER NOT NULL CHECK (orden > 0),
    descripcion VARCHAR(500) NOT NULL,
    id_conjunto_opciones BIGINT NOT NULL REFERENCES conjunto_opciones(id_conjunto_opciones) ON DELETE CASCADE,
    UNIQUE (id_conjunto_opciones, orden),
    UNIQUE (id_conjunto_opciones, descripcion)
);

-- id_conjunto_opciones permite saber si un conjunto está en uso (CU 031).
CREATE TABLE IF NOT EXISTS pregunta (
    id_pregunta BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL CHECK (nombre ~ '[^[:space:]]'),
    enunciado VARCHAR(1000) NOT NULL CHECK (enunciado ~ '[^[:space:]]'),
    descripcion VARCHAR(500),
    tipo VARCHAR(30) NOT NULL DEFAULT 'OPCION_MULTIPLE'
        CHECK (tipo IN ('OPCION_MULTIPLE', 'VERDADERO_FALSO', 'ESCALA')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_factor BIGINT NOT NULL REFERENCES factor(id_factor),
    id_conjunto_opciones BIGINT NOT NULL REFERENCES conjunto_opciones(id_conjunto_opciones)
);

-- Misma comparación que en el alta, incluso si se importan datos con otra capitalización.
CREATE UNIQUE INDEX IF NOT EXISTS uq_pregunta_activa_factor_nombre
    ON pregunta (id_factor, UPPER(BTRIM(nombre))) WHERE activo;

CREATE UNIQUE INDEX IF NOT EXISTS uq_pregunta_activa_factor_enunciado
    ON pregunta (id_factor, UPPER(BTRIM(enunciado))) WHERE activo;

-- Que los puntajes de una pregunta sumen 10 y que el orden sea consecutivo lo valida
-- el servicio, porque un CHECK no puede abarcar varias filas.
CREATE TABLE IF NOT EXISTS opcion_respuesta (
    id_opcion_respuesta BIGSERIAL PRIMARY KEY,
    texto VARCHAR(500) NOT NULL,
    orden INTEGER NOT NULL CHECK (orden > 0),
    puntaje DOUBLE PRECISION NOT NULL CHECK (puntaje >= 0 AND puntaje <= 10),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_pregunta BIGINT NOT NULL REFERENCES pregunta(id_pregunta) ON DELETE CASCADE
);

-- Parcial: al reemplazar las opciones de una pregunta (CU 022), las dadas de baja no bloquean el orden.
CREATE UNIQUE INDEX IF NOT EXISTS ux_opcion_respuesta_pregunta_orden_activo
    ON opcion_respuesta (id_pregunta, orden) WHERE activo;

CREATE TABLE IF NOT EXISTS respuesta_cuestionario (
    id_respuesta_cuestionario BIGSERIAL PRIMARY KEY,
    id_cuestionario BIGINT NOT NULL REFERENCES cuestionario(id_cuestionario) ON DELETE CASCADE,
    id_pregunta BIGINT NOT NULL REFERENCES pregunta(id_pregunta),
    numero INTEGER NOT NULL CHECK (numero > 0),
    id_opcion_respuesta BIGINT REFERENCES opcion_respuesta(id_opcion_respuesta),
    UNIQUE (id_cuestionario, id_pregunta),
    UNIQUE (id_cuestionario, numero)
);
