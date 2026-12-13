package cl.habitar.modelo;

public class Propietario {

    private String rut;
    private String nombre;
    private String correo;

    public Propietario(String rut, String nombre, String correo) throws DatoInvalidoException {
        if (!rut.matches("\\d{7,8}-[0-9K]")) {
            throw new DatoInvalidoException("RUT inválido. Escríbelo sin puntos y con guion, ej: 11111111-1");
        }
        if (nombre.isEmpty() || nombre.length() > 80) {
            throw new DatoInvalidoException("Ingresa el nombre completo (máximo 80 caracteres).");
        }
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") || correo.length() > 80) {
            throw new DatoInvalidoException("Correo inválido. Ejemplo: nombre@ejemplo.cl");
        }
        this.rut = rut;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
