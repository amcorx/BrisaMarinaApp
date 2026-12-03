-- =====================================================================
-- Hotel Brisa Marina - Base de datos (MySQL 8)
-- Crea la base de datos brisamarina, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS brisamarina;
CREATE DATABASE brisamarina CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE brisamarina;

-- Catálogo de tipos de habitación
CREATE TABLE tipo_habitacion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_habitacion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_habitacion_descripcion UNIQUE (descripcion)
);

-- Habitaciones registradas.
-- vista, reserva_anticipada y desayuno_incluido se usan solo para Suite;
-- camas se usa solo para Estándar.
CREATE TABLE habitacion (
    id                    INT           NOT NULL AUTO_INCREMENT,
    id_tipo               INT           NOT NULL,
    codigo                VARCHAR(20)   NOT NULL,
    capacidad             INT           NOT NULL,
    superficie            DECIMAL(6,2)  NOT NULL,
    vista                 VARCHAR(40)   NULL,
    reserva_anticipada    BOOLEAN       NULL,
    desayuno_incluido     BOOLEAN       NULL,
    camas                 INT           NULL,
    CONSTRAINT pk_habitacion PRIMARY KEY (id),
    CONSTRAINT fk_habitacion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_habitacion (id_tipo),
    CONSTRAINT ck_habitacion_capacidad CHECK (capacidad BETWEEN 1 AND 6),
    CONSTRAINT ck_habitacion_superficie CHECK (superficie > 0),
    CONSTRAINT ck_habitacion_camas CHECK (camas > 0)
);

-- Datos iniciales
INSERT INTO tipo_habitacion (id_tipo, descripcion) VALUES (1, 'Suite');
INSERT INTO tipo_habitacion (id_tipo, descripcion) VALUES (2, 'Estándar');
