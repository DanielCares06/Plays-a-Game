package cl.playsagame.playsagame.repository;

import cl.playsagame.playsagame.dao.*;
import cl.playsagame.playsagame.model.*;
import java.sql.SQLException;
import java.util.List;

public class SesionRepository {
    private final SesionDAO sesionDAO = new SesionDAOMySQL();
    private final ClienteDAO clienteDAO = new ClienteDAOMySQL();

    public List<Sesion> listar() throws SQLException {
        return sesionDAO.listar();
    }

    public Sesion buscarPorCodigo(String codigo) throws SQLException {
        return sesionDAO.buscarPorCodigo(codigo);
    }

    public void registrar(Sesion sesion) throws SQLException {
        if (clienteDAO.buscarPorRut(sesion.getCliente().getRut()) == null) {
            clienteDAO.insertar(sesion.getCliente());
        }
        sesionDAO.insertar(sesion);
    }

    public void avanzarEstado(String codigo) throws SQLException {
        Sesion s = sesionDAO.buscarPorCodigo(codigo);
        if (s == null) {
            throw new IllegalArgumentException("La sesión " + codigo + " no existe");
        }
        s.avanzarEstado();
        sesionDAO.actualizar(s);
    }

    private void verificarNoFinalizada(String codigo, String accion) throws SQLException {
        Sesion guardada = sesionDAO.buscarPorCodigo(codigo);
        if (guardada != null && guardada.getEstado().equals("Finalizada")) {
            throw new IllegalStateException("Una sesión finalizada no se puede " + accion);
        }
    }

    public void actualizar(Sesion sesion) throws SQLException {
        verificarNoFinalizada(sesion.getCodigo(), "editar");
        sesionDAO.actualizar(sesion);
    }

    public void eliminar(String codigo) throws SQLException {
        verificarNoFinalizada(codigo, "eliminar");
        sesionDAO.eliminar(codigo);
    }

    public Cliente buscarCliente(String rut) throws SQLException {
        return clienteDAO.buscarPorRut(rut);
    }
}