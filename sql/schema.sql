DROP DATABASE IF EXISTS dulce_encanto;
CREATE DATABASE dulce_encanto CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dulce_encanto;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    telefono VARCHAR(16) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE pedidos (
    codigo VARCHAR(15) NOT NULL PRIMARY KEY,
    id_cliente INT NOT NULL,
    tipo_pedido VARCHAR(20) NOT NULL,
    estado VARCHAR(25) NOT NULL DEFAULT 'RECIBIDO',
    fecha_registro DATE NOT NULL,
    fecha_entrega DATE NOT NULL,
    descripcion VARCHAR(200) NOT NULL DEFAULT '',
    precio_base INT NOT NULL,
    porciones INT NULL,
    pisos INT NULL,
    relleno VARCHAR(20) NULL,
    decoracion VARCHAR(20) NULL,
    unidades INT NULL,
    variedad VARCHAR(20) NULL,
    presentacion VARCHAR(20) NULL,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES clientes (id_cliente),
    CONSTRAINT ck_tipo CHECK (tipo_pedido IN ('TORTA', 'CAJA_DULCES')),
    CONSTRAINT ck_estado CHECK (estado IN ('RECIBIDO', 'EN_PREPARACION', 'LISTO_PARA_ENTREGAR', 'ENTREGADO')),
    CONSTRAINT ck_precio CHECK (precio_base >= 0),
    CONSTRAINT ck_fechas CHECK (fecha_entrega >= fecha_registro),
    CONSTRAINT ck_porciones CHECK (porciones IS NULL OR porciones BETWEEN 10 AND 40),
    CONSTRAINT ck_pisos CHECK (pisos IS NULL OR pisos BETWEEN 1 AND 3),
    CONSTRAINT ck_unidades CHECK (unidades IS NULL OR unidades BETWEEN 6 AND 24)
);
