package cl.playsagame.playsagame.dao;

import cl.playsagame.playsagame.model.Sesion;
import java.sql.SQLException;
import java.util.List;

public interface SesionDAO {
    void insertar(Sesion sesion) throws SQLException;
    void actualizar(Sesion sesion) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    Sesion buscarPorCodigo(String codigo) throws SQLException;
    List<Sesion> listar() throws SQLException;
}
