DROP DATABASE IF EXISTS torneo_futbolito_bd;
CREATE DATABASE torneo_futbolito_bd CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE torneo_futbolito_bd;

CREATE TABLE delegado (
    rut VARCHAR(12) NOT NULL,
    nombre_completo VARCHAR(80) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    CONSTRAINT pk_delegado PRIMARY KEY (rut)
);

CREATE TABLE inscripcion_equipo (
    codigo VARCHAR(6) NOT NULL,
    tipo_equipo VARCHAR(15) NOT NULL,
    nombre_equipo VARCHAR(60) NOT NULL,
    cantidad_jugadores INT NOT NULL,
    partidos_jugados INT NOT NULL,
    diferencia_gol INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    barrio_origen VARCHAR(60) NULL,
    nivel_inicial VARCHAR(30) NULL,
    torneos_previos INT NULL,
    mejor_puesto VARCHAR(30) NULL,
    rut_delegado VARCHAR(12) NOT NULL,
    CONSTRAINT pk_inscripcion_equipo PRIMARY KEY (codigo),
    CONSTRAINT fk_equipo_delegado FOREIGN KEY (rut_delegado) REFERENCES delegado (rut)
);
