-- ============================================================================
-- DATOS INICIALES DE PRUEBA (SEED) - CAPIT@L HUMANO
-- ============================================================================

-- 1. Tipos base y estados
INSERT INTO tipo_competencia (id_tipo_competencia, nombre) VALUES
(1, 'TECNICA'),
(2, 'ACTITUDINAL');

INSERT INTO tipo_pregunta (id_tipo_pregunta, nombre) VALUES
(1, 'VERDADERO_FALSO'),
(2, 'ESCALA');

INSERT INTO estado_cuestionario (id_estado_cuestionario, nombre) VALUES
(1, 'ACTIVO'),
(2, 'EN_CURSO'),
(3, 'COMPLETADO'),
(4, 'INCOMPLETO'),
(5, 'SIN_CONTESTAR');

INSERT INTO configuracion_sistema (id_configuracion_sistema, instrucciones_cuestionario, tiempo_maximo_minutos, cantidad_accesos_maximos) VALUES
(1, 'Lea atentamente cada pregunta y seleccione una única respuesta. Una vez confirmado un bloque no podrá retroceder.', 60, 3);

-- 2. Consultores
INSERT INTO consultor (id_consultor, nombre_usuario, contrasenia, tipo_acceso) VALUES
(1, 'ADMIN', 'admin123', 'CONSULTOR'),
(2, 'FAGUIRRE', 'utn2026', 'CONSULTOR');

-- 3. Empresas (para seleccionar en CU 009 y filtrar en CU 008 / CU 028)
INSERT INTO empresa (id_empresa, nombre) VALUES
(1, 'MERCADO LIBRE'),
(2, 'GLOBANT'),
(3, 'ACCENTURE'),
(4, 'BANCO SANTA FE');

-- 4. Competencias (para asociar en CU 009)
INSERT INTO competencia (id_competencia, codigo, nombre, descripcion, activo, tecnologia, comportamiento, id_tipo_competencia) VALUES
(1, 'COMP-01', 'DESARROLLO BACKEND JAVA', 'Diseño y construcción de APIs REST con Spring Boot y bases relacionales.', TRUE, 'JAVA / SPRING BOOT', NULL, 1),
(2, 'COMP-02', 'ARQUITECTURA DE SOFTWARE', 'Aplicación de patrones de diseño, principios SOLID y modelado.', TRUE, 'ARQUITECTURA OO', NULL, 1),
(3, 'COMP-03', 'GESTION DE PROYECTOS', 'Planificación, alcance, estimación y seguimiento de proyectos TIC.', TRUE, 'METODOLOGIAS AGILES', NULL, 1),
(4, 'COMP-04', 'TRABAJO EN EQUIPO', 'Colaboración efectiva y comunicación en equipos multidisciplinarios.', TRUE, NULL, 'COLABORACION', 2),
(5, 'COMP-05', 'LEALTAD Y COMPROMISO', 'Integridad profesional, confidencialidad y responsabilidad.', TRUE, NULL, 'COMPROMISO', 2);

-- 5. Factores de ejemplo
INSERT INTO factor (id_factor, codigo, nombre, descripcion, nro_orden, activo, id_competencia) VALUES
(1, 'FAC-01', 'PERSISTENCIA Y SQL', 'Manejo de JDBC, transacciones y consultas SQL.', 1, TRUE, 1),
(2, 'FAC-02', 'APIS REST', 'Diseño de endpoints, códigos HTTP y serialización.', 2, TRUE, 1),
(3, 'FAC-03', 'PATRONES DE DISEÑO', 'Uso correcto de patrones creacionales, estructurales y de comportamiento.', 1, TRUE, 2),
(4, 'FAC-04', 'COMUNICACION ASERTIVA', 'Claridad al transmitir ideas técnicas.', 1, TRUE, 4);

-- 6. Puestos (para probar búsqueda en CU 008 y emisión en CU 028)
INSERT INTO puesto (codigo, nombre, descripcion, activo, id_empresa) VALUES
('DEV-SR-01', 'DESARROLLADOR JAVA SENIOR', 'Desarrollador backend para plataforma de pagos.', TRUE, 1),
('ARQ-TIC-02', 'ARQUITECTO DE SOLUCIONES', 'Diseño de arquitectura empresarial en la nube.', TRUE, 2),
('PM-JR-03', 'ANALISTA FUNCIONAL', 'Relevamiento de requerimientos y gestión de proyectos.', TRUE, 4);

