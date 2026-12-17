package cl.dulceencanto.model;

import java.time.LocalDate;

public class PedidoTorta extends Pedido {
    public static final String TIPO = "Torta";

    private int porciones;
    private int pisos;
    private Relleno relleno;
    private Decoracion decoracion;

    public PedidoTorta(Cliente cliente, EstadoPedido estado, LocalDate fechaEntrega,
                       LocalDate fechaRegistro, String codigo, String descripcion,
                       int porciones, int pisos, Relleno relleno, Decoracion decoracion) {
        super(cliente, estado, fechaEntrega, fechaRegistro, codigo, descripcion);
        setPorciones(porciones);
        setPisos(pisos);
        setRelleno(relleno);
        setDecoracion(decoracion);
    }

    public int getPorciones() { return porciones; }

    public void setPorciones(int porciones) {
        if (porciones < 10 || porciones > 40) {
            throw new IllegalArgumentException("Porciones: ingrese un número entero entre 10 y 40 (ejemplo: 20).");
        }
        this.porciones = porciones;
    }

    public int getPisos() { return pisos; }

    public void setPisos(int pisos) {
        if (pisos < 1 || pisos > 3) {
            throw new IllegalArgumentException("Pisos: ingrese 1, 2 o 3 (ejemplo: 2).");
        }
        this.pisos = pisos;
    }

    public Relleno getRelleno() { return relleno; }

    public void setRelleno(Relleno relleno) {
        if (relleno == null) {
            throw new IllegalArgumentException("Relleno: seleccione chocolate, manjar, frutilla o vainilla.");
        }
        this.relleno = relleno;
    }

    public Decoracion getDecoracion() { return decoracion; }

    public void setDecoracion(Decoracion decoracion) {
        if (decoracion == null) {
            throw new IllegalArgumentException("Decoración: seleccione estándar o especial.");
        }
        this.decoracion = decoracion;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public int calcularTiempoPreparacion() {
        int dias = 2;
        if (porciones > 20) dias += 1;
        dias += pisos - 1;
        if (decoracion == Decoracion.ESPECIAL) dias += 1;
        return dias;
    }

    @Override
    public double calcularPrecio() {
        double precio = 10_000 + porciones * 1_200 + (pisos - 1) * 5_000;
        if (decoracion == Decoracion.ESPECIAL) precio += 4_000;
        return precio;
    }
}
