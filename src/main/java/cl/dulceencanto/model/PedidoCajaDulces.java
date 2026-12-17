package cl.dulceencanto.model;

import java.time.LocalDate;

public class PedidoCajaDulces extends Pedido {
    public static final String TIPO = "Caja de dulces";

    private int unidades;
    private Variedad variedad;
    private Presentacion presentacion;

    public PedidoCajaDulces(Cliente cliente, EstadoPedido estado, LocalDate fechaEntrega,
                            LocalDate fechaRegistro, String codigo, String descripcion,
                            int unidades, Variedad variedad, Presentacion presentacion) {
        super(cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion);
        setUnidades(unidades);
        setVariedad(variedad);
        setPresentacion(presentacion);
    }

    public int getUnidades() { return unidades; }

    public void setUnidades(int unidades) {
        if (unidades < 6 || unidades > 24) {
            throw new IllegalArgumentException("Unidades: ingrese un número entero entre 6 y 24 (ejemplo: 12).");
        }
        this.unidades = unidades;
    }

    public Variedad getVariedad() { return variedad; }

    public void setVariedad(Variedad variedad) {
        if (variedad == null) {
            throw new IllegalArgumentException("Variedad: seleccione cupcakes, brownies, alfajores o surtidos.");
        }
        this.variedad = variedad;
    }

    public Presentacion getPresentacion() { return presentacion; }

    public void setPresentacion(Presentacion presentacion) {
        if (presentacion == null) {
            throw new IllegalArgumentException("Presentación: seleccione sencilla o premium.");
        }
        this.presentacion = presentacion;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public int calcularTiempoPreparacion() {
        int dias = 1;
        if (unidades > 12) dias += 1;
        if (variedad == Variedad.SURTIDOS) dias += 1;
        return dias;
    }

    @Override
    public double calcularPrecio() {
        double precio = unidades * 1_300;
        if (presentacion == Presentacion.PREMIUM) precio += 2_500;
        return precio;
    }
}
