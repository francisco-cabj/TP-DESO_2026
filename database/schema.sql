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

CREATE TABLE IF NOT EXISTS pregunta (
    id_pregunta BIGSERIAL PRIMARY KEY,
    enunciado VARCHAR(500) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_factor BIGINT NOT NULL REFERENCES factor(id_factor)
);