-- Competencias requeridas para DEV-SR-01 (puntajes mínimos sobre 10)
INSERT INTO competencia_requerida (codigo_puesto, id_competencia, puntaje_minimo) VALUES
('DEV-SR-01', 1, 7.50), -- Desarrollo Backend Java: mínimo 7.50
('DEV-SR-01', 2, 7.00), -- Arquitectura de Software: mínimo 7.00
('DEV-SR-01', 4, 6.00); -- Trabajo en Equipo: mínimo 6.00

-- Competencias requeridas para ARQ-TIC-02
INSERT INTO competencia_requerida (codigo_puesto, id_competencia, puntaje_minimo) VALUES
('ARQ-TIC-02', 2, 8.50),
('ARQ-TIC-02', 3, 7.50);

-- 7. Candidatos
INSERT INTO candidato (nro_candidato, apellido, nombre, genero, tipo_documento, nro_documento, eliminado, fecha_nacimiento, escolaridad, nacionalidad, email) VALUES
(1001, 'GOMEZ', 'LAUTARO', 'H', 'DNI', '44123456', FALSE, '2002-05-14', 'UNIVERSITARIO', 'ARGENTINA', 'lgomez@mail.com'),
(1002, 'FERNANDEZ', 'VALENTINA', 'M', 'DNI', '43987654', FALSE, '2001-11-20', 'UNIVERSITARIO', 'ARGENTINA', 'vfernandez@mail.com'),
(1003, 'RODRIGUEZ', 'MARTIN', 'H', 'DNI', '42555666', FALSE, '2000-03-08', 'UNIVERSITARIO', 'ARGENTINA', 'mrodriguez@mail.com'),
(1004, 'PEREZ', 'CAMILA', 'M', 'DNI', '45111222', FALSE, '2003-08-30', 'TERCIARIO', 'ARGENTINA', 'cperez@mail.com'),
(1005, 'SOSA', 'JOAQUIN', 'H', 'DNI', '41888999', FALSE, '1999-01-19', 'UNIVERSITARIO', 'ARGENTINA', 'jsosa@mail.com'),
(1006, 'LOPEZ', 'SOFIA', 'M', 'DNI', '44777888', FALSE, '2002-09-12', 'UNIVERSITARIO', 'ARGENTINA', 'slopez@mail.com');

-- 8. Evaluaciones para DEV-SR-01 (para probar filtro por evaluación o TODAS en CU 028)
INSERT INTO evaluacion (id_evaluacion, nombre, fecha_creacion, codigo_puesto, id_consultor) VALUES
(1, 'BUSQUEDA Q4 2026 - TANDA 1', '2026-11-15 10:00:00', 'DEV-SR-01', 1),
(2, 'BUSQUEDA Q4 2026 - TANDA 2', '2026-12-01 09:30:00', 'DEV-SR-01', 2);

-- 9. Cuestionarios de los candidatos en DEV-SR-01
-- Candidato 1001: COMPLETADO y APROBADO (Puntaje total: 8.83 -> 1° puesto en orden de mérito)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(1, '2026-11-16 14:00:00', '2026-11-16 14:42:00', '2026-11-16 14:00:00', '2026-11-16 14:42:00', 'AB12CD34', 1, 1, 1001, 3, 1);

-- Candidato 1002: COMPLETADO y APROBADO (Puntaje total: 8.17 -> 2° puesto en orden de mérito)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(2, '2026-11-17 09:15:00', '2026-11-17 10:05:00', '2026-11-17 09:40:00', '2026-11-17 10:05:00', 'XY98ZW76', 2, 1, 1002, 3, 1);

-- Candidato 1003: COMPLETADO pero NO ALCANZÓ MÍNIMO en Arquitectura (6.00 < 7.00 -> fuera del orden de mérito, agrupado en COMPLETADO no calificado)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(3, '2026-11-18 11:00:00', '2026-11-18 11:50:00', '2026-11-18 11:00:00', '2026-11-18 11:50:00', 'MN45OP67', 1, 1, 1003, 3, 1);

