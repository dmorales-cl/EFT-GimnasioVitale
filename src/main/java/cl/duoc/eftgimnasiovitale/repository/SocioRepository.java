package cl.duoc.eftgimnasiovitale.repository;

import cl.duoc.eftgimnasiovitale.dao.ISocioDAO;
import cl.duoc.eftgimnasiovitale.dao.SocioDAO;
import cl.duoc.eftgimnasiovitale.model.Socio;
import java.sql.SQLException;
import java.util.List;

public class SocioRepository {

    private final ISocioDAO dao;

    public SocioRepository() {
        this.dao = new SocioDAO();
    }

    public SocioRepository(ISocioDAO dao) {
        this.dao = dao;
    }

    public void agregar(Socio socio) throws SQLException {
        dao.agregar(socio);
    }

    public List<Socio> buscarTodos() throws SQLException {
        return dao.buscarTodos();
    }

    public Socio buscarPorRut(String rut) throws SQLException {
        return dao.buscarPorRut(rut);
    }

    public void actualizar(Socio socio) throws SQLException {
        dao.actualizar(socio);
    }

    public void eliminar(String rut) throws SQLException {
        dao.eliminar(rut);
    }
}