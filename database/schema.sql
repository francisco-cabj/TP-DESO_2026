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

-- TODO: Agregar tablas restantes (puesto, candidato, pregunta, opcion_respuesta, evaluacion, cuestionario, etc.)
