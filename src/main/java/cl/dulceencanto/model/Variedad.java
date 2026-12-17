package cl.dulceencanto.model;

public enum Variedad {
    CUPCAKES("Cupcakes"),
    BROWNIES("Brownies"),
    ALFAJORES("Alfajores"),
    SURTIDOS("Surtidos");

    private final String etiqueta;

    Variedad(String etiqueta) {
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
