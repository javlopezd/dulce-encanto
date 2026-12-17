package cl.dulceencanto.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Pedido implements PreparacionPedido {
    private static final Pattern FORMATO_CODIGO = Pattern.compile("DE-(\\d{8})-(\\d{3})");
    private static final DateTimeFormatter FECHA_CODIGO = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter FECHA_MENSAJE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String codigo;
    private final LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private String descripcion;
    private EstadoPedido estado;
    private Cliente cliente;
    private double porcentajeDescuento;

    protected Pedido(Cliente cliente, EstadoPedido estado, LocalDate fechaEntrega,
                     LocalDate fechaRegistro, String codigo, String descripcion) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException("Fecha de registro: es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro;
        this.codigo = validarCodigo(codigo, fechaRegistro);
        setCliente(cliente);
        setEstado(estado);
        setFechaEntrega(fechaEntrega);
        setDescripcion(descripcion);
    }

    private static String validarCodigo(String codigo, LocalDate fechaRegistro) {
        String valor = codigo == null ? "" : codigo.trim();
        Matcher matcher = FORMATO_CODIGO.matcher(valor);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Código del pedido: debe tener el formato DE-AAAAMMDD-### (ejemplo: DE-20261206-001).");
        }
        if (matcher.group(2).equals("000")) {
            throw new IllegalArgumentException("Código del pedido: el correlativo debe ir entre 001 y 999 (ejemplo: DE-20261206-001).");
        }
        String fechaEsperada = fechaRegistro.format(FECHA_CODIGO);
        if (!matcher.group(1).equals(fechaEsperada)) {
            throw new IllegalArgumentException("Código del pedido: la fecha del código debe coincidir con la fecha de registro (" + fechaRegistro.format(FECHA_MENSAJE) + ").");
        }
        return valor;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: seleccione un cliente existente o complete los datos de un cliente nuevo.");
        }
        this.cliente = cliente;
    }

    public EstadoPedido getEstado() { return estado; }

    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Estado: seleccione Recibido, En preparación, Listo para entregar o Entregado.");
        }
        this.estado = estado;
    }

    public LocalDate getFechaEntrega() { return fechaEntrega; }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("Fecha de entrega: seleccione una fecha en el calendario.");
        }
        if (fechaEntrega.isBefore(fechaRegistro)) {
            throw new IllegalArgumentException("Fecha de entrega: no puede ser anterior a la fecha de registro (" + fechaRegistro.format(FECHA_MENSAJE) + "). Elija una fecha posterior.");
        }
        this.fechaEntrega = fechaEntrega;
    }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) {
        String valor = descripcion == null ? "" : descripcion.trim();
        if (valor.length() > 200) {
            throw new IllegalArgumentException("Descripción o dedicatoria: use como máximo 200 caracteres (actualmente " + valor.length() + ").");
        }
        this.descripcion = valor;
    }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public String getCodigo() { return codigo; }

    public double getPorcentajeDescuento() { return porcentajeDescuento; }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 1) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 1.");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public double getPrecioBase() { return calcularPrecio(); }

    public double getPrecio() {
        return Math.round(calcularPrecio() * (1 - porcentajeDescuento));
    }

    public boolean avanzarEstado() {
        EstadoPedido siguiente = estado.siguiente();
        if (siguiente == null) {
            return false;
        }
        estado = siguiente;
        return true;
    }

    public abstract String getTipo();
    public abstract double calcularPrecio();
}
