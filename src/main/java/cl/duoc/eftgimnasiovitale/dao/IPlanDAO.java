package cl.duoc.eftgimnasiovitale.dao;

import cl.duoc.eftgimnasiovitale.model.PlanEntrenamiento;
import java.sql.SQLException;
import java.util.List;

public interface IPlanDAO {
    void agregar(PlanEntrenamiento plan) throws SQLException;
    List<PlanEntrenamiento> buscarTodos() throws SQLException;
    boolean existeCodigo(String codigoPlan) throws SQLException;
    void actualizar(PlanEntrenamiento plan) throws SQLException;
    void eliminar(String codigoPlan, String tipoPlan) throws SQLException;
}