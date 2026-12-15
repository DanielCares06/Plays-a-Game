package cl.playsagame.playsagame.dao;

import cl.playsagame.playsagame.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;

public class SesionDAOMySQL implements SesionDAO{
    private static final String SELECT_BASE =
            "SELECT s.CODIGO, s.RUT_CLIENTE, s.NOMBRE_JUEGO, s.HORAS, s.ESTADO, s.TIPO, s.MODELO, s.JUGADORES, s.EQUIPO, s.ACCESORIO, c.NOMBRE, c.CELULAR "
            + "FROM sesion s JOIN cliente c ON s.RUT_CLIENTE = c.RUT";

    @Override
    public void insertar(Sesion sesion) throws SQLException {
        String sql = "INSERT INTO sesion (CODIGO, RUT_CLIENTE, NOMBRE_JUEGO, HORAS, ESTADO, TIPO, MODELO, JUGADORES, EQUIPO, ACCESORIO) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sesion.getCodigo());
            ps.setString(2, sesion.getCliente().getRut());
            ps.setString(3, sesion.getJuego());
            ps.setInt(4, sesion.getHoras());
            ps.setString(5, sesion.getEstado());
            if (sesion instanceof SesionConsola) {
                SesionConsola c = (SesionConsola) sesion;
                ps.setString(6, "Consola");
                ps.setString(7, c.getModelo());
                ps.setInt(8, c.getJugadores());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else {
                SesionComputador p = (SesionComputador) sesion;
                ps.setString(6, "Computador");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, p.getEquipo());
                ps.setString(10, p.getAccesorio());
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Sesion sesion) throws SQLException {
        String sql = "UPDATE sesion SET NOMBRE_JUEGO=?, HORAS=?, ESTADO=?, MODELO=?, JUGADORES=?, EQUIPO=?, ACCESORIO=? WHERE CODIGO=?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sesion.getJuego());
            ps.setInt(2, sesion.getHoras());
            ps.setString(3, sesion.getEstado());
            if (sesion instanceof SesionConsola) {
                SesionConsola c = (SesionConsola) sesion;
                ps.setString(4, c.getModelo());
                ps.setInt(5, c.getJugadores());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            } else {
                SesionComputador p = (SesionComputador) sesion;
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.INTEGER);
                ps.setString(6, p.getEquipo());
                ps.setString(7, p.getAccesorio());
            }
            ps.setString(8, sesion.getCodigo());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM sesion WHERE CODIGO = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    @Override
    public Sesion buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + " WHERE s.CODIGO = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Sesion> listar() throws SQLException {
        List<Sesion> sesiones = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY s.CODIGO");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sesiones.add(mapear(rs));
            }
        }
        return sesiones;
    }

    private Sesion mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("RUT_CLIENTE"), rs.getString("NOMBRE"), rs.getString("CELULAR"));
        if (rs.getString("TIPO").equals("Consola")) {
            return new SesionConsola(rs.getString("CODIGO"), cliente, rs.getString("NOMBRE_JUEGO"), rs.getInt("HORAS"), rs.getString("ESTADO"), rs.getString("MODELO"), rs.getInt("JUGADORES"));
        }
        return new SesionComputador(rs.getString("CODIGO"), cliente, rs.getString("NOMBRE_JUEGO"), rs.getInt("HORAS"), rs.getString("ESTADO"), rs.getString("EQUIPO"), rs.getString("ACCESORIO"));
    }
}
