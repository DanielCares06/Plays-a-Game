package cl.playsagame.playsagame.dao;

import cl.playsagame.playsagame.model.Cliente;
import java.sql.SQLException;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
}
