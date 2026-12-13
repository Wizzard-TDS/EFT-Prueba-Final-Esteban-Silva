package cl.habitar.datos;

import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PropietarioDAOMySQL implements PropietarioDAO {

    @Override
    public ArrayList<Propietario> listar() throws PersistenciaException, DatoInvalidoException {
        ArrayList<Propietario> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, correo FROM propietario ORDER BY nombre";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Propietario(rs.getString("rut"), rs.getString("nombre"),
                            rs.getString("correo")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
        return lista;
    }

    @Override
    public void insertar(Propietario p) throws PersistenciaException {
        String sql = "INSERT INTO propietario (rut, nombre, correo) VALUES (?, ?, ?)";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getRut());
                ps.setString(2, p.getNombre());
                ps.setString(3, p.getCorreo());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se guardó el propietario.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
    }
}
