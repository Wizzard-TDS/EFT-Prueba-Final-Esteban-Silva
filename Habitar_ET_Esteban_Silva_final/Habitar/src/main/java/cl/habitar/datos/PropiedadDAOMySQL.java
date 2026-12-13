package cl.habitar.datos;

import cl.habitar.modelo.Casa;
import cl.habitar.modelo.DatoInvalidoException;
import cl.habitar.modelo.Departamento;
import cl.habitar.modelo.LocalComercial;
import cl.habitar.modelo.Propiedad;
import cl.habitar.modelo.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

public class PropiedadDAOMySQL implements PropiedadDAO {

    @Override
    public ArrayList<Propiedad> listar() throws PersistenciaException, DatoInvalidoException {
        ArrayList<Propiedad> lista = new ArrayList<>();
        String sql = "SELECT p.*, d.nombre, d.correo FROM propiedad p "
                + "JOIN propietario d ON p.rut_propietario = d.rut ORDER BY p.codigo";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearPropiedad(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
        return lista;
    }

    private Propiedad crearPropiedad(ResultSet rs) throws SQLException, DatoInvalidoException {
        Propietario dueno = new Propietario(rs.getString("rut_propietario"),
                rs.getString("nombre"), rs.getString("correo"));
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String comuna = rs.getString("comuna");
        int metros = rs.getInt("metros");
        int arriendo = rs.getInt("arriendo");

        Propiedad propiedad;
        if (tipo.equals("Departamento")) {
            propiedad = new Departamento(codigo, comuna, metros, arriendo, dueno,
                    rs.getInt("dormitorios"), rs.getInt("piso"));
        } else if (tipo.equals("Casa")) {
            propiedad = new Casa(codigo, comuna, metros, arriendo, dueno,
                    rs.getInt("terreno"), "Sí".equals(rs.getString("patio")));
        } else {
            propiedad = new LocalComercial(codigo, comuna, metros, arriendo, dueno,
                    rs.getInt("vitrina"), rs.getString("rubro"));
        }
        // El estado guardado se recupera avanzando paso a paso (R1)
        String estadoGuardado = rs.getString("estado");
        while (!propiedad.getEstado().equals(estadoGuardado)) {
            propiedad.avanzarEstado();
        }
        return propiedad;
    }

    @Override
    public void insertar(Propiedad p) throws PersistenciaException {
        String sql = "INSERT INTO propiedad (comuna, metros, arriendo, rut_propietario, "
                + "dormitorios, piso, terreno, patio, vitrina, rubro, codigo, tipo, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                llenarDatos(ps, p);
                ps.setString(11, p.getCodigo());
                ps.setString(12, p.getTipo());
                ps.setString(13, p.getEstado());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se guardó la propiedad.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
    }

    @Override
    public void actualizar(Propiedad p) throws PersistenciaException {
        String sql = "UPDATE propiedad SET comuna = ?, metros = ?, arriendo = ?, rut_propietario = ?, "
                + "dormitorios = ?, piso = ?, terreno = ?, patio = ?, vitrina = ?, rubro = ? "
                + "WHERE codigo = ? AND estado <> 'Arrendada'";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                llenarDatos(ps, p);
                ps.setString(11, p.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se actualizó la propiedad.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
    }

    @Override
    public void actualizarEstado(Propiedad p) throws PersistenciaException {
        String sql = "UPDATE propiedad SET estado = ? WHERE codigo = ? AND estado <> 'Arrendada'";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getEstado());
                ps.setString(2, p.getCodigo());
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se cambió el estado.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM propiedad WHERE codigo = ? AND estado <> 'Arrendada'";
        Connection con = null;

        try {
            con = Conexion.conectar();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, codigo);
                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se eliminó la propiedad.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(e.getMessage());
        } finally {
            Conexion.cerrar(con);
        }
    }

    private void llenarDatos(PreparedStatement ps, Propiedad p) throws SQLException {
        ps.setString(1, p.getComuna());
        ps.setInt(2, p.getMetros());
        ps.setInt(3, p.getArriendo());
        ps.setString(4, p.getPropietario().getRut());
        ps.setNull(5, Types.INTEGER);
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.INTEGER);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.INTEGER);
        ps.setNull(10, Types.VARCHAR);

        if (p instanceof Departamento) {
            Departamento d = (Departamento) p;
            ps.setInt(5, d.getDormitorios());
            ps.setInt(6, d.getPiso());
        } else if (p instanceof Casa) {
            Casa c = (Casa) p;
            ps.setInt(7, c.getTerreno());
            ps.setString(8, c.tienePatio() ? "Sí" : "No");
        } else {
            LocalComercial l = (LocalComercial) p;
            ps.setInt(9, l.getVitrina());
            ps.setString(10, l.getRubro());
        }
    }
}
