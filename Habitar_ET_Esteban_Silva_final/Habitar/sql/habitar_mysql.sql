
SET NAMES utf8mb4;
CREATE DATABASE habitar CHARACTER SET utf8mb4;
USE habitar;

CREATE TABLE propietario (
    rut     VARCHAR(10)  NOT NULL,
    nombre  VARCHAR(80)  NOT NULL,
    correo  VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_propietario PRIMARY KEY (rut)
);

CREATE TABLE propiedad (
    codigo          VARCHAR(8)   NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,
    comuna          VARCHAR(50)  NOT NULL,
    metros          INT          NOT NULL,
    arriendo        INT          NOT NULL,
    estado          VARCHAR(10)  NOT NULL,
    rut_propietario VARCHAR(10)  NOT NULL,
    dormitorios     INT,
    piso            INT,
    terreno         INT,
    patio           VARCHAR(3),
    vitrina         INT,
    rubro           VARCHAR(10),
    CONSTRAINT pk_propiedad PRIMARY KEY (codigo),
    CONSTRAINT fk_propiedad_propietario FOREIGN KEY (rut_propietario)
        REFERENCES propietario (rut),
    CONSTRAINT ck_tipo CHECK (tipo IN ('Departamento', 'Casa', 'Local comercial')),
    CONSTRAINT ck_estado CHECK (estado IN ('Captada', 'Publicada', 'Reservada', 'Arrendada')),
    CONSTRAINT ck_metros CHECK (metros BETWEEN 20 AND 600),
    CONSTRAINT ck_arriendo CHECK (arriendo BETWEEN 150000 AND 5000000)
);

-- Datos de ejemplo (ficticios)
INSERT INTO propietario VALUES ('11111111-1', 'Ana Ejemplo Uno', 'ana@ejemplo.cl');
INSERT INTO propietario VALUES ('22222222-2', 'Bruno Ejemplo Dos', 'bruno@ejemplo.cl');

INSERT INTO propiedad VALUES ('HB-D0154', 'Departamento', 'Providencia', 55, 550000, 'Captada',
    '11111111-1', 2, 7, NULL, NULL, NULL, NULL);
INSERT INTO propiedad VALUES ('HB-C0020', 'Casa', 'Maipú', 120, 700000, 'Publicada',
    '22222222-2', NULL, NULL, 600, 'Sí', NULL, NULL);
INSERT INTO propiedad VALUES ('HB-L0009', 'Local comercial', 'Santiago', 80, 900000, 'Reservada',
    '11111111-1', NULL, NULL, NULL, NULL, 6, 'alimentos');
COMMIT;
