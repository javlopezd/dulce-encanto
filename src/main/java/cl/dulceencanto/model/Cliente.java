package cl.dulceencanto.model;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(String nombre, String telefono, String correo) {
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public void setNombre(String nombre) {
        String valor = nombre == null ? "" : nombre.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Nombre del cliente: es obligatorio. Escriba nombre y apellido (ejemplo: Camila Soto).");
        }
        if (!valor.matches("\\p{L}[\\p{L} '.-]*\\p{L}") || !valor.contains(" ")) {
            throw new IllegalArgumentException("Nombre del cliente: escriba nombre y apellido usando solo letras y espacios, sin números ni símbolos (ejemplo: Camila Soto).");
        }
        if (valor.length() > 80) {
            throw new IllegalArgumentException("Nombre del cliente: use como máximo 80 caracteres.");
        }
        this.nombre = valor;
    }

    public void setTelefono(String telefono) {
        String valor = telefono == null ? "" : telefono.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Teléfono: es obligatorio. Escriba entre 8 y 15 dígitos (ejemplo: +56912345678).");
        }
        if (!valor.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("Teléfono: use solo dígitos, entre 8 y 15, con un + opcional al inicio y sin espacios ni guiones (ejemplo: +56912345678).");
        }
        this.telefono = valor;
    }

    public void setCorreo(String correo) {
        String valor = correo == null ? "" : correo.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Correo electrónico: es obligatorio. Use el formato nombre@dominio.cl (ejemplo: camila@correo.cl).");
        }
        if (valor.length() > 100 || !valor.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Correo electrónico: revise que tenga @, un dominio y no supere 100 caracteres, sin espacios (ejemplo: camila@correo.cl).");
        }
        this.correo = valor;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
