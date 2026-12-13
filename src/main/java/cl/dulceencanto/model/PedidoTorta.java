package cl.dulceencanto.model;

import java.time.LocalDate;

public class PedidoTorta extends Pedido {
    private int porciones;
    private int pisos;
    private boolean decoracionEspecial;

    public PedidoTorta(Cliente cliente, String estado, LocalDate fechaEntrega,
                       LocalDate fechaRegistro, String codigo, int porciones,
                       int pisos, boolean decoracionEspecial) {
        super(cliente, estado, fechaEntrega, fechaRegistro, codigo);
        setPorciones(porciones);
        setPisos(pisos);
        this.decoracionEspecial = decoracionEspecial;
        setPrecio(calcularPrecio());
    }

    public int getPorciones() { return porciones; }
    public void setPorciones(int porciones) {
        if (porciones < 10 || porciones > 40) throw new IllegalArgumentException("Las porciones deben estar entre 10 y 40.");
        this.porciones = porciones;
    }

    public int getPisos() { return pisos; }
    public void setPisos(int pisos) {
        if (pisos < 1 || pisos > 3) throw new IllegalArgumentException("La torta debe tener entre 1 y 3 pisos.");
        this.pisos = pisos;
    }

    public boolean isDecoracionEspecial() { return decoracionEspecial; }
    public void setDecoracionEspecial(boolean decoracionEspecial) { this.decoracionEspecial = decoracionEspecial; }

    @Override
    public int calcularTiempoPreparacion() {
        int dias = 2;
        if (porciones > 20) dias++;
        if (pisos > 1) dias += pisos - 1;
        if (decoracionEspecial) dias++;
        return dias;
    }

    @Override
    public double calcularPrecio() {
        double precio = 10_000 + porciones * 1_200;
        if (pisos > 1) precio += (pisos - 1) * 5_000;
        if (decoracionEspecial) precio += 4_000;
        return precio;
    }
}
