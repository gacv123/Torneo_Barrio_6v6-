package cl.duoc.torneofutbolito.dao;

import cl.duoc.torneofutbolito.conexion.ConexionBD;
import cl.duoc.torneofutbolito.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    private void guardarOActualizarDelegado(Connection conn, Delegado delegado) throws SQLException, PersistenciaException {
        String sql = "INSERT INTO delegado (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, delegado.getRut());
            ps.setString(2, delegado.getNombreCompleto());
            ps.setString(3, delegado.getTelefono());
            ps.executeUpdate();
        }
    }

    @Override
    public void guardar(Equipo equipo) throws PersistenciaException {
        String sql = "INSERT INTO inscripcion_equipo (codigo, tipo_equipo, nombre_equipo, cantidad_jugadores, " +
                "partidos_jugados, diferencia_gol, estado, barrio_origen, nivel_inicial, " +
                "torneos_previos, mejor_puesto, rut_delegado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarDelegado(conn, equipo.getDelegado());
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, equipo.getCodigo());
                    ps.setString(2, equipo.getTipoEquipo());
                    ps.setString(3, equipo.getNombreEquipo());
                    ps.setInt(4, equipo.getCantidadJugadores());
                    ps.setInt(5, equipo.getPartidosJugados());
                    ps.setInt(6, equipo.getDiferenciaGol());
                    ps.setString(7, equipo.getEstado().name());

                    if (equipo instanceof EquipoNuevo) {
                        EquipoNuevo n = (EquipoNuevo) equipo;
                        ps.setString(8, n.getBarrioOrigen());
                        ps.setString(9, n.getNivelInicial());
                        ps.setNull(10, Types.INTEGER);
                        ps.setNull(11, Types.VARCHAR);
                    } else {
                        EquipoHistorico h = (EquipoHistorico) equipo;
                        ps.setNull(8, Types.VARCHAR);
                        ps.setNull(9, Types.VARCHAR);
                        ps.setInt(10, h.getTorneosPrevios());
                        ps.setString(11, h.getMejorPuesto());
                    }
                    ps.setString(12, equipo.getDelegado().getRut());

                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No se pudo insertar el equipo en la base de datos.");
                    }
                }
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el equipo en BD: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        String sql = "UPDATE inscripcion_equipo SET nombre_equipo=?, cantidad_jugadores=?, partidos_jugados=?, " +
                "diferencia_gol=?, estado=?, barrio_origen=?, nivel_inicial=?, torneos_previos=?, " +
                "mejor_puesto=?, rut_delegado=? WHERE codigo=?";
        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                guardarOActualizarDelegado(conn, equipo.getDelegado());
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, equipo.getNombreEquipo());
                    ps.setInt(2, equipo.getCantidadJugadores());
                    ps.setInt(3, equipo.getPartidosJugados());
                    ps.setInt(4, equipo.getDiferenciaGol());
                    ps.setString(5, equipo.getEstado().name());

                    if (equipo instanceof EquipoNuevo) {
                        EquipoNuevo n = (EquipoNuevo) equipo;
                        ps.setString(6, n.getBarrioOrigen());
                        ps.setString(7, n.getNivelInicial());
                        ps.setNull(8, Types.INTEGER);
                        ps.setNull(9, Types.VARCHAR);
                    } else {
                        EquipoHistorico h = (EquipoHistorico) equipo;
                        ps.setNull(6, Types.VARCHAR);
                        ps.setNull(7, Types.VARCHAR);
                        ps.setInt(8, h.getTorneosPrevios());
                        ps.setString(9, h.getMejorPuesto());
                    }
                    ps.setString(10, equipo.getDelegado().getRut());
                    ps.setString(11, equipo.getCodigo());

                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException("No se encontró el equipo con código " + equipo.getCodigo() + " para actualizar.");
                    }
                }
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el equipo en BD: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM inscripcion_equipo WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el equipo con código " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public Equipo buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT e.*, d.nombre_completo, d.telefono FROM inscripcion_equipo e " +
                "JOIN delegado d ON e.rut_delegado = d.rut WHERE e.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEquipo(rs);
                }
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al buscar equipo: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Equipo> listarTodos() throws PersistenciaException {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT e.*, d.nombre_completo, d.telefono FROM inscripcion_equipo e " +
                "JOIN delegado d ON e.rut_delegado = d.rut ORDER BY e.codigo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearEquipo(rs));
            }
        } catch (SQLException | ValidacionNegocioException e) {
            throw new PersistenciaException("Error al listar equipos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Equipo mapearEquipo(ResultSet rs) throws SQLException, ValidacionNegocioException {
        Delegado delegado = new Delegado(
                rs.getString("rut_delegado"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
        String tipo = rs.getString("tipo_equipo");
        EstadoTorneo estado = EstadoTorneo.valueOf(rs.getString("estado"));

        if ("NUEVO".equals(tipo)) {
            return new EquipoNuevo(
                    rs.getString("codigo"),
                    rs.getString("nombre_equipo"),
                    rs.getInt("cantidad_jugadores"),
                    rs.getInt("partidos_jugados"),
                    rs.getInt("diferencia_gol"),
                    estado,
                    delegado,
                    rs.getString("barrio_origen"),
                    rs.getString("nivel_inicial")
            );
        } else {
            return new EquipoHistorico(
                    rs.getString("codigo"),
                    rs.getString("nombre_equipo"),
                    rs.getInt("cantidad_jugadores"),
                    rs.getInt("partidos_jugados"),
                    rs.getInt("diferencia_gol"),
                    estado,
                    delegado,
                    rs.getInt("torneos_previos"),
                    rs.getString("mejor_puesto")
            );
        }
    }
}