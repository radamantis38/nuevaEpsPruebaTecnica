-- =====================================================================
--  Nueva EPS - Solicitudes de medicamentos
--  Script de creación de la base de datos (MySQL 8)
--  Docker lo ejecuta automáticamente la primera vez que se crea el volumen.
-- =====================================================================
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS eps_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eps_db;

-- ---------------------------------------------------------------------
-- usuarios: administrada por el servicio authentication
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    password        VARCHAR(100) NOT NULL COMMENT 'Hash BCrypt',
    fecha_creacion  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_email UNIQUE (email)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- medicamentos: catálogo, administrado por el servicio eps-services
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS medicamentos (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    codigo          VARCHAR(20)  NOT NULL,
    nombre          VARCHAR(150) NOT NULL,
    presentacion    VARCHAR(150) NOT NULL,
    tipo            VARCHAR(10)  NOT NULL COMMENT 'POS | NO_POS',
    CONSTRAINT pk_medicamentos PRIMARY KEY (id),
    CONSTRAINT uk_medicamentos_codigo UNIQUE (codigo),
    CONSTRAINT ck_medicamentos_tipo CHECK (tipo IN ('POS', 'NO_POS'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- solicitudes: administrada por el servicio eps-services
-- numero_orden, direccion, telefono y correo son obligatorios solo
-- cuando el medicamento es NO POS (regla validada en la aplicación).
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS solicitudes (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id      BIGINT       NOT NULL,
    medicamento_id  BIGINT       NOT NULL,
    numero_orden    VARCHAR(50)  NULL,
    direccion       VARCHAR(200) NULL,
    telefono        VARCHAR(20)  NULL,
    correo          VARCHAR(150) NULL,
    fecha_creacion  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_solicitudes PRIMARY KEY (id),
    CONSTRAINT fk_solicitudes_usuario     FOREIGN KEY (usuario_id)     REFERENCES usuarios (id),
    CONSTRAINT fk_solicitudes_medicamento FOREIGN KEY (medicamento_id) REFERENCES medicamentos (id),
    INDEX idx_solicitudes_usuario_fecha (usuario_id, fecha_creacion)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Datos iniciales: catálogo de medicamentos
-- ---------------------------------------------------------------------
INSERT IGNORE INTO medicamentos (codigo, nombre, presentacion, tipo) VALUES
('MED-001', 'Acetaminofén 500 mg',         'Tableta - caja x 20',        'POS'),
('MED-002', 'Ibuprofeno 400 mg',           'Tableta - caja x 30',        'POS'),
('MED-003', 'Amoxicilina 500 mg',          'Cápsula - caja x 21',        'POS'),
('MED-004', 'Losartán 50 mg',              'Tableta - caja x 30',        'POS'),
('MED-005', 'Metformina 850 mg',           'Tableta - caja x 30',        'POS'),
('MED-006', 'Omeprazol 20 mg',             'Cápsula - caja x 30',        'POS'),
('MED-007', 'Salbutamol 100 mcg',          'Inhalador x 200 dosis',      'POS'),
('MED-008', 'Loratadina 10 mg',            'Tableta - caja x 10',        'POS'),
('MED-101', 'Adalimumab 40 mg',            'Jeringa prellenada x 2',     'NO_POS'),
('MED-102', 'Rivaroxabán 20 mg',           'Tableta - caja x 28',        'NO_POS'),
('MED-103', 'Sitagliptina 100 mg',         'Tableta - caja x 28',        'NO_POS'),
('MED-104', 'Insulina glargina 100 UI/ml', 'Lapicero prellenado x 3 ml', 'NO_POS'),
('MED-105', 'Esomeprazol 40 mg',           'Tableta - caja x 14',        'NO_POS');

-- ---------------------------------------------------------------------
-- Usuario de aplicación (creado por Docker con MYSQL_USER)
-- ---------------------------------------------------------------------
GRANT SELECT, INSERT, UPDATE, DELETE ON eps_db.* TO 'eps_user'@'%';
FLUSH PRIVILEGES;
