-- =============================================================================
-- Datos iniciales (Seed) - Capital Humano
-- =============================================================================

INSERT INTO competencia (nombre, descripcion, activo, tipo, tecnologia, comportamiento)
VALUES
    ('GESTIÓN DE PROYECTOS', 'COMPETENCIA TÉCNICA PARA PLANIFICACIÓN Y CONTROL DE PROYECTOS TIC', TRUE, 'TECNICA', 'METODOLOGÍAS ÁGILES Y PREDICTIVAS', NULL),
    ('LEALTAD', 'COMPETENCIA ACTITUDINAL VINCULADA AL COMPROMISO Y CONFIANZA PROFESIONAL', TRUE, 'ACTITUDINAL', NULL, 'INTEGRIDAD Y COMPROMISO ORGANIZACIONAL')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO factor (nombre, descripcion, nro_orden, activo, id_competencia)
VALUES
    ('GESTIÓN DEL ALCANCE', 'DEFINICIÓN Y CONTROL DE WBS Y LÍNEA BASE DE REQUERIMIENTOS', 1, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    ('GESTIÓN DEL TIEMPO', 'ESTIMACIÓN DE CRONOGRAMAS Y METODOLOGÍA DE VALOR GANADO', 2, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    ('CREDIBILIDAD', 'CONFIANZA E INTEGRIDAD EN EL DESEMPEÑO PROFESIONAL', 1, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD')),
    ('COMPROMISO', 'RESPONSABILIDAD SOBRE OBJETIVOS COLECTIVOS Y PROYECTOS ESTRATÉGICOS', 2, TRUE, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD'))
ON CONFLICT (nombre) DO NOTHING;


-- ============================================================================
-- DATOS DE PRUEBA: EMPRESAS, PUESTOS, EVALUACIONES Y RESULTADOS (CU 008/009/028)
-- ============================================================================

INSERT INTO competencia (nombre, descripcion, activo, tipo, tecnologia, comportamiento)
VALUES
    ('DESARROLLO BACKEND JAVA', 'DISEÑO Y CONSTRUCCIÓN DE APIS REST CON SPRING BOOT Y SQL', TRUE, 'TECNICA', 'JAVA / SPRING BOOT', NULL)
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO empresa (nombre)
VALUES
    ('MERCADO LIBRE'),
    ('GLOBANT'),
    ('ACCENTURE'),
    ('BANCO SANTA FE')
ON CONFLICT (nombre) DO NOTHING;

INSERT INTO consultor (nombre_usuario, contrasenia, tipo_acceso)
VALUES
    ('ADMIN', 'admin123', 'CONSULTOR'),
    ('FAGUIRRE', 'utn2026', 'CONSULTOR')
ON CONFLICT (nombre_usuario) DO NOTHING;

INSERT INTO puesto (codigo, nombre, descripcion, activo, id_empresa)
VALUES
    ('DEV-SR-01', 'DESARROLLADOR JAVA SENIOR', 'DESARROLLADOR BACKEND PARA PLATAFORMA DE PAGOS', TRUE, (SELECT id_empresa FROM empresa WHERE nombre = 'MERCADO LIBRE')),
    ('PM-TIC-02', 'LIDER DE PROYECTOS TIC', 'GESTIÓN INTEGRAL DE PROYECTOS DE SOFTWARE', TRUE, (SELECT id_empresa FROM empresa WHERE nombre = 'GLOBANT')),
    ('ARQ-JR-03', 'ANALISTA DE SISTEMAS', 'RELEVAMIENTO Y DISEÑO FUNCIONAL SIN EVALUACIONES AÚN', TRUE, (SELECT id_empresa FROM empresa WHERE nombre = 'BANCO SANTA FE'))
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO competencia_requerida (codigo_puesto, id_competencia, puntaje_minimo)
VALUES
    ('DEV-SR-01', (SELECT id_competencia FROM competencia WHERE nombre = 'DESARROLLO BACKEND JAVA'), 7.5),
    ('DEV-SR-01', (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS'), 7.0),
    ('DEV-SR-01', (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD'), 6.0),
    ('PM-TIC-02', (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS'), 8.0),
    ('PM-TIC-02', (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD'), 7.5)
ON CONFLICT (codigo_puesto, id_competencia) DO NOTHING;

INSERT INTO candidato (nro_candidato, apellido, nombre, genero, tipo_documento, nro_documento, eliminado, fecha_nacimiento, escolaridad, nacionalidad, email)
VALUES
    (1001, 'GOMEZ', 'LAUTARO', 'H', 'DNI', '44123456', FALSE, '2002-05-14', 'UNIVERSITARIO', 'ARGENTINA', 'lgomez@mail.com'),
    (1002, 'FERNANDEZ', 'VALENTINA', 'M', 'DNI', '43987654', FALSE, '2001-11-20', 'UNIVERSITARIO', 'ARGENTINA', 'vfernandez@mail.com'),
    (1003, 'RODRIGUEZ', 'MARTIN', 'H', 'DNI', '42555666', FALSE, '2000-03-08', 'UNIVERSITARIO', 'ARGENTINA', 'mrodriguez@mail.com'),
    (1004, 'PEREZ', 'CAMILA', 'M', 'DNI', '45111222', FALSE, '2003-08-30', 'TERCIARIO', 'ARGENTINA', 'cperez@mail.com'),
    (1005, 'SOSA', 'JOAQUIN', 'H', 'DNI', '41888999', FALSE, '1999-01-19', 'UNIVERSITARIO', 'ARGENTINA', 'jsosa@mail.com'),
    (1006, 'LOPEZ', 'SOFIA', 'M', 'DNI', '44777888', FALSE, '2002-09-12', 'UNIVERSITARIO', 'ARGENTINA', 'slopez@mail.com')
ON CONFLICT (nro_candidato) DO NOTHING;

INSERT INTO evaluacion (id_evaluacion, nombre, fecha_creacion, codigo_puesto, id_consultor)
VALUES
    (1, 'BUSQUEDA Q4 2026 - TANDA 1', '2026-11-15 10:00:00', 'DEV-SR-01', (SELECT id_consultor FROM consultor WHERE nombre_usuario = 'ADMIN')),
    (2, 'BUSQUEDA Q4 2026 - TANDA 2', '2026-12-01 09:30:00', 'DEV-SR-01', (SELECT id_consultor FROM consultor WHERE nombre_usuario = 'FAGUIRRE'))
ON CONFLICT (id_evaluacion) DO NOTHING;

-- Cuestionarios de prueba para DEV-SR-01:
-- 1001: COMPLETADO y cumple mínimos (8.83) -> 1° en orden de mérito (Tanda 1)
-- 1002: COMPLETADO y cumple mínimos (8.17) -> 2° en orden de mérito (Tanda 1)
-- 1003: COMPLETADO pero NO alcanza mínimo en Gestión de Proyectos (6.0 < 7.0) -> agrupado fuera del mérito
-- 1004: INCOMPLETO -> agrupado por estado, sin puntaje
-- 1005: COMPLETADO y cumple mínimos (9.17) -> 1° si se selecciona TODAS (Tanda 2)
-- 1006: ACTIVO -> agrupado por estado, sin puntaje
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, estado, id_evaluacion, nro_candidato)
VALUES
    (1, '2026-11-16 14:00:00', '2026-11-16 14:42:00', '2026-11-16 14:00:00', '2026-11-16 14:42:00', 'AB12CD34', 1, 'COMPLETADO', 1, 1001),
    (2, '2026-11-17 09:15:00', '2026-11-17 10:05:00', '2026-11-17 09:40:00', '2026-11-17 10:05:00', 'XY98ZW76', 2, 'COMPLETADO', 1, 1002),
    (3, '2026-11-18 11:00:00', '2026-11-18 11:50:00', '2026-11-18 11:00:00', '2026-11-18 11:50:00', 'MN45OP67', 1, 'COMPLETADO', 1, 1003),
    (4, '2026-11-19 16:00:00', NULL, '2026-11-19 16:35:00', '2026-11-19 17:00:00', 'QR11ST22', 2, 'INCOMPLETO', 1, 1004),
    (5, '2026-12-02 10:00:00', '2026-12-02 10:38:00', '2026-12-02 10:00:00', '2026-12-02 10:38:00', 'UV33WX44', 1, 'COMPLETADO', 2, 1005),
    (6, NULL, NULL, NULL, '2026-12-01 09:30:00', 'YZ55AA66', 0, 'ACTIVO', 2, 1006)
ON CONFLICT (id_cuestionario) DO NOTHING;

INSERT INTO resultado (id_resultado, activo, cumplimiento, puntaje_total, id_cuestionario)
VALUES
    (1, TRUE, TRUE,  8.83, 1),
    (2, TRUE, TRUE,  8.17, 2),
    (3, TRUE, FALSE, 7.67, 3),
    (4, TRUE, TRUE,  9.17, 5)
ON CONFLICT (id_cuestionario) DO NOTHING;

INSERT INTO resultado_competencia (id_resultado_competencia, puntaje_obtenido, cumple_minimo, id_resultado, id_competencia)
VALUES
    (1, 9.0, TRUE,  1, (SELECT id_competencia FROM competencia WHERE nombre = 'DESARROLLO BACKEND JAVA')),
    (2, 8.5, TRUE,  1, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    (3, 9.0, TRUE,  1, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD')),
    (4, 8.0, TRUE,  2, (SELECT id_competencia FROM competencia WHERE nombre = 'DESARROLLO BACKEND JAVA')),
    (5, 7.5, TRUE,  2, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    (6, 9.0, TRUE,  2, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD')),
    (7, 8.5, TRUE,  3, (SELECT id_competencia FROM competencia WHERE nombre = 'DESARROLLO BACKEND JAVA')),
    (8, 6.0, FALSE, 3, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    (9, 8.5, TRUE,  3, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD')),
    (10, 9.5, TRUE, 4, (SELECT id_competencia FROM competencia WHERE nombre = 'DESARROLLO BACKEND JAVA')),
    (11, 9.0, TRUE, 4, (SELECT id_competencia FROM competencia WHERE nombre = 'GESTIÓN DE PROYECTOS')),
    (12, 9.0, TRUE, 4, (SELECT id_competencia FROM competencia WHERE nombre = 'LEALTAD'))
ON CONFLICT (id_resultado_competencia) DO NOTHING;

SELECT setval('empresa_id_empresa_seq', COALESCE((SELECT MAX(id_empresa) FROM empresa), 1));
SELECT setval('competencia_requerida_id_competencia_requerida_seq', COALESCE((SELECT MAX(id_competencia_requerida) FROM competencia_requerida), 1));
SELECT setval('consultor_id_consultor_seq', COALESCE((SELECT MAX(id_consultor) FROM consultor), 1));
SELECT setval('evaluacion_id_evaluacion_seq', COALESCE((SELECT MAX(id_evaluacion) FROM evaluacion), 1));
SELECT setval('cuestionario_id_cuestionario_seq', COALESCE((SELECT MAX(id_cuestionario) FROM cuestionario), 1));
SELECT setval('resultado_id_resultado_seq', COALESCE((SELECT MAX(id_resultado) FROM resultado), 1));
SELECT setval('resultado_competencia_id_resultado_competencia_seq', COALESCE((SELECT MAX(id_resultado_competencia) FROM resultado_competencia), 1));

-- ============================================================================
-- DATOS DE PRUEBA: CONJUNTOS DE OPCIONES Y PREGUNTAS (CU 021/024/029)
-- ============================================================================

INSERT INTO conjunto_opciones (nombre, descripcion, activo)
VALUES
    ('VERDADERO / FALSO', 'CONJUNTO DE OPCIONES VERDADERO Y FALSO', TRUE),
    ('ESCALA DE CALIDAD', 'ESCALA DE CALIDAD DE CINCO NIVELES', TRUE),
    ('ESCALA DE FRECUENCIA', 'ESCALA DE FRECUENCIA DE CUATRO NIVELES', TRUE),
    ('SI / NO', 'CONJUNTO DE OPCIONES SÍ Y NO', TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO item_conjunto (orden, descripcion, id_conjunto_opciones)
VALUES
    (1, 'VERDADERO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'VERDADERO / FALSO' AND activo)),
    (2, 'FALSO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'VERDADERO / FALSO' AND activo)),
    (1, 'MALO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    (2, 'REGULAR', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    (3, 'BUENO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    (4, 'MUY BUENO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    (5, 'EXCELENTE', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    (1, 'NUNCA', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    (2, 'A VECES', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    (3, 'CASI SIEMPRE', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    (4, 'SIEMPRE', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    (1, 'SÍ', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'SI / NO' AND activo)),
    (2, 'NO', (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'SI / NO' AND activo))
ON CONFLICT DO NOTHING;

INSERT INTO pregunta (nombre, enunciado, descripcion, tipo, activo, id_factor, id_conjunto_opciones)
VALUES
    ('WBS EN LA DEFINICIÓN DEL ALCANCE', 'LA WBS FORMA PARTE DE LA DEFINICIÓN DEL ALCANCE DEL PROYECTO.', 'SE EVALÚA SI LA ESTRUCTURA DE DESGLOSE DEL TRABAJO SE ELABORA AL DEFINIR EL ALCANCE.', 'VERDADERO_FALSO', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'GESTIÓN DEL ALCANCE'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'VERDADERO / FALSO' AND activo)),
    ('LÍNEA BASE DE REQUERIMIENTOS', '¿SE DEFINE UNA LÍNEA BASE DE REQUERIMIENTOS AL DEFINIR EL ALCANCE?', NULL, 'OPCION_MULTIPLE', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'GESTIÓN DEL ALCANCE'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'SI / NO' AND activo)),
    ('VALOR GANADO Y COSTO FINAL', 'EL VALOR GANADO PERMITE PREDECIR EL COSTO FINAL DEL PROYECTO.', 'SE EVALÚA EL USO DE LA METODOLOGÍA DE VALOR GANADO PARA ANTICIPAR DESVÍOS DE COSTO.', 'VERDADERO_FALSO', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'GESTIÓN DEL TIEMPO'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'VERDADERO / FALSO' AND activo)),
    ('ACTUALIZACIÓN DEL CRONOGRAMA', '¿CON QUÉ FRECUENCIA SE ACTUALIZA EL CRONOGRAMA CON EL AVANCE REAL?', NULL, 'ESCALA', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'GESTIÓN DEL TIEMPO'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    ('COHERENCIA ENTRE DISCURSO Y ACCIÓN', '¿CÓMO EVALÚA LA COHERENCIA ENTRE LO QUE USTED DICE Y LO QUE HACE?', 'SE CONSIDERA LA CONSISTENCIA ENTRE LOS COMPROMISOS ASUMIDOS Y LA CONDUCTA OBSERVADA.', 'ESCALA', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'CREDIBILIDAD'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE CALIDAD' AND activo)),
    ('INFORMA RIESGOS A TIEMPO', 'INFORMO A TIEMPO LOS RIESGOS Y DESVÍOS DEL PROYECTO A MIS PARES Y SUPERIORES.', 'SE EVALÚA LA TRANSPARENCIA EN LA COMUNICACIÓN DE PROBLEMAS.', 'VERDADERO_FALSO', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'CREDIBILIDAD'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'VERDADERO / FALSO' AND activo)),
    ('ANTEPONE EL OBJETIVO DEL EQUIPO', '¿CON QUÉ FRECUENCIA ANTEPONE LOS OBJETIVOS DEL EQUIPO A SUS INTERESES INDIVIDUALES?', 'SE EVALÚA LA RESPONSABILIDAD SOBRE LOS RESULTADOS COLECTIVOS.', 'ESCALA', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'COMPROMISO'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'ESCALA DE FRECUENCIA' AND activo)),
    ('PARTICIPACIÓN EN PROYECTOS ESTRATÉGICOS', '¿SE OFRECE PARA PARTICIPAR EN PROYECTOS ESTRATÉGICOS DE LA ORGANIZACIÓN?', NULL, 'OPCION_MULTIPLE', TRUE,
        (SELECT id_factor FROM factor WHERE nombre = 'COMPROMISO'),
        (SELECT id_conjunto_opciones FROM conjunto_opciones WHERE nombre = 'SI / NO' AND activo))
ON CONFLICT DO NOTHING;

INSERT INTO opcion_respuesta (texto, orden, puntaje, activo, id_pregunta)
VALUES
    -- WBS EN LA DEFINICIÓN DEL ALCANCE (VERDADERO / FALSO)
    ('VERDADERO', 1, 10, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'WBS EN LA DEFINICIÓN DEL ALCANCE' AND f.nombre = 'GESTIÓN DEL ALCANCE' AND p.activo)),
    ('FALSO', 2, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'WBS EN LA DEFINICIÓN DEL ALCANCE' AND f.nombre = 'GESTIÓN DEL ALCANCE' AND p.activo)),
    -- LÍNEA BASE DE REQUERIMIENTOS (SI / NO)
    ('SÍ', 1, 10, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'LÍNEA BASE DE REQUERIMIENTOS' AND f.nombre = 'GESTIÓN DEL ALCANCE' AND p.activo)),
    ('NO', 2, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'LÍNEA BASE DE REQUERIMIENTOS' AND f.nombre = 'GESTIÓN DEL ALCANCE' AND p.activo)),
    -- VALOR GANADO Y COSTO FINAL (VERDADERO / FALSO)
    ('VERDADERO', 1, 10, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'VALOR GANADO Y COSTO FINAL' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    ('FALSO', 2, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'VALOR GANADO Y COSTO FINAL' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    -- ACTUALIZACIÓN DEL CRONOGRAMA (ESCALA DE FRECUENCIA)
    ('NUNCA', 1, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ACTUALIZACIÓN DEL CRONOGRAMA' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    ('A VECES', 2, 2, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ACTUALIZACIÓN DEL CRONOGRAMA' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    ('CASI SIEMPRE', 3, 3, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ACTUALIZACIÓN DEL CRONOGRAMA' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    ('SIEMPRE', 4, 5, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ACTUALIZACIÓN DEL CRONOGRAMA' AND f.nombre = 'GESTIÓN DEL TIEMPO' AND p.activo)),
    -- COHERENCIA ENTRE DISCURSO Y ACCIÓN (ESCALA DE CALIDAD)
    ('MALO', 1, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'COHERENCIA ENTRE DISCURSO Y ACCIÓN' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    ('REGULAR', 2, 1, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'COHERENCIA ENTRE DISCURSO Y ACCIÓN' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    ('BUENO', 3, 2, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'COHERENCIA ENTRE DISCURSO Y ACCIÓN' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    ('MUY BUENO', 4, 3, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'COHERENCIA ENTRE DISCURSO Y ACCIÓN' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    ('EXCELENTE', 5, 4, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'COHERENCIA ENTRE DISCURSO Y ACCIÓN' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    -- INFORMA RIESGOS A TIEMPO (VERDADERO / FALSO)
    ('VERDADERO', 1, 10, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'INFORMA RIESGOS A TIEMPO' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    ('FALSO', 2, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'INFORMA RIESGOS A TIEMPO' AND f.nombre = 'CREDIBILIDAD' AND p.activo)),
    -- ANTEPONE EL OBJETIVO DEL EQUIPO (ESCALA DE FRECUENCIA)
    ('NUNCA', 1, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ANTEPONE EL OBJETIVO DEL EQUIPO' AND f.nombre = 'COMPROMISO' AND p.activo)),
    ('A VECES', 2, 2, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ANTEPONE EL OBJETIVO DEL EQUIPO' AND f.nombre = 'COMPROMISO' AND p.activo)),
    ('CASI SIEMPRE', 3, 3, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ANTEPONE EL OBJETIVO DEL EQUIPO' AND f.nombre = 'COMPROMISO' AND p.activo)),
    ('SIEMPRE', 4, 5, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'ANTEPONE EL OBJETIVO DEL EQUIPO' AND f.nombre = 'COMPROMISO' AND p.activo)),
    -- PARTICIPACIÓN EN PROYECTOS ESTRATÉGICOS (SI / NO)
    ('SÍ', 1, 10, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'PARTICIPACIÓN EN PROYECTOS ESTRATÉGICOS' AND f.nombre = 'COMPROMISO' AND p.activo)),
    ('NO', 2, 0, TRUE, (SELECT p.id_pregunta FROM pregunta p JOIN factor f ON f.id_factor = p.id_factor WHERE p.nombre = 'PARTICIPACIÓN EN PROYECTOS ESTRATÉGICOS' AND f.nombre = 'COMPROMISO' AND p.activo))
ON CONFLICT DO NOTHING;
