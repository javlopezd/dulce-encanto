package cl.dulceencanto.model;

public enum Decoracion {
    ESTANDAR("Estándar"),
    ESPECIAL("Especial");

    private final String etiqueta;

    Decoracion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
