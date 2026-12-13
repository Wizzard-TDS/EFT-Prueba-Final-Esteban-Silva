package cl.habitar.datos;

import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Propietario;

import java.util.ArrayList;

public interface PropietarioDAO {

    ArrayList<Propietario> listar() throws PersistenciaException, DatoInvalidoException;

    void insertar(Propietario propietario) throws PersistenciaException;
}
