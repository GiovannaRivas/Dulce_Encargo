-- =============================================================
-- Base de datos: Pastelería "Dulce Encargo"
-- Integrantes: Giovanna Rivas y Elcira Muñoz
-- Motor: MySQL / XAMPP
-- =============================================================

DROP DATABASE IF EXISTS dulce_encargo;
CREATE DATABASE dulce_encargo;

USE dulce_encargo;

-- Entidad relacionada
CREATE TABLE cliente (
    rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    direccion       VARCHAR(150) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- Catálogo de tipos de pedido
CREATE TABLE tipo_pedido (
    id_tipo INT         NOT NULL,
    nombre  VARCHAR(20) NOT NULL,
    CONSTRAINT pk_tipo_pedido PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_pedido_nombre UNIQUE (nombre)
);

CREATE TABLE pedido (
    codigo              CHAR(9)      NOT NULL,
    id_tipo             INT          NOT NULL,
    rut_cliente         VARCHAR(10)  NOT NULL,
    estado              VARCHAR(10)  NOT NULL DEFAULT 'RECIBIDO',
    entrega             VARCHAR(8)   NOT NULL,
    sabor               VARCHAR(40)  NOT NULL,

    -- Torta
    porciones           INT          NULL,
    decoracion_tematica BOOLEAN      NULL,

    -- Cupcakes
    cajas               INT          NULL,
    relleno             VARCHAR(10)  NULL,

    -- Galletas
    docenas             INT          NULL,
    tipo_galleta        VARCHAR(10)  NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (codigo),
    CONSTRAINT fk_pedido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pedido (id_tipo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut)
);

-- Datos de ejemplo
INSERT INTO tipo_pedido (id_tipo, nombre) VALUES
(1, 'TORTA'),
(2, 'CUPCAKES'),
(3, 'GALLETAS');

INSERT INTO cliente (rut, nombre_completo, telefono, direccion) VALUES
('11111111-1', 'Camila Soto Pérez', '911111111', 'Los Aromos 123, Santiago'),
('22222222-2', 'Matías Rojas Díaz', '922222222', 'Av. Central 456, Ñuñoa'),
('33333333-3', 'Valentina Muñoz Lagos', '933333333', 'Pasaje Las Rosas 78, Maipú');

-- Torta
INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, porciones, decoracion_tematica) VALUES
('PAS-101-D', 1, '11111111-1', 'RECIBIDO', 'Despacho', 'Chocolate', 20, TRUE),
('PAS-102-D', 1, '22222222-2', 'HORNEANDO', 'Retiro', 'Tres leches', 12, FALSE);

-- Cupcakes
INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, cajas, relleno) VALUES
('PAS-201-D', 2, '11111111-1', 'LISTO', 'Retiro', 'Vainilla', 2, 'Nutella'),
('PAS-202-D', 2, '33333333-3', 'RECIBIDO', 'Despacho', 'Red velvet', 1, 'Manjar');

-- Galletas
INSERT INTO pedido (codigo, id_tipo, rut_cliente, estado, entrega, sabor, docenas, tipo_galleta) VALUES
('PAS-301-D', 3, '22222222-2', 'ENTREGADO', 'Retiro', 'Mantequilla', 3, 'Decorada'),
('PAS-302-D', 3, '33333333-3', 'RECIBIDO', 'Retiro', 'Avena', 2, 'Clasica');
