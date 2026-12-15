package cl.playsagame.playsagame.dao;

import cl.playsagame.playsagame.model.Cliente;
import java.sql.*;

public class ClienteDAOMySQL implements ClienteDAO{
    @Override
    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (RUT, NOMBRE, CELULAR) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCelular());
            ps.executeUpdate();
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT RUT, NOMBRE, CELULAR FROM cliente WHERE RUT = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getString("RUT"), rs.getString("NOMBRE"),
                            rs.getString("CELULAR"));
                }
            }
        }
        return null;
    }
}