-- Candidato 1004: INCOMPLETO (superó tiempo o accesos -> agrupado en INCOMPLETO, sin puntaje)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(4, '2026-11-19 16:00:00', NULL, '2026-11-19 16:35:00', '2026-11-19 17:00:00', 'QR11ST22', 2, 1, 1004, 4, 1);

-- Candidato 1005: COMPLETADO y APROBADO en Tanda 2 (Puntaje total: 9.17 -> 1° puesto si se elige TODAS las evaluaciones)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(5, '2026-12-02 10:00:00', '2026-12-02 10:38:00', '2026-12-02 10:00:00', '2026-12-02 10:38:00', 'UV33WX44', 1, 2, 1005, 3, 1);

-- Candidato 1006: ACTIVO (todavía no ingresó -> agrupado en ACTIVO, sin puntaje)
INSERT INTO cuestionario (id_cuestionario, fecha_inicio, fecha_fin, ultimo_ingreso, fecha_cambio_estado, clave_ingreso, cant_accesos, id_evaluacion, nro_candidato, id_estado_cuestionario, id_configuracion_sistema) VALUES
(6, NULL, NULL, NULL, '2026-12-01 09:30:00', 'YZ55AA66', 0, 2, 1006, 1, 1);

-- 10. Resultados de los cuestionarios completados (IDs 1, 2, 3 y 5)
INSERT INTO resultado (id_resultado, activo, cumplimiento, puntaje_total, id_cuestionario) VALUES
(1, TRUE, TRUE,  8.83, 1), -- Lautaro Gomez (Cumple todo)
(2, TRUE, TRUE,  8.17, 2), -- Valentina Fernandez (Cumple todo)
(3, TRUE, FALSE, 7.67, 3), -- Martin Rodriguez (No cumple Arquitectura)
(4, TRUE, TRUE,  9.17, 5); -- Joaquin Sosa (Cumple todo)

-- Detalle por competencia para Lautaro Gomez (id_resultado = 1)
INSERT INTO resultado_competencia (puntaje_obtenido, cumple_minimo, id_resultado, id_competencia) VALUES
(9.00, TRUE, 1, 1),
(8.50, TRUE, 1, 2),
(9.00, TRUE, 1, 4);

-- Detalle por competencia para Valentina Fernandez (id_resultado = 2)
INSERT INTO resultado_competencia (puntaje_obtenido, cumple_minimo, id_resultado, id_competencia) VALUES
(8.00, TRUE, 2, 1),
(7.50, TRUE, 2, 2),
(9.00, TRUE, 2, 4);

-- Detalle por competencia para Martin Rodriguez (id_resultado = 3)
INSERT INTO resultado_competencia (puntaje_obtenido, cumple_minimo, id_resultado, id_competencia) VALUES
(8.50, TRUE, 3, 1),
(6.00, FALSE, 3, 2), -- Reprobó Arquitectura (mínimo era 7.00)
(8.50, TRUE, 3, 4);

-- Detalle por competencia para Joaquin Sosa (id_resultado = 4)
INSERT INTO resultado_competencia (puntaje_obtenido, cumple_minimo, id_resultado, id_competencia) VALUES
(9.50, TRUE, 4, 1),
(9.00, TRUE, 4, 2),
(9.00, TRUE, 4, 4);

-- Ajustar secuencias SERIAL para evitar choque de IDs al insertar desde la app
SELECT setval('empresa_id_empresa_seq', (SELECT MAX(id_empresa) FROM empresa));
SELECT setval('tipo_competencia_id_tipo_competencia_seq', (SELECT MAX(id_tipo_competencia) FROM tipo_competencia));
SELECT setval('competencia_id_competencia_seq', (SELECT MAX(id_competencia) FROM competencia));
SELECT setval('factor_id_factor_seq', (SELECT MAX(id_factor) FROM factor));
SELECT setval('consultor_id_consultor_seq', (SELECT MAX(id_consultor) FROM consultor));
SELECT setval('evaluacion_id_evaluacion_seq', (SELECT MAX(id_evaluacion) FROM evaluacion));
SELECT setval('cuestionario_id_cuestionario_seq', (SELECT MAX(id_cuestionario) FROM cuestionario));
SELECT setval('resultado_id_resultado_seq', (SELECT MAX(id_resultado) FROM resultado));