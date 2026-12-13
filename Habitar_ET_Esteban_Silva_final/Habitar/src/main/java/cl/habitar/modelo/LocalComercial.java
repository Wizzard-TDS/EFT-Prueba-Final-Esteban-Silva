package cl.habitar.modelo;

public class LocalComercial extends Propiedad implements ConGastosComunes {

    private int vitrina;
    private String rubro;

    public LocalComercial(String codigo, String comuna, int metros, int arriendo, Propietario propietario,
                          int vitrina, String rubro) throws DatoInvalidoException {
        super(codigo, comuna, metros, arriendo, propietario);
        validarRango(vitrina, 0, 30, "Los metros de vitrina");
        if (rubro == null || !(rubro.equals("alimentos") || rubro.equals("comercio")
                || rubro.equals("servicios"))) {
            throw new DatoInvalidoException("Selecciona el rubro: alimentos, comercio o servicios.");
        }
        this.vitrina = vitrina;
        this.rubro = rubro;
    }

    @Override
    public String getTipo() {
        return "Local comercial";
    }

    @Override
    public String getLetra() {
        return "L";
    }

    @Override
    public int getComision() {
        int comision = getArriendo();
        if (rubro.equals("alimentos")) {
            comision = comision + 30000;
        }
        return comision;
    }

    @Override
    public int gastoComunEstimado() {
        return getMetros() * 1800;
    }

    public int getVitrina() {
        return vitrina;
    }

    public String getRubro() {
        return rubro;
    }
}
