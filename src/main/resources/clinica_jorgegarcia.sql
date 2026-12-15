-- ============================================================
--  TAREA 2 - Acceso a Datos (2º DAM) - Gestión de una clínica
--  Base de datos: clinica_jorgegarcia  (MySQL 8.0.16+ o MariaDB 10.5+)
--  Importar con:  mysql -u root -p < clinica_jorgegarcia.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS clinica_jorgegarcia
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE clinica_jorgegarcia;

-- ------------------------------------------------------------
--  ESPECIALIDADES (8 fijas, identificadas y con nombre único)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS especialidad (
    id      INT          NOT NULL,
    nombre  VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_especialidad_nombre (nombre)
) ENGINE=InnoDB;

INSERT IGNORE INTO especialidad (id, nombre) VALUES
    (1, 'Odontología'),
    (2, 'Fisioterapia'),
    (3, 'Ginecología'),
    (4, 'Cirugía plástica'),
    (5, 'Digestivo'),
    (6, 'Cirugía pediátrica'),
    (7, 'Radiología'),
    (8, 'Geriatría');

-- ------------------------------------------------------------
--  EMPLEADOS (datos comunes + credenciales de acceso)
--  El tipo decide en qué tabla de subtipo están sus datos propios.
--  Nadie tiene varios roles: el tipo es único por empleado.
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS empleado (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(60)   NOT NULL,
    apellidos  VARCHAR(100)  NOT NULL,
    telefono   VARCHAR(20)   NOT NULL,
    email      VARCHAR(100)  NOT NULL,
    nif        VARCHAR(12)   NOT NULL,
    direccion  VARCHAR(150)  NOT NULL,
    usuario    VARCHAR(50)   NOT NULL,
    password   VARCHAR(100)  NOT NULL,
    tipo       ENUM('SECRETARIO','ENFERMERO','CIRUJANO') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_empleado_nif (nif),
    UNIQUE KEY uq_empleado_usuario (usuario),
    CONSTRAINT ck_empleado_usuario CHECK (CHAR_LENGTH(usuario) > 0 AND usuario NOT LIKE '% %'),
    CONSTRAINT ck_empleado_password CHECK (CHAR_LENGTH(password) > 0 AND password NOT LIKE '% %')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS secretario (
    empleado_id        BIGINT NOT NULL,
    anios_experiencia  INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (empleado_id),
    CONSTRAINT fk_secretario_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_secretario_anios CHECK (anios_experiencia >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS enfermero (
    empleado_id  BIGINT  NOT NULL,
    categoria    CHAR(1) NOT NULL,
    PRIMARY KEY (empleado_id),
    CONSTRAINT fk_enfermero_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE CASCADE,
    CONSTRAINT ck_enfermero_categoria CHECK (categoria IN ('A','B','C'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cirujano (
    empleado_id  BIGINT NOT NULL,
    PRIMARY KEY (empleado_id),
    CONSTRAINT fk_cirujano_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Un cirujano es experto en una o varias especialidades (mínimo 1: se valida en la aplicación)
CREATE TABLE IF NOT EXISTS cirujano_especialidad (
    cirujano_id      BIGINT NOT NULL,
    especialidad_id  INT    NOT NULL,
    PRIMARY KEY (cirujano_id, especialidad_id),
    CONSTRAINT fk_ce_cirujano FOREIGN KEY (cirujano_id)
        REFERENCES cirujano (empleado_id) ON DELETE CASCADE,
    CONSTRAINT fk_ce_especialidad FOREIGN KEY (especialidad_id)
        REFERENCES especialidad (id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
--  EMPLEADOS DE PARTIDA (los de la tarea 1, para poder entrar nada más arrancar)
--  INSERT IGNORE: se puede volver a importar el script sin duplicar nada.
--  NIF, teléfono, email y dirección son datos de prueba inventados.
-- ------------------------------------------------------------
INSERT IGNORE INTO empleado (nombre, apellidos, telefono, email, nif, direccion, usuario, password, tipo) VALUES
    ('Luis',     'de Blas',   '600000001', 'luis@clinica.es',     '10000001S', 'Calle Mayor 1, Gijón', 'luisdbb', 'miP@ss',    'SECRETARIO'),
    ('Camila',   'Sánchez',   '600000002', 'camila@clinica.es',   '10000002Q', 'Calle Mayor 2, Gijón', 'camila',  'cam1las',   'SECRETARIO'),
    ('Patricia', 'González',  '600000003', 'patricia@clinica.es', '10000003V', 'Calle Mayor 3, Gijón', 'patrigc', 'patri',     'ENFERMERO'),
    ('Alberto',  'García',    '600000004', 'alberto@clinica.es',  '10000004H', 'Calle Mayor 4, Gijón', 'alberto', 'alberto',   'ENFERMERO'),
    ('Michael',  'Lays',      '600000005', 'michael@clinica.es',  '10000005L', 'Calle Mayor 5, Gijón', 'michael', 'Michael_33','ENFERMERO'),
    ('Sonya',    'Ladowick',  '600000006', 'sonya@clinica.es',    '10000006C', 'Calle Mayor 6, Gijón', 'sonya',   'sonya',     'ENFERMERO');

INSERT IGNORE INTO secretario (empleado_id, anios_experiencia)
    SELECT id, 0 FROM empleado WHERE usuario IN ('luisdbb', 'camila');

INSERT IGNORE INTO enfermero (empleado_id, categoria)
    SELECT id, 'A' FROM empleado WHERE usuario IN ('patrigc', 'alberto', 'michael', 'sonya');

-- ------------------------------------------------------------
--  PACIENTES E HISTORIAL
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS paciente (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    nombre_completo   VARCHAR(160)  NOT NULL,
    fecha_nacimiento  DATE          NOT NULL,
    telefono          VARCHAR(20)   NOT NULL,
    email             VARCHAR(100)  NOT NULL,
    direccion         VARCHAR(150)  NOT NULL,
    nif               VARCHAR(12)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_paciente_nif (nif)
) ENGINE=InnoDB;

-- Cada paciente tiene un único historial propio, con nº de historia único
CREATE TABLE IF NOT EXISTS historial (
    num_historia  BIGINT  NOT NULL AUTO_INCREMENT,
    paciente_id   BIGINT  NOT NULL,
    descripcion   TEXT    NULL,
    PRIMARY KEY (num_historia),
    UNIQUE KEY uq_historial_paciente (paciente_id),
    CONSTRAINT fk_historial_paciente FOREIGN KEY (paciente_id)
        REFERENCES paciente (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Alergias de un historial (puede no haber ninguna).
-- OJO (CU3): las alergias y los medicamentos NO se guardan en la BD, sino en ficheros.
-- Aquí solo se guarda el identificador de la alergia, sin clave foránea.
CREATE TABLE IF NOT EXISTS historial_alergia (
    historial_id  BIGINT NOT NULL,
    alergia_id    BIGINT NOT NULL,
    PRIMARY KEY (historial_id, alergia_id),
    CONSTRAINT fk_ha_historial FOREIGN KEY (historial_id)
        REFERENCES historial (num_historia) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
--  DATOS DE EJEMPLO (1/2): cirujanos, especialidades y pacientes
--  (NIF, teléfonos, emails y direcciones inventados)
--  Todo usa INSERT IGNORE: se puede volver a importar el script sin duplicar.
-- ------------------------------------------------------------
INSERT IGNORE INTO empleado (nombre, apellidos, telefono, email, nif, direccion, usuario, password, tipo) VALUES
    ('Carlos', 'Mendoza Ríos', '600000007', 'carlos@clinica.es', '10000007K', 'Calle Mayor 7, Gijón', 'carlos', 'carlos', 'CIRUJANO'),
    ('Laura', 'Navarro Soto', '600000008', 'laura@clinica.es', '10000008E', 'Calle Mayor 8, Gijón', 'laura', 'laura', 'CIRUJANO'),
    ('Sergio', 'Iglesias Campos', '600000009', 'sergio@clinica.es', '10000009T', 'Calle Mayor 9, Gijón', 'sergio', 'sergio', 'CIRUJANO');

INSERT IGNORE INTO cirujano (empleado_id)
    SELECT id FROM empleado WHERE usuario IN ('carlos', 'laura', 'sergio');

-- carlos: Odontología y Cirugía plástica; laura: Digestivo, Radiología y Geriatría;
-- sergio: Ginecología y Cirugía pediátrica
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 1 FROM empleado WHERE usuario = 'carlos';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 4 FROM empleado WHERE usuario = 'carlos';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 5 FROM empleado WHERE usuario = 'laura';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 7 FROM empleado WHERE usuario = 'laura';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 8 FROM empleado WHERE usuario = 'laura';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 3 FROM empleado WHERE usuario = 'sergio';
INSERT IGNORE INTO cirujano_especialidad (cirujano_id, especialidad_id)
    SELECT id, 6 FROM empleado WHERE usuario = 'sergio';

INSERT IGNORE INTO paciente (nombre_completo, fecha_nacimiento, telefono, email, direccion, nif) VALUES
    ('Marta Pérez Gil', '1985-03-12', '611000001', 'marta.perez.gil@mail.com', 'Calle Uría 10, Oviedo', '30000001C'),
    ('Javier Ruiz Torres', '1978-11-02', '611000002', 'javier.ruiz.torres@mail.com', 'Calle Corrida 22, Gijón', '30000002K'),
    ('Lucía Fernández Mora', '1992-07-25', '611000003', 'lucia.fernandez.mora@mail.com', 'Avenida Galicia 5, Oviedo', '30000003E'),
    ('Pablo Álvarez Díaz', '2001-01-30', '611000004', 'pablo.alvarez.diaz@mail.com', 'Calle Begoña 8, Gijón', '30000004T'),
    ('Elena Suárez Vega', '1969-09-18', '611000005', 'elena.suarez.vega@mail.com', 'Plaza Mayor 3, Avilés', '30000005R'),
    ('Andrés Molina Cabo', '1990-05-08', '611000006', 'andres.molina.cabo@mail.com', 'Calle Fruela 14, Oviedo', '30000006W'),
    ('Carmen Ortega Lobo', '1955-12-21', '611000007', 'carmen.ortega.lobo@mail.com', 'Calle Cabrales 31, Gijón', '30000007A'),
    ('Raúl Herrero Pino', '1983-04-14', '611000008', 'raul.herrero.pino@mail.com', 'Avenida de Castilla 2, Avilés', '30000008G'),
    ('Sofía Marín Cuesta', '2015-02-09', '611000009', 'sofia.marin.cuesta@mail.com', 'Calle Asturias 17, Mieres', '30000009M'),
    ('Ignacio Bravo Paz', '1948-08-30', '611000010', 'ignacio.bravo.paz@mail.com', 'Calle Jovellanos 6, Gijón', '30000010Y');

INSERT IGNORE INTO historial (paciente_id, descripcion)
    SELECT id, CASE nif
        WHEN '30000001C' THEN 'Sin antecedentes de interés. Revisión odontológica anual.'
        WHEN '30000002K' THEN 'Lesión antigua de rodilla derecha. Hipertensión controlada.'
        WHEN '30000003E' THEN 'Embarazo a término en 2021. Sin antecedentes quirúrgicos.'
        WHEN '30000004T' THEN 'Extracción previa de muelas del juicio superiores.'
        WHEN '30000005R' THEN 'Reflujo gastroesofágico crónico. Intolerancia a antiinflamatorios.'
        WHEN '30000006W' THEN 'Sin antecedentes quirúrgicos. Revisiones periódicas al día.'
        WHEN '30000007A' THEN 'Osteoporosis. Seguimiento geriátrico semestral.'
        WHEN '30000008G' THEN 'Fumador ocasional. Sin cirugías previas.'
        WHEN '30000009M' THEN 'Paciente pediátrica. Calendario de vacunación al día.'
        WHEN '30000010Y' THEN 'Diabetes tipo 2 controlada con dieta. Revisiones periódicas.'
    END FROM paciente WHERE nif IN ('30000001C', '30000002K', '30000003E', '30000004T', '30000005R', '30000006W', '30000007A', '30000008G', '30000009M', '30000010Y');

-- Alergias de los historiales. OJO (CU3): solo se guarda el id de la alergia; las alergias
-- viven en los ficheros src/main/resources/alergias (1 penicilina, 2 pirazolona, 3 AINE, 4 sulfamidas)
INSERT IGNORE INTO historial_alergia (historial_id, alergia_id)
    SELECT h.num_historia, v.alergia_id FROM historial h
    JOIN paciente p ON p.id = h.paciente_id
    JOIN (
        SELECT '30000001C' AS nif, 1 AS alergia_id
        UNION ALL
        SELECT '30000002K' AS nif, 2 AS alergia_id
        UNION ALL
        SELECT '30000002K' AS nif, 3 AS alergia_id
        UNION ALL
        SELECT '30000004T' AS nif, 4 AS alergia_id
        UNION ALL
        SELECT '30000005R' AS nif, 3 AS alergia_id
        UNION ALL
        SELECT '30000007A' AS nif, 3 AS alergia_id
        UNION ALL
        SELECT '30000007A' AS nif, 1 AS alergia_id
        UNION ALL
        SELECT '30000010Y' AS nif, 4 AS alergia_id
    ) v ON v.nif = p.nif;

-- ------------------------------------------------------------
--  TRATAMIENTOS Y CITAS
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tratamiento (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    paciente_id    BIGINT       NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    fecha_inicio   DATE         NOT NULL,
    consentimiento BOOLEAN      NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT fk_tratamiento_paciente FOREIGN KEY (paciente_id)
        REFERENCES paciente (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Las citas (revisiones e intervenciones) son propias de un tratamiento
CREATE TABLE IF NOT EXISTS cita (
    id              BIGINT   NOT NULL AUTO_INCREMENT,
    tratamiento_id  BIGINT   NOT NULL,
    fecha_hora      DATETIME NOT NULL,
    tipo            ENUM('REVISION','INTERVENCION') NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_cita_tratamiento FOREIGN KEY (tratamiento_id)
        REFERENCES tratamiento (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Datos propios de las intervenciones: duración y cirujanos participantes
CREATE TABLE IF NOT EXISTS intervencion (
    cita_id           BIGINT NOT NULL,
    duracion_minutos  INT    NOT NULL,
    PRIMARY KEY (cita_id),
    CONSTRAINT fk_intervencion_cita FOREIGN KEY (cita_id)
        REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT ck_intervencion_duracion CHECK (duracion_minutos > 0)
) ENGINE=InnoDB;

-- Una intervención lleva 1 o 2 cirujanos (el máximo de 2 lo controla el trigger;
-- el mínimo de 1 se valida en la aplicación)
CREATE TABLE IF NOT EXISTS intervencion_cirujano (
    cita_id      BIGINT NOT NULL,
    cirujano_id  BIGINT NOT NULL,
    PRIMARY KEY (cita_id, cirujano_id),
    CONSTRAINT fk_ic_intervencion FOREIGN KEY (cita_id)
        REFERENCES intervencion (cita_id) ON DELETE CASCADE,
    CONSTRAINT fk_ic_cirujano FOREIGN KEY (cirujano_id)
        REFERENCES cirujano (empleado_id)
) ENGINE=InnoDB;

-- En toda cita se realiza siempre una anotación, escrita por un enfermero.
-- En las revisiones solo se usa "texto". En las intervenciones, que tienen
-- además un enfermero de apoyo, se pueden rellenar material, desarrollo y pruebas.
CREATE TABLE IF NOT EXISTS anotacion (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    cita_id       BIGINT NOT NULL,
    enfermero_id  BIGINT NOT NULL,
    texto         TEXT   NOT NULL,
    material      TEXT   NULL,
    desarrollo    TEXT   NULL,
    pruebas       TEXT   NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_anotacion_cita (cita_id),
    CONSTRAINT fk_anotacion_cita FOREIGN KEY (cita_id)
        REFERENCES cita (id) ON DELETE CASCADE,
    CONSTRAINT fk_anotacion_enfermero FOREIGN KEY (enfermero_id)
        REFERENCES enfermero (empleado_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
--  TRIGGER: máximo 2 cirujanos por intervención
-- ------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_max_2_cirujanos;

DELIMITER $$
CREATE TRIGGER trg_max_2_cirujanos
BEFORE INSERT ON intervencion_cirujano
FOR EACH ROW
BEGIN
    IF (SELECT COUNT(*) FROM intervencion_cirujano WHERE cita_id = NEW.cita_id) >= 2 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Una intervención admite como máximo 2 cirujanos';
    END IF;
END$$
DELIMITER ;

-- ------------------------------------------------------------
--  DATOS DE EJEMPLO (2/2): tratamientos, citas, intervenciones y anotaciones
--  Van al final porque necesitan el trigger y todas las tablas ya creadas.
--  Tienen id explícito (o clave única) para poder reimportar sin duplicar.
-- ------------------------------------------------------------
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 1, id, 'Ortodoncia invisible', '2026-01-15', TRUE FROM paciente WHERE nif = '30000001C';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 2, id, 'Rehabilitación de rodilla', '2026-03-02', TRUE FROM paciente WHERE nif = '30000002K';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 3, id, 'Revisión ginecológica anual', '2026-05-10', TRUE FROM paciente WHERE nif = '30000003E';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 4, id, 'Extracción de cordales', '2026-09-14', TRUE FROM paciente WHERE nif = '30000004T';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 5, id, 'Tratamiento del reflujo gastroesofágico', '2026-02-20', TRUE FROM paciente WHERE nif = '30000005R';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 6, id, 'Valoración geriátrica integral', '2026-04-06', TRUE FROM paciente WHERE nif = '30000007A';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 7, id, 'Rinoplastia', '2026-10-05', TRUE FROM paciente WHERE nif = '30000008G';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 8, id, 'Hernia umbilical pediátrica', '2026-11-02', TRUE FROM paciente WHERE nif = '30000009M';
INSERT IGNORE INTO tratamiento (id, paciente_id, nombre, fecha_inicio, consentimiento)
    SELECT 9, id, 'Control radiológico de columna', '2026-06-18', FALSE FROM paciente WHERE nif = '30000010Y';

INSERT IGNORE INTO cita (id, tratamiento_id, fecha_hora, tipo) VALUES
    (1, 1, '2026-01-15 10:00', 'REVISION'),
    (2, 1, '2026-02-12 10:30', 'REVISION'),
    (3, 2, '2026-03-02 09:00', 'REVISION'),
    (4, 2, '2026-03-30 09:30', 'INTERVENCION'),
    (5, 3, '2026-05-10 12:00', 'REVISION'),
    (6, 4, '2026-09-14 16:00', 'REVISION'),
    (7, 4, '2026-09-28 16:30', 'INTERVENCION'),
    (8, 5, '2026-02-20 11:00', 'REVISION'),
    (9, 5, '2026-03-18 11:30', 'INTERVENCION'),
    (10, 6, '2026-04-06 10:00', 'REVISION'),
    (11, 7, '2026-10-05 13:00', 'REVISION'),
    (12, 7, '2026-11-20 08:30', 'INTERVENCION'),
    (13, 8, '2026-11-02 09:30', 'REVISION'),
    (14, 8, '2026-12-03 08:00', 'INTERVENCION'),
    (15, 9, '2026-06-18 17:00', 'REVISION');

INSERT IGNORE INTO intervencion (cita_id, duracion_minutos) VALUES
    (4, 90),
    (7, 45),
    (9, 120),
    (12, 150),
    (14, 60);

-- Cirujanos de cada intervención (el NOT EXISTS evita que el trigger salte al reimportar)
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 4, e.id FROM empleado e WHERE e.usuario = 'laura'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 4 AND ic.cirujano_id = e.id);
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 7, e.id FROM empleado e WHERE e.usuario = 'carlos'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 7 AND ic.cirujano_id = e.id);
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 9, e.id FROM empleado e WHERE e.usuario = 'laura'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 9 AND ic.cirujano_id = e.id);
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 9, e.id FROM empleado e WHERE e.usuario = 'carlos'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 9 AND ic.cirujano_id = e.id);
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 12, e.id FROM empleado e WHERE e.usuario = 'carlos'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 12 AND ic.cirujano_id = e.id);
INSERT INTO intervencion_cirujano (cita_id, cirujano_id)
    SELECT 14, e.id FROM empleado e WHERE e.usuario = 'sergio'
    AND NOT EXISTS (SELECT 1 FROM intervencion_cirujano ic WHERE ic.cita_id = 14 AND ic.cirujano_id = e.id);

-- Anotaciones (una por cita, escritas por un enfermero; la intervención 14 es futura y aún no tiene)
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 1, id, 'Se coloca el primer juego de alineadores. Sin molestias.' FROM empleado WHERE usuario = 'patrigc';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 2, id, 'Buen ajuste de los alineadores. Se entrega el segundo juego.' FROM empleado WHERE usuario = 'alberto';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 3, id, 'Valoración inicial: dolor al flexionar. Se pauta rehabilitación.' FROM empleado WHERE usuario = 'michael';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto, material, desarrollo, pruebas)
    SELECT 4, id, 'Se realiza artroscopia de rodilla.', 'Sutura, gasas estériles, suero fisiológico', 'Artroscopia sin incidencias; se limpia el menisco', 'Radiografía postoperatoria' FROM empleado WHERE usuario = 'sonya';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 5, id, 'Citología y ecografía sin hallazgos. Próxima revisión en un año.' FROM empleado WHERE usuario = 'patrigc';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 6, id, 'Exploración de los terceros molares. Se programa la extracción.' FROM empleado WHERE usuario = 'alberto';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto, material, desarrollo, pruebas)
    SELECT 7, id, 'Extracción de los cuatro cordales.', 'Fórceps, elevadores, anestesia local', 'Extracción sin complicaciones; se sutura', 'Ortopantomografía de control' FROM empleado WHERE usuario = 'sonya';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 8, id, 'Se confirma el reflujo. Se pauta inhibidor de la bomba de protones.' FROM empleado WHERE usuario = 'michael';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto, material, desarrollo, pruebas)
    SELECT 9, id, 'Fundoplicatura laparoscópica.', 'Trócares, endograpadora, material de laparoscopia', 'Cirugía por laparoscopia con dos cirujanos', 'Analítica y ecografía abdominal' FROM empleado WHERE usuario = 'patrigc';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 10, id, 'Test de marcha y de memoria normales. Se recomienda ejercicio suave.' FROM empleado WHERE usuario = 'alberto';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 11, id, 'Estudio previo a la cirugía. Firma del consentimiento informado.' FROM empleado WHERE usuario = 'sonya';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto, material, desarrollo, pruebas)
    SELECT 12, id, 'Rinoplastia cerrada.', 'Instrumental de rinoplastia, férula nasal', 'Se remodela el dorso nasal; se coloca férula', 'Control fotográfico' FROM empleado WHERE usuario = 'michael';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 13, id, 'Exploración de la hernia. Se programa la intervención.' FROM empleado WHERE usuario = 'patrigc';
INSERT IGNORE INTO anotacion (cita_id, enfermero_id, texto)
    SELECT 15, id, 'Radiografía de columna lumbar. Pendiente de la firma del consentimiento.' FROM empleado WHERE usuario = 'alberto';
