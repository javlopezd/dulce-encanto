# Dulce Encanto

Aplicación de escritorio (JavaFX + MySQL) para administrar los pedidos personalizados de una pastelería: tortas y cajas de dulces.

Integrantes: Eduardo Estrada y Javiera López

Repositorio https://github.com/javlopezd/dulce-encanto

## Tecnologías

- Java 21, JavaFX 21, Maven
- MySQL (XAMPP) con mysql-connector-j 8.4
- JUnit 5

## Arquitectura

- `model`: Pedido (abstracta), PedidoTorta, PedidoCajaDulces, Cliente, enumeraciones y la interfaz PreparacionPedido.
- `dao`: acceso JDBC a MySQL.
- `repository`: capa intermedia entre servicio y DAO.
- `service`: reglas de negocio (fecha de entrega, descuento R4, código del pedido).
- `controller` y `resources/.../view`: ventana principal, formulario y hoja de estilos.

## Reglas del negocio

Precio (CLP)

- Torta: 10.000 base + 1.200 por porción + 5.000 por cada piso adicional + 4.000 si la decoración es especial.
- Caja de dulces: 1.300 por unidad + 2.500 si la presentación es premium.

Tiempo de preparación (días)

- Torta: 2 base, +1 si tiene más de 20 porciones, +1 por cada piso adicional al primero, +1 si la decoración es especial (mínimo 2, máximo 6).
- Caja de dulces: 1 base, +1 si tiene más de 12 unidades, +1 si la variedad es surtidos (mínimo 1, máximo 3).

Fecha de entrega

- La entrega debe ser igual o posterior a la fecha de registro más los días de preparación del pedido.

Descuento R4

- Si un cliente tiene 3 o más pedidos, cada uno de ellos tiene 10 % de descuento sobre su precio.
- El descuento no se guarda en la base de datos: se calcula cada vez que se carga la tabla, de modo que al agregar, editar o eliminar un pedido se recalculan los precios de todos los pedidos del cliente.

Código del pedido

- Formato DE-AAAAMMDD-### (ejemplo DE-20261206-001), generado automáticamente, único y no editable.

## Puesta en marcha

1. Iniciar Apache y MySQL en XAMPP.
2. Ejecutar `sql/schema.sql` en phpMyAdmin (pestaña SQL) y, opcionalmente, `sql/datos_prueba.sql`.
3. Abrir el proyecto en IntelliJ IDEA como proyecto Maven.
4. Ejecutar `mvn javafx:run` o la clase `cl.dulceencanto.MainApp`.
5. Pruebas: `mvn test`.
