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
    public int getId() {return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }


    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo. ");
        }
        this.id = id;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 2) {
            throw new IllegalArgumentException("El nombre debe tener al menos 2 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException("El teléfono debe contener entre 8 y 15 dígitos; puede comenzar con +.");
        }
        this.telefono = telefono.trim();
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El correo debe tener un formato válido, por ejemplo nombre@dominio.cl.");
        }
        this.correo = correo.trim();
    }
}
