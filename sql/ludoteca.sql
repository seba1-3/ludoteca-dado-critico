-- Ludoteca Dado Crítico - script de base de datos (MySQL 8)
CREATE DATABASE IF NOT EXISTS ludoteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ludoteca;

DROP TABLE IF EXISTS arriendo;
DROP TABLE IF EXISTS socio;

CREATE TABLE socio (
    rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (rut)
);

CREATE TABLE arriendo (
    codigo             CHAR(7)      NOT NULL,
    tipo               ENUM('Juego de mesa','Videojuego','Juego de rol') NOT NULL,
    titulo_juego       VARCHAR(100) NOT NULL,
    fecha_arriendo     DATE         NOT NULL,
    dias_arriendo      TINYINT      NOT NULL,
    estado             ENUM('RESERVADO','EN_PRESTAMO','DEVUELTO') NOT NULL DEFAULT 'RESERVADO',
    rut_socio          VARCHAR(10)  NOT NULL,
    -- datos propios (solo se llenan los del tipo correspondiente)
    cantidad_jugadores TINYINT      NULL,
    duracion_minutos   SMALLINT     NULL,
    consola            ENUM('PS5','Xbox','Switch') NULL,
    clasificacion      ENUM('Todo público','+12','+18') NULL,
    sistema            ENUM('D&D 5e','Pathfinder 2e','Call of Cthulhu') NULL,
    cantidad_libros    TINYINT      NULL,
    CONSTRAINT pk_arriendo PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendo_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut),
    CONSTRAINT ck_dias CHECK (dias_arriendo BETWEEN 1 AND 14),
    CONSTRAINT ck_jugadores CHECK (cantidad_jugadores IS NULL OR cantidad_jugadores BETWEEN 1 AND 12),
    CONSTRAINT ck_duracion CHECK (duracion_minutos IS NULL OR duracion_minutos BETWEEN 10 AND 480),
    CONSTRAINT ck_libros CHECK (cantidad_libros IS NULL OR cantidad_libros BETWEEN 1 AND 10)
);

-- Dato de prueba (ficticio)
INSERT INTO socio VALUES ('12345678-5', 'Camila Rojas Soto', '912345678', 'camila.rojas@ejemplo.cl');
