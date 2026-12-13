package cl.habitar.modelo;

public abstract class Propiedad {

    private String codigo;
    private String comuna;
    private int metros;
    private int arriendo;
    private String estado;
    private Propietario propietario;

    public Propiedad(String codigo, String comuna, int metros, int arriendo,
                     Propietario propietario) throws DatoInvalidoException {
        if (!codigo.matches("HB-" + getLetra() + "\\d{4}")) {
            throw new DatoInvalidoException("Código inválido para " + getTipo()
                    + ". Debe ser HB-" + getLetra() + " y 4 dígitos, ej: HB-" + getLetra() + "0154");
        }
        if (comuna.isEmpty() || comuna.length() > 50) {
            throw new DatoInvalidoException("Ingresa la comuna (máximo 50 caracteres).");
        }
        validarRango(metros, 20, 600, "Los metros construidos");
        validarRango(arriendo, 150000, 5000000, "El arriendo");
        if (propietario == null) {
            throw new DatoInvalidoException("Selecciona o registra un propietario.");
        }
        this.codigo = codigo;
        this.comuna = comuna;
        this.metros = metros;
        this.arriendo = arriendo;
        this.propietario = propietario;
        this.estado = "Captada";
    }

    public abstract String getTipo();

    public abstract String getLetra();

    public abstract int getComision();

    protected void validarRango(int valor, int minimo, int maximo, String nombre)
            throws DatoInvalidoException {
        if (valor < minimo || valor > maximo) {
            throw new DatoInvalidoException(nombre + " debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    public void avanzarEstado() throws DatoInvalidoException {
        if (estado.equals("Captada")) {
            estado = "Publicada";
        } else if (estado.equals("Publicada")) {
            estado = "Reservada";
        } else if (estado.equals("Reservada")) {
            estado = "Arrendada";
        } else {
            throw new DatoInvalidoException("La propiedad ya está Arrendada.");
        }
    }

    public boolean estaArrendada() {
        return estado.equals("Arrendada");
    }

    public String getGastoComun() {
        if (this instanceof ConGastosComunes) {
            ConGastosComunes conGastos = (ConGastosComunes) this;
            return String.valueOf(conGastos.gastoComunEstimado());
        }
        return "No aplica";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getComuna() {
        return comuna;
    }

    public int getMetros() {
        return metros;
    }

    public int getArriendo() {
        return arriendo;
    }

    public String getEstado() {
        return estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }
}
