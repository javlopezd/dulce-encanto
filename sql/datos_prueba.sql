USE dulce_encanto;

INSERT INTO clientes (nombre, telefono, correo) VALUES
('Camila Soto', '+56912345678', 'camila.soto@correo.cl'),
('Javiera Lopez', '+56987654321', 'javiera.lopez@correo.cl');

INSERT INTO pedidos (codigo, id_cliente, tipo_pedido, estado, fecha_registro, fecha_entrega, descripcion, precio_base, porciones, pisos, relleno, decoracion, unidades, variedad, presentacion) VALUES
('DE-20261210-001', 1, 'TORTA', 'RECIBIDO', '2026-12-10', '2026-12-20', 'Feliz cumpleaños Matías', 43000, 20, 2, 'MANJAR', 'ESPECIAL', NULL, NULL, NULL),
('DE-20261210-002', 1, 'CAJA_DULCES', 'EN_PREPARACION', '2026-12-10', '2026-12-18', 'Regalo de Navidad', 18100, NULL, NULL, NULL, NULL, 12, 'SURTIDOS', 'PREMIUM'),
('DE-20261211-001', 1, 'CAJA_DULCES', 'RECIBIDO', '2026-12-11', '2026-12-22', '', 7800, NULL, NULL, NULL, NULL, 6, 'BROWNIES', 'SENCILLA'),
('DE-20261211-002', 2, 'TORTA', 'RECIBIDO', '2026-12-11', '2026-12-24', 'Para Año Nuevo', 22000, 10, 1, 'CHOCOLATE', 'ESTANDAR', NULL, NULL, NULL);
