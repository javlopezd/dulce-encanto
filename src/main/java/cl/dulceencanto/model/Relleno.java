package cl.dulceencanto.model;

public enum Relleno {
    CHOCOLATE("Chocolate"),
    MANJAR("Manjar"),
    FRUTILLA("Frutilla"),
    VAINILLA("Vainilla");

    private final String etiqueta;

    Relleno(String etiqueta) {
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
