-- ============================================================================
-- TP 2026 - Desarrollo de Software (UTN FRSF)
-- Sistema: Capit@l Humano
-- Motor: PostgreSQL
-- Basado en Entrega 4 (DER) y Entrega 3 (Diagrama de Clases)
-- ============================================================================

-- Limpieza preventiva (orden inverso por dependencias de FK)
DROP TABLE IF EXISTS registro_ejecucion CASCADE;
DROP TABLE IF EXISTS registro_auditoria CASCADE;
DROP TABLE IF EXISTS respuesta_candidato CASCADE;
DROP TABLE IF EXISTS bloque_pregunta CASCADE;
DROP TABLE IF EXISTS bloque_cuestionario CASCADE;
DROP TABLE IF EXISTS resultado_factor CASCADE;
DROP TABLE IF EXISTS resultado_competencia CASCADE;
DROP TABLE IF EXISTS resultado CASCADE;
DROP TABLE IF EXISTS cuestionario CASCADE;
DROP TABLE IF EXISTS estado_cuestionario CASCADE;
DROP TABLE IF EXISTS configuracion_sistema CASCADE;
DROP TABLE IF EXISTS evaluacion CASCADE;
DROP TABLE IF EXISTS candidato CASCADE;
DROP TABLE IF EXISTS consultor CASCADE;
DROP TABLE IF EXISTS opcion_respuesta CASCADE;
DROP TABLE IF EXISTS pregunta CASCADE;
DROP TABLE IF EXISTS tipo_pregunta CASCADE;
DROP TABLE IF EXISTS factor CASCADE;
DROP TABLE IF EXISTS competencia_requerida CASCADE;
DROP TABLE IF EXISTS competencia CASCADE;
DROP TABLE IF EXISTS tipo_competencia CASCADE;
DROP TABLE IF EXISTS puesto CASCADE;
DROP TABLE IF EXISTS empresa CASCADE;

-- ============================================================================
-- 1. EMPRESAS Y PUESTOS (Módulo CU 008 / CU 009)
-- ============================================================================

