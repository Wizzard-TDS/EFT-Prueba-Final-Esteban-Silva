package cl.habitar.modelo;

public class Departamento extends Propiedad implements ConGastosComunes {

    private int dormitorios;
    private int piso;

    public Departamento(String codigo, String comuna, int metros, int arriendo, Propietario propietario,
                        int dormitorios, int piso) throws DatoInvalidoException {
        super(codigo, comuna, metros, arriendo, propietario);
        validarRango(dormitorios, 1, 5, "Los dormitorios");
        validarRango(piso, 1, 40, "El piso");
        this.dormitorios = dormitorios;
        this.piso = piso;
    }

    @Override
    public String getTipo() {
        return "Departamento";
    }

    @Override
    public String getLetra() {
        return "D";
    }

    @Override
    public int getComision() {
        return getArriendo() / 2;
    }

    @Override
    public int gastoComunEstimado() {
        return getMetros() * 1200;
    }

    public int getDormitorios() {
        return dormitorios;
    }

    public int getPiso() {
        return piso;
    }
}
