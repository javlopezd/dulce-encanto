# Respuesta a la retroalimentación del docente

Resultado de la revisión: Aprobado con ajustes.

## 1. Fórmulas del tiempo de preparación (C3)

Interfaz PreparacionPedido, método calcularTiempoPreparacion(), en días corridos.

PedidoTorta
- Base: 2 días.
- Más de 20 porciones: +1 día.
- Pisos: +1 día por cada piso adicional al primero (2 pisos: +1, 3 pisos: +2).
- Decoración especial: +1 día.
- Rango resultante: 2 a 6 días. Ejemplo: 20 porciones, 2 pisos, decoración especial = 2 + 0 + 1 + 1 = 4 días.

PedidoCajaDulces
- Base: 1 día.
- Más de 12 unidades: +1 día.
- Variedad surtidos: +1 día.
- Rango resultante: 1 a 3 días. Ejemplo: 12 unidades surtidas = 1 + 0 + 1 = 2 días.

## 2. Relación con la fecha de entrega

Fecha mínima de entrega = fecha de registro + días de preparación del pedido.
La aplicación rechaza el pedido si la fecha solicitada es anterior a esa fecha mínima, e informa cuántos días necesita y desde qué fecha puede entregarse.
Ejemplo: torta de 20 porciones, 2 pisos y decoración especial, registrada el 08/12/2026, necesita 4 días; la entrega mínima es el 12/12/2026. Si se solicita el 11/12/2026, el mensaje indica: "Fecha de entrega: este pedido necesita 4 día(s) de preparación y se registra el 08/12/2026. Elija el 12/12/2026 o una fecha posterior."
La validación se aplica al registrar y al editar. Además, la fecha de entrega nunca puede ser anterior a la fecha de registro.

## 3. Aplicación de R4 y actualización de precios

El descuento no se guarda en la base de datos; solo se guarda el precio base. Cada vez que la tabla se carga (al abrir la aplicación y después de registrar, editar, avanzar de estado o eliminar un pedido) el sistema cuenta los pedidos de cada cliente: si el cliente tiene 3 o más, cada uno de sus pedidos muestra el precio base menos 10 %; si tiene menos, muestra el precio base.
Así, al agregar el tercer pedido de un cliente, los tres quedan con descuento; si se elimina uno y quedan dos, los dos restantes vuelven a su precio normal. La tabla indica "(-10%)" junto al precio con descuento.
Ejemplo: torta de $43.000 con 3 pedidos del cliente = $38.700; al quedar 2 pedidos, $43.000.

## 4. Validaciones y mensajes

Cada error indica el campo, qué corregir y un ejemplo, precedido por el mensaje general: "Dato inválido. Complete los campos obligatorios y respete los rangos y opciones permitidas."

- Porciones: "Porciones: ingrese un número entero entre 10 y 40 (ejemplo: 20)."
- Pisos: "Pisos: ingrese 1, 2 o 3 (ejemplo: 2)."
- Unidades: "Unidades: ingrese un número entero entre 6 y 24 (ejemplo: 12)."
- Relleno, decoración, variedad, presentación: "Relleno: seleccione chocolate, manjar, frutilla o vainilla." (y equivalentes).
- Código: "Código del pedido: debe tener el formato DE-AAAAMMDD-### (ejemplo: DE-20261206-001)." El código se genera automáticamente, es único y no se puede modificar.
- Fecha de entrega: obligatoria y con el mínimo descrito en el punto 2.
- Nombre del cliente: nombre y apellido, solo letras y espacios, máximo 80 caracteres (ejemplo: Camila Soto).
- Teléfono: solo dígitos, entre 8 y 15, con + opcional al inicio, sin espacios ni guiones (ejemplo: +56912345678).
- Correo: formato nombre@dominio.cl, sin espacios, máximo 100 caracteres (ejemplo: camila@correo.cl).
- Cliente: debe seleccionarse uno existente o completar los datos de uno nuevo.

## 5. Repositorio

URL: https://github.com/USUARIO/REPOSITORIO
Docente invitado como colaborador (Settings > Collaborators).