CREATE TABLE empresa (
    id_empresa SERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE puesto (
    codigo VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_empresa INTEGER NOT NULL REFERENCES empresa(id_empresa)
);

-- ============================================================================
-- 2. CATÁLOGO DE COMPETENCIAS, FACTORES Y PREGUNTAS
-- ============================================================================

CREATE TABLE tipo_competencia (
    id_tipo_competencia SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE -- 'TECNICA', 'ACTITUDINAL'
);

CREATE TABLE competencia (
    id_competencia SERIAL PRIMARY KEY,
    codigo VARCHAR(30) UNIQUE,
    nombre VARCHAR(150) NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    tecnologia VARCHAR(100),
    comportamiento VARCHAR(100),
    id_tipo_competencia INTEGER NOT NULL REFERENCES tipo_competencia(id_tipo_competencia)
);

-- Relación N:M "requiere" entre Puesto y Competencia (CompetenciaRequerida)
CREATE TABLE competencia_requerida (
    codigo_puesto VARCHAR(30) NOT NULL REFERENCES puesto(codigo) ON DELETE CASCADE,
    id_competencia INTEGER NOT NULL REFERENCES competencia(id_competencia),
    puntaje_minimo NUMERIC(5, 2) NOT NULL CHECK (puntaje_minimo >= 0 AND puntaje_minimo <= 10),
    PRIMARY KEY (codigo_puesto, id_competencia)
);

CREATE TABLE factor (
    id_factor SERIAL PRIMARY KEY,
    codigo VARCHAR(30) UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    nro_orden INTEGER NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_competencia INTEGER NOT NULL REFERENCES competencia(id_competencia),
    UNIQUE (id_competencia, nro_orden)
);

CREATE TABLE tipo_pregunta (
    id_tipo_pregunta SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE -- 'VERDADERO_FALSO', 'ESCALA'
);

CREATE TABLE pregunta (
    id_pregunta SERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    enunciado TEXT NOT NULL,
    descripcion TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_factor INTEGER NOT NULL REFERENCES factor(id_factor),
    id_tipo_pregunta INTEGER NOT NULL REFERENCES tipo_pregunta(id_tipo_pregunta)
);

CREATE TABLE opcion_respuesta (
    id_opcion_respuesta SERIAL PRIMARY KEY,
    orden INTEGER NOT NULL,
    puntaje NUMERIC(5, 2) NOT NULL CHECK (puntaje >= 0),
    texto VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    id_pregunta INTEGER NOT NULL REFERENCES pregunta(id_pregunta)
);

-- ============================================================================
-- 3. ACTORES Y CONFIGURACIÓN DEL SISTEMA
-- ============================================================================

CREATE TABLE consultor (
    id_consultor SERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(15) NOT NULL UNIQUE,
    contrasenia VARCHAR(100) NOT NULL,
    tipo_acceso VARCHAR(30) NOT NULL DEFAULT 'CONSULTOR'
);

CREATE TABLE candidato (
    nro_candidato INTEGER PRIMARY KEY,
    apellido VARCHAR(100) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(10) NOT NULL,
    tipo_documento VARCHAR(10) NOT NULL, -- 'DNI', 'LE', 'LC', 'PP'
    nro_documento VARCHAR(20) NOT NULL,
    eliminado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_nacimiento DATE NOT NULL,
    escolaridad VARCHAR(100),
    nacionalidad VARCHAR(80),
    email VARCHAR(150),
    UNIQUE (tipo_documento, nro_documento)
);

CREATE TABLE configuracion_sistema (
    id_configuracion_sistema SERIAL PRIMARY KEY,
    instrucciones_cuestionario TEXT NOT NULL,
    tiempo_maximo_minutos INTEGER NOT NULL,
    cantidad_accesos_maximos INTEGER NOT NULL
);

-- ============================================================================
-- 4. EVALUACIONES, CUESTIONARIOS Y RESULTADOS (Módulo CU 028)
-- ============================================================================

CREATE TABLE evaluacion (
    id_evaluacion SERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    codigo_puesto VARCHAR(30) NOT NULL REFERENCES puesto(codigo),
    id_consultor INTEGER NOT NULL REFERENCES consultor(id_consultor)
);

CREATE TABLE estado_cuestionario (
    id_estado_cuestionario SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE -- 'ACTIVO', 'EN_CURSO', 'COMPLETADO', 'INCOMPLETO', 'SIN_CONTESTAR'
);

CREATE TABLE cuestionario (
    id_cuestionario SERIAL PRIMARY KEY,
    cant_preguntas_por_factor INTEGER NOT NULL DEFAULT 2,
    cant_preguntas_por_bloque INTEGER NOT NULL DEFAULT 5,
    fecha_inicio TIMESTAMP,
    fecha_fin TIMESTAMP,
    ultimo_ingreso TIMESTAMP,
    fecha_cambio_estado TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    clave_ingreso VARCHAR(20) NOT NULL,
    cant_accesos INTEGER NOT NULL DEFAULT 0,
    id_evaluacion INTEGER NOT NULL REFERENCES evaluacion(id_evaluacion),
    nro_candidato INTEGER NOT NULL REFERENCES candidato(nro_candidato),
    id_estado_cuestionario INTEGER NOT NULL REFERENCES estado_cuestionario(id_estado_cuestionario),
    id_configuracion_sistema INTEGER NOT NULL REFERENCES configuracion_sistema(id_configuracion_sistema)
);

CREATE TABLE bloque_cuestionario (
    id_bloque_cuestionario SERIAL PRIMARY KEY,
    numero INTEGER NOT NULL,
    completado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_completado TIMESTAMP,
    id_cuestionario INTEGER NOT NULL REFERENCES cuestionario(id_cuestionario)
);

CREATE TABLE bloque_pregunta (
    id_bloque_cuestionario INTEGER NOT NULL REFERENCES bloque_cuestionario(id_bloque_cuestionario),
    id_pregunta INTEGER NOT NULL REFERENCES pregunta(id_pregunta),
    orden_en_bloque INTEGER NOT NULL,
    PRIMARY KEY (id_bloque_cuestionario, id_pregunta)
);

CREATE TABLE respuesta_candidato (
    id_respuesta_candidato SERIAL PRIMARY KEY,
    fecha_respuesta TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_bloque_cuestionario INTEGER NOT NULL REFERENCES bloque_cuestionario(id_bloque_cuestionario),
    id_pregunta INTEGER NOT NULL REFERENCES pregunta(id_pregunta),
    id_opcion_respuesta INTEGER NOT NULL REFERENCES opcion_respuesta(id_opcion_respuesta)
);

CREATE TABLE resultado (
    id_resultado SERIAL PRIMARY KEY,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    cumplimiento BOOLEAN NOT NULL, -- TRUE si alcanzó puntaje_minimo en TODAS las competencias del puesto
    puntaje_total NUMERIC(6, 2) NOT NULL DEFAULT 0,
    id_cuestionario INTEGER NOT NULL UNIQUE REFERENCES cuestionario(id_cuestionario)
);

CREATE TABLE resultado_competencia (
    id_resultado_competencia SERIAL PRIMARY KEY,
    puntaje_obtenido NUMERIC(5, 2) NOT NULL,
    cumple_minimo BOOLEAN NOT NULL,
    id_resultado INTEGER NOT NULL REFERENCES resultado(id_resultado),
    id_competencia INTEGER NOT NULL REFERENCES competencia(id_competencia)
);

CREATE TABLE resultado_factor (
    id_resultado_factor SERIAL PRIMARY KEY,
    puntaje_obtenido NUMERIC(5, 2) NOT NULL,
    id_resultado_competencia INTEGER NOT NULL REFERENCES resultado_competencia(id_resultado_competencia),
    id_factor INTEGER NOT NULL REFERENCES factor(id_factor)
);

-- ============================================================================
-- 5. AUDITORÍA Y LOGS
-- ============================================================================

CREATE TABLE registro_auditoria (
    id_registro_auditoria SERIAL PRIMARY KEY,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detalle_operacion TEXT NOT NULL,
    entidad_afectada VARCHAR(100) NOT NULL,
    id_consultor INTEGER NOT NULL REFERENCES consultor(id_consultor)
);

CREATE TABLE registro_ejecucion (
    id_registro_ejecucion SERIAL PRIMARY KEY,
    accion VARCHAR(100) NOT NULL,
    fecha_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detalle TEXT,
    id_cuestionario INTEGER REFERENCES cuestionario(id_cuestionario)
);