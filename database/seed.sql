-- =============================================================================
-- Datos iniciales (Seed) - Capital Humano
-- =============================================================================

INSERT INTO competencia (codigo,nombre, descripcion, activo, tipo, tecnologia, comportamiento)
VALUES
    ("COMP-001",'GESTIÓN DE PROYECTOS', 'COMPETENCIA TÉCNICA PARA PLANIFICACIÓN Y CONTROL DE PROYECTOS TIC', TRUE, 'TECNICA', 'METODOLOGÍAS ÁGILES Y PREDICTIVAS', NULL),
    ("COMP-002",'LEALTAD', 'COMPETENCIA ACTITUDINAL VINCULADA AL COMPROMISO Y CONFIANZA PROFESIONAL', TRUE, 'ACTITUDINAL', NULL, 'INTEGRIDAD Y COMPROMISO ORGANIZACIONAL')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO factor (nombre, descripcion, nro_orden, activo, id_competencia)
VALUES
    ('GESTIÓN DEL ALCANCE', 'DEFINICIÓN Y CONTROL DE WBS Y LÍNEA BASE DE REQUERIMIENTOS', 1, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    ('GESTIÓN DEL TIEMPO', 'ESTIMACIÓN DE CRONOGRAMAS Y METODOLOGÍA DE VALOR GANADO', 2, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    ('CREDIBILIDAD', 'CONFIANZA E INTEGRIDAD EN EL DESEMPEÑO PROFESIONAL', 1, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD')),
    ('COMPROMISO', 'RESPONSABILIDAD SOBRE OBJETIVOS COLECTIVOS Y PROYECTOS ESTRATÉGICOS', 2, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD'))
ON CONFLICT (nombre) DO NOTHING;
