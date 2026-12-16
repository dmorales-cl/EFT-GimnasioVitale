package cl.duoc.eftgimnasiovitale.repository;

import cl.duoc.eftgimnasiovitale.dao.IPlanDAO;
import cl.duoc.eftgimnasiovitale.dao.PlanDAO;
import cl.duoc.eftgimnasiovitale.model.PlanEntrenamiento;
import java.sql.SQLException;
import java.util.List;

public class PlanRepository {

    private final IPlanDAO dao;

    public PlanRepository() {
        this.dao = new PlanDAO();
    }

    public PlanRepository(IPlanDAO dao) {
        this.dao = dao;
    }

    public void agregar(PlanEntrenamiento plan) throws SQLException {
        dao.agregar(plan);
    }

    public List<PlanEntrenamiento> buscarTodos() throws SQLException {
        return dao.buscarTodos();
    }

    public boolean existeCodigo(String codigoPlan) throws SQLException {
        return dao.existeCodigo(codigoPlan);
    }

    public void actualizar(PlanEntrenamiento plan) throws SQLException {
        dao.actualizar(plan);
    }

    public void eliminar(String codigoPlan, String tipoPlan) throws SQLException {
        dao.eliminar(codigoPlan, tipoPlan);
    }
}