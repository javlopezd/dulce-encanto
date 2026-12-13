package cl.dulceencanto.model;

import java.time.LocalDate;
import java.util.Set;

public abstract class Pedido {
    public static final String RECIBIDO = "Recibido";
    public static final String EN_PREPARACION = "En preparación";
    public static final String LISTO_PARA_ENTREGAR = "Listo para entregar";
    public static final String ENTREGADO = "Entregado";
    private static final Set<String> ESTADOS = Set.of(RECIBIDO, EN_PREPARACION, LISTO_PARA_ENTREGAR, ENTREGADO);

    private final String codigo;
    private final LocalDate fechaRegistro;
    private LocalDate fechaEntrega;
    private String estado;
    private double precio;
    private Cliente cliente;

    protected Pedido(Cliente cliente, String estado, LocalDate fechaEntrega,
                     LocalDate fechaRegistro, String codigo) {
        setCliente(cliente);
        setEstado(estado);
        if (fechaRegistro == null) throw new IllegalArgumentException("La fecha de registro es obligatoria.");
        if (fechaEntrega == null) throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("El código del pedido es obligatorio.");
        this.fechaRegistro = fechaRegistro;
        this.fechaEntrega = fechaEntrega;
        this.codigo = codigo.trim();
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Debe seleccionar un cliente.");
        this.cliente = cliente;
    }

    public double getPrecio() { return precio; }
    protected void setPrecio(double precio) {
        if (precio < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        this.precio = precio;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado del pedido no es válido.");
        }
        this.estado = estado;
    }

    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null || fechaEntrega.isBefore(fechaRegistro)) {
            throw new IllegalArgumentException("La entrega no puede ser anterior al registro.");
        }
        this.fechaEntrega = fechaEntrega;
    }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public String getCodigo() { return codigo; }

    public boolean avanzarEstado() {
        if (ENTREGADO.equals(estado)) return false;
        if (RECIBIDO.equals(estado)) estado = EN_PREPARACION;
        else if (EN_PREPARACION.equals(estado)) estado = LISTO_PARA_ENTREGAR;
        else if (LISTO_PARA_ENTREGAR.equals(estado)) estado = ENTREGADO;
        return true;
    }

    public abstract int calcularTiempoPreparacion();
    public abstract double calcularPrecio();
}
