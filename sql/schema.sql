-- =============================================================
-- Base de datos: db_bootcamp
-- Microservicio: ms-bootcamp
-- =============================================================

CREATE DATABASE IF NOT EXISTS db_bootcamp;
USE db_bootcamp;

CREATE TABLE IF NOT EXISTS bootcamp (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre            VARCHAR(100)  NOT NULL UNIQUE,
    descripcion       VARCHAR(255)  NOT NULL,
    fecha_lanzamiento DATE          NOT NULL,
    duracion_semanas  INT           NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS capacidad_bootcamp (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_capacidad   BIGINT NOT NULL,
    id_bootcamp    BIGINT NOT NULL,
    CONSTRAINT fk_capboot_bootcamp FOREIGN KEY (id_bootcamp) REFERENCES bootcamp(id) ON DELETE CASCADE,
    CONSTRAINT uk_capboot UNIQUE (id_capacidad, id_bootcamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
