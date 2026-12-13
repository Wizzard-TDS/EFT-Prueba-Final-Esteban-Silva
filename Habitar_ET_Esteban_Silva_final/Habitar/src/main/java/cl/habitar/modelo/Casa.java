package cl.habitar.modelo;

public class Casa extends Propiedad {

    private int terreno;
    private boolean patio;

    public Casa(String codigo, String comuna, int metros, int arriendo, Propietario propietario,
                int terreno, boolean patio) throws DatoInvalidoException {
        super(codigo, comuna, metros, arriendo, propietario);
        validarRango(terreno, 50, 2000, "Los metros de terreno");
        this.terreno = terreno;
        this.patio = patio;
    }

    @Override
    public String getTipo() {
        return "Casa";
    }

    @Override
    public String getLetra() {
        return "C";
    }

    @Override
    public int getComision() {
        int comision = getArriendo() / 2;
        if (terreno > 500) {
            comision = comision + 50000;
        }
        return comision;
    }

    public int getTerreno() {
        return terreno;
    }

    public boolean tienePatio() {
        return patio;
    }
}
