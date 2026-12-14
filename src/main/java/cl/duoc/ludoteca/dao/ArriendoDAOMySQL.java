package cl.duoc.ludoteca.dao;

import cl.duoc.ludoteca.excepcion.PersistenciaException;
import cl.duoc.ludoteca.modelo.Arriendo;
import cl.duoc.ludoteca.modelo.Estado;
import cl.duoc.ludoteca.modelo.JuegoDeMesa;
import cl.duoc.ludoteca.modelo.JuegoDeRol;
import cl.duoc.ludoteca.modelo.Socio;
import cl.duoc.ludoteca.modelo.Videojuego;
import cl.duoc.ludoteca.util.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDAOMySQL implements ArriendoDAO {

    @Override
    public void insertar(Arriendo a) throws PersistenciaException {
        String sql = "INSERT INTO arriendo (codigo, tipo, titulo_juego, fecha_arriendo, dias_arriendo, estado, rut_socio, "
                + "cantidad_jugadores, duracion_minutos, consola, clasificacion, sistema, cantidad_libros) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getTipo());
            ps.setString(3, a.getTituloJuego());
            ps.setDate(4, Date.valueOf(a.getFechaArriendo()));
            ps.setInt(5, a.getDiasArriendo());
            ps.setString(6, a.getEstado().name());
            ps.setString(7, a.getSocio().getRut());
            asignarEspecificos(ps, a, 8);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se insertó el arriendo.", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Arriendo a) throws PersistenciaException {
        String sql = "UPDATE arriendo SET titulo_juego = ?, fecha_arriendo = ?, dias_arriendo = ?, estado = ?, "
                + "cantidad_jugadores = ?, duracion_minutos = ?, consola = ?, clasificacion = ?, sistema = ?, "
                + "cantidad_libros = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getTituloJuego());
            ps.setDate(2, Date.valueOf(a.getFechaArriendo()));
            ps.setInt(3, a.getDiasArriendo());
            ps.setString(4, a.getEstado().name());
            asignarEspecificos(ps, a, 5);
            ps.setString(11, a.getCodigo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se actualizó el arriendo " + a.getCodigo() + ".", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM arriendo WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se eliminó el arriendo " + codigo + ".", null);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el arriendo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Arriendo> listar() throws PersistenciaException {
        String sql = "SELECT a.*, s.nombre_completo, s.telefono, s.correo "
                + "FROM arriendo a JOIN socio s ON a.rut_socio = s.rut ORDER BY a.codigo";
        List<Arriendo> lista = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los arriendos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM arriendo WHERE codigo = ?", codigo) > 0;
    }

    @Override
    public int contarPorSocio(String rut) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM arriendo WHERE rut_socio = ?", rut);
    }

    @Override
    public int contarNoDevueltosPorTipo(String tipo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM arriendo WHERE tipo = ? AND estado <> 'DEVUELTO'", tipo);
    }

    private int contar(String sql, String parametro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar la base de datos: " + e.getMessage(), e);
        }
    }

    /** Asigna 6 parámetros: jugadores, duración, consola, clasificación, sistema y libros. */
    private void asignarEspecificos(PreparedStatement ps, Arriendo a, int i) throws SQLException {
        ps.setNull(i, Types.INTEGER);
        ps.setNull(i + 1, Types.INTEGER);
        ps.setNull(i + 2, Types.VARCHAR);
        ps.setNull(i + 3, Types.VARCHAR);
        ps.setNull(i + 4, Types.VARCHAR);
        ps.setNull(i + 5, Types.INTEGER);
        if (a instanceof JuegoDeMesa m) {
            ps.setInt(i, m.getCantidadJugadores());
            ps.setInt(i + 1, m.getDuracionMinutos());
        } else if (a instanceof Videojuego v) {
            ps.setString(i + 2, v.getConsola());
            ps.setString(i + 3, v.getClasificacion());
        } else if (a instanceof JuegoDeRol r) {
            ps.setString(i + 4, r.getSistema());
            ps.setInt(i + 5, r.getCantidadLibros());
        }
    }

    private Arriendo mapear(ResultSet rs) throws SQLException {
        Socio socio = new Socio(rs.getString("rut_socio"), rs.getString("nombre_completo"),
                rs.getString("telefono"), rs.getString("correo"));
        String codigo = rs.getString("codigo");
        String titulo = rs.getString("titulo_juego");
        LocalDate fecha = rs.getDate("fecha_arriendo").toLocalDate();
        int dias = rs.getInt("dias_arriendo");
        Estado estado = Estado.valueOf(rs.getString("estado"));
        return switch (rs.getString("tipo")) {
            case "Juego de mesa" -> new JuegoDeMesa(codigo, titulo, fecha, dias, estado, socio,
                    rs.getInt("cantidad_jugadores"), rs.getInt("duracion_minutos"));
            case "Videojuego" -> new Videojuego(codigo, titulo, fecha, dias, estado, socio,
                    rs.getString("consola"), rs.getString("clasificacion"));
            default -> new JuegoDeRol(codigo, titulo, fecha, dias, estado, socio,
                    rs.getString("sistema"), rs.getInt("cantidad_libros"));
        };
    }
}
