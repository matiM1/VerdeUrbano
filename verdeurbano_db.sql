
DROP DATABASE IF EXISTS verdeurbano;

CREATE DATABASE verdeurbano
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE verdeurbano;

CREATE TABLE Solicitante (
    Codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL,
    correo VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE OrdenJardineria (
    codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(50) NOT NULL,
    cantidadVisitas INT NOT NULL
        CHECK (cantidadVisitas BETWEEN 1 AND 100),
    estado VARCHAR(10) NOT NULL
        CHECK (estado IN ('pendiente', 'enProceso', 'finalizada')),
    codigoSolicitante VARCHAR(8) NOT NULL,

    CONSTRAINT fk_orden_solicitante
        FOREIGN KEY (codigoSolicitante)
        REFERENCES Solicitante(Codigo)
);

CREATE TABLE Riego (
    codigoOrden VARCHAR(8) PRIMARY KEY,
    sistema VARCHAR(10) NOT NULL
        CHECK (sistema IN ('goteo', 'aspersion')),
    sector VARCHAR(10) NOT NULL
        CHECK (sector IN ('interior', 'exterior')),

    CONSTRAINT fk_riego_orden
        FOREIGN KEY (codigoOrden)
        REFERENCES OrdenJardineria(codigo)
        ON DELETE CASCADE
);

CREATE TABLE Poda (
    codigoOrden VARCHAR(8) PRIMARY KEY,
    plantas INT NOT NULL
        CHECK (plantas BETWEEN 1 AND 500),
    altura VARCHAR(10) NOT NULL
        CHECK (altura IN ('baja', 'alta')),

    CONSTRAINT fk_poda_orden
        FOREIGN KEY (codigoOrden)
        REFERENCES OrdenJardineria(codigo)
        ON DELETE CASCADE
);