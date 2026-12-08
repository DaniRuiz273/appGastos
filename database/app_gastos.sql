-- ============================================================
--  appGastos · Esquema de la base de datos (MySQL 8)
--  Ejecutar completo en MySQL Workbench.
--  ATENCIÓN: borra y vuelve a crear la base de datos app_gastos.
-- ============================================================

DROP DATABASE IF EXISTS app_gastos;
CREATE DATABASE app_gastos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE app_gastos;

-- Usuarios de la aplicación (la contraseña se guarda como hash SHA-256)
CREATE TABLE USUARIO (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

-- Relación 1:1 con USUARIO: cada usuario tiene exactamente una cuenta
CREATE TABLE CUENTA (
    idCuenta INT AUTO_INCREMENT PRIMARY KEY,
    saldo_actual DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    idUsuario INT NOT NULL UNIQUE,
    CONSTRAINT fk_cuenta_usuario FOREIGN KEY (idUsuario)
        REFERENCES USUARIO(idUsuario) ON DELETE CASCADE
);

-- Catálogo global de categorías (no pertenecen a ninguna cuenta)
CREATE TABLE CATEGORIA (
    idCategoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo ENUM('INGRESO', 'GASTO') NOT NULL,
    CONSTRAINT uq_categoria UNIQUE (nombre, tipo)
);

-- Relación 1:N con CUENTA y con CATEGORIA
CREATE TABLE MOVIMIENTO (
    idMovimiento INT AUTO_INCREMENT PRIMARY KEY,
    concepto VARCHAR(150) NOT NULL,
    cantidad DECIMAL(10, 2) NOT NULL,
    fecha DATE NOT NULL,
    es_fijo BOOLEAN NOT NULL DEFAULT FALSE,
    metodo_pago VARCHAR(50) NOT NULL,
    idCuenta INT NOT NULL,
    idCategoria INT NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (idCuenta)
        REFERENCES CUENTA(idCuenta) ON DELETE CASCADE,
    CONSTRAINT fk_movimiento_categoria FOREIGN KEY (idCategoria)
        REFERENCES CATEGORIA(idCategoria)
);

-- Relación 1:N con CUENTA
CREATE TABLE META_AHORRO (
    idMeta INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    cantidad_objetivo DECIMAL(10, 2) NOT NULL,
    cantidad_actual DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    fecha_limite DATE NULL,
    idCuenta INT NOT NULL,
    CONSTRAINT fk_meta_cuenta FOREIGN KEY (idCuenta)
        REFERENCES CUENTA(idCuenta) ON DELETE CASCADE
);

-- Relación N:M entre MOVIMIENTO y META_AHORRO (con el atributo cantidad_asignada)
CREATE TABLE APORTACION_META (
    idMovimiento INT NOT NULL,
    idMeta INT NOT NULL,
    cantidad_asignada DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (idMovimiento, idMeta),
    CONSTRAINT fk_aportacion_movimiento FOREIGN KEY (idMovimiento)
        REFERENCES MOVIMIENTO(idMovimiento) ON DELETE CASCADE,
    CONSTRAINT fk_aportacion_meta FOREIGN KEY (idMeta)
        REFERENCES META_AHORRO(idMeta) ON DELETE CASCADE
);

-- Categorías iniciales del sistema.
-- "Ahorro a Meta" es especial: la usan las aportaciones a metas y la aplicación no permite modificarla ni borrarla.
INSERT INTO CATEGORIA (nombre, tipo) VALUES
('Nómina', 'INGRESO'),
('Freelance / Extras', 'INGRESO'),
('Alimentación', 'GASTO'),
('Alquiler / Vivienda', 'GASTO'),
('Transporte', 'GASTO'),
('Ocio y Suscripciones', 'GASTO'),
('Ahorro a Meta', 'GASTO');
