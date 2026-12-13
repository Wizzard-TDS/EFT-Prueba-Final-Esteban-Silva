package cl.habitar.datos;

import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Propiedad;

import java.util.ArrayList;


public interface PropiedadDAO {

    ArrayList<Propiedad> listar() throws PersistenciaException, DatoInvalidoException;

    void insertar(Propiedad propiedad) throws PersistenciaException;

    void actualizar(Propiedad propiedad) throws PersistenciaException;

    void actualizarEstado(Propiedad propiedad) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
