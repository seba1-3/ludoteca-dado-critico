package cl.duoc.ludoteca.dao;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.modelo.Socio;
import cl.duoc.ludoteca.util.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOMySQL implements SocioDAO {

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.setString(4, socio.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo registrar el socio.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el socio: " + e.getMessage(), e);
        }
    }

    @Override
    public Socio buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socio WHERE rut = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el socio: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Socio> listar() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM socio ORDER BY nombre_completo";
        List<Socio> socios = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                socios.add(mapear(rs));
            }
            return socios;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los socios: " + e.getMessage(), e);
        }
    }

    private Socio mapear(ResultSet rs) throws SQLException {
        return new Socio(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"), rs.getString("correo"));
    }
}
