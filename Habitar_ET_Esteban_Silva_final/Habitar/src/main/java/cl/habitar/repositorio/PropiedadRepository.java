package cl.habitar.repositorio;

import cl.habitar.datos.PersistenciaException;
import cl.habitar.datos.PropiedadDAO;
import cl.habitar.datos.PropietarioDAO;
import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Propiedad;
import cl.habitar.modelo.Propietario;

import java.util.ArrayList;
import java.util.Iterator;

public class PropiedadRepository {

    private PropiedadDAO propiedadDAO;
    private PropietarioDAO propietarioDAO;
    private ArrayList<Propiedad> propiedades = new ArrayList<>();

    public PropiedadRepository(PropiedadDAO propiedadDAO, PropietarioDAO propietarioDAO) {
        this.propiedadDAO = propiedadDAO;
        this.propietarioDAO = propietarioDAO;
    }

    public void cargar() throws PersistenciaException, DatoInvalidoException {
        propiedades.clear();
        propiedades.addAll(propiedadDAO.listar());
    }

    public ArrayList<Propiedad> buscar(String texto) {
        return buscar(texto, "Todos");
    }
    public ArrayList<Propiedad> buscar(String texto, String tipo) {
        ArrayList<Propiedad> resultado = new ArrayList<>();
        String buscado = texto.trim().toLowerCase();

        for (Propiedad p : propiedades) {
            Propietario dueno = p.getPropietario();
            boolean cumpleTipo = tipo.equals("Todos") || p.getTipo().equals(tipo);
            boolean cumpleTexto = p.getCodigo().toLowerCase().contains(buscado)
                    || dueno.getRut().toLowerCase().contains(buscado)
                    || dueno.getNombre().toLowerCase().contains(buscado)
                    || dueno.getCorreo().toLowerCase().contains(buscado);

            if (cumpleTipo && cumpleTexto) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public ArrayList<Propietario> listarPropietarios()
            throws PersistenciaException, DatoInvalidoException {
        return propietarioDAO.listar();
    }

    public void registrar(Propiedad nueva, boolean propietarioNuevo)
            throws PersistenciaException, DatoInvalidoException {
        for (Propiedad p : propiedades) {
            if (p.getCodigo().equals(nueva.getCodigo())) {
                throw new DatoInvalidoException("Ya existe una propiedad con ese código.");
            }
        }
        if (propietarioNuevo) {
            registrarPropietario(nueva.getPropietario());
        }
        propiedadDAO.insertar(nueva);
        propiedades.add(nueva);
    }

    public void actualizar(Propiedad editada, boolean propietarioNuevo)
            throws PersistenciaException, DatoInvalidoException {
        validarModificable(editada.getCodigo());
        if (propietarioNuevo) {
            registrarPropietario(editada.getPropietario());
        }
        propiedadDAO.actualizar(editada);
        cargar();
    }

    public void avanzarEstado(Propiedad p) throws PersistenciaException, DatoInvalidoException {
        p.avanzarEstado();
        try {
            propiedadDAO.actualizarEstado(p);
        } catch (PersistenciaException e) {
            cargar();
            throw e;
        }
    }

    public void eliminar(String codigo) throws PersistenciaException, DatoInvalidoException {
        validarModificable(codigo);
        propiedadDAO.eliminar(codigo);

        Iterator<Propiedad> iterador = propiedades.iterator();
        while (iterador.hasNext()) {
            if (iterador.next().getCodigo().equals(codigo)) {
                iterador.remove();
            }
        }
    }

    private void validarModificable(String codigo) throws DatoInvalidoException {
        for (Propiedad p : propiedades) {
            if (p.getCodigo().equals(codigo) && p.estaArrendada()) {
                throw new DatoInvalidoException("Una propiedad Arrendada no se puede modificar ni eliminar.");
            }
        }
    }

    private void registrarPropietario(Propietario nuevo)
            throws PersistenciaException, DatoInvalidoException {
        for (Propietario p : propietarioDAO.listar()) {
            if (p.getRut().equals(nuevo.getRut())) {
                throw new DatoInvalidoException("Ese RUT ya está registrado: selecciónalo de la lista.");
            }
        }
        propietarioDAO.insertar(nuevo);
    }
}
