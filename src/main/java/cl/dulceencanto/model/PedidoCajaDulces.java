package cl.dulceencanto.model;

import java.time.LocalDate;

public class PedidoCajaDulces extends Pedido {
    private int unidades;
    private boolean variedad;
    private boolean presentacionPremium;

    public PedidoCajaDulces(Cliente cliente, String estado, LocalDate fechaEntrega,
                            LocalDate fechaRegistro, String codigo, int unidades,
                            boolean variedad, boolean presentacionPremium) {
        super(cliente, estado, fechaEntrega, fechaRegistro, codigo);
        setUnidades(unidades);
        this.variedad = variedad;
        this.presentacionPremium = presentacionPremium;
        setPrecio(calcularPrecio());
    }

    public int getUnidades() { return unidades; }
    public void setUnidades(int unidades) {
        if (unidades < 6 || unidades > 24) throw new IllegalArgumentException("Las unidades deben estar entre 6 y 24.");
        this.unidades = unidades;
    }

    public boolean isVariedad() { return variedad; }
    public void setVariedad(boolean variedad) { this.variedad = variedad; }
    public boolean isPresentacionPremium() { return presentacionPremium; }
    public void setPresentacionPremium(boolean presentacionPremium) { this.presentacionPremium = presentacionPremium; }

    @Override
    public int calcularTiempoPreparacion() {
        int dias = 1;
        if (unidades > 12) dias++;
        if (variedad) dias++;
        return dias;
    }

    @Override
    public double calcularPrecio() {
        return unidades * 1_300 + (presentacionPremium ? 2_500 : 0);
    }
}
