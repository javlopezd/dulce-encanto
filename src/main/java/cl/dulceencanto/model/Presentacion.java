package cl.dulceencanto.model;

public enum Presentacion {
    SENCILLA("Sencilla"),
    PREMIUM("Premium");

    private final String etiqueta;

    Presentacion(String etiqueta) {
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
