package cl.duoc.eftgimnasiovitale.dao;

import cl.duoc.eftgimnasiovitale.model.Socio;
import java.sql.SQLException;
import java.util.List;

public interface ISocioDAO {
    void agregar(Socio socio) throws SQLException;
    List<Socio> buscarTodos() throws SQLException;
    Socio buscarPorRut(String rut) throws SQLException;
    void actualizar(Socio socio) throws SQLException;
    void eliminar(String rut) throws SQLException;
}