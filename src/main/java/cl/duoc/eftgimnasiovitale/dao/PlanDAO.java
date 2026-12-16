package cl.duoc.eftgimnasiovitale.dao;

import cl.duoc.eftgimnasiovitale.model.PlanClases;
import cl.duoc.eftgimnasiovitale.model.PlanEntrenamiento;
import cl.duoc.eftgimnasiovitale.model.PlanSala;
import cl.duoc.eftgimnasiovitale.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlanDAO implements IPlanDAO {

    private final ConexionBD conexionBD = new ConexionBD();
    private final ISocioDAO socioDao = new SocioDAO();

    @Override
    public void agregar(PlanEntrenamiento plan) throws SQLException {
        String sqlBase = "INSERT INTO plan_entrenamiento (codigo_plan, tipo_plan, duracion_meses, estado, rut_socio) VALUES (?, ?, ?, ?, ?)";
        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sqlBase)
        ) {
            sentencia.setString(1, plan.getCodigoPlan());
            sentencia.setString(2, plan.getTipoPlan());
            sentencia.setInt(3, plan.getDuracionMeses());
            sentencia.setString(4, plan.getEstado());
            sentencia.setString(5, plan.getSocio().getRut());
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo registrar el plan base.");
            }
        }

        if ("SALA".equals(plan.getTipoPlan())) {
            PlanSala sala = (PlanSala) plan;
            String sqlSala = "INSERT INTO plan_sala (codigo_plan, turno_acceso, incluye_zona_funcional) VALUES (?, ?, ?)";
            try (
                    Connection conexion = conexionBD.obtenerConexion();
                    PreparedStatement sentencia = conexion.prepareStatement(sqlSala)
            ) {
                sentencia.setString(1, sala.getCodigoPlan());
                sentencia.setString(2, sala.getTurnoAcceso());
                sentencia.setBoolean(3, sala.isIncluyeZonaFuncional());
                int filas = sentencia.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se pudo registrar el detalle de Plan Sala.");
                }
            }
        } else {
            PlanClases clases = (PlanClases) plan;
            String sqlClases = "INSERT INTO plan_clases (codigo_plan, disciplina, pase_libre_multiclase) VALUES (?, ?, ?)";
            try (
                    Connection conexion = conexionBD.obtenerConexion();
                    PreparedStatement sentencia = conexion.prepareStatement(sqlClases)
            ) {
                sentencia.setString(1, clases.getCodigoPlan());
                sentencia.setString(2, clases.getDisciplina());
                sentencia.setBoolean(3, clases.isPaseLibreMulticlase());
                int filas = sentencia.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se pudo registrar el detalle de Plan Clases.");
                }
            }
        }
    }

    @Override
    public List<PlanEntrenamiento> buscarTodos() throws SQLException {
        String sql = "SELECT codigo_plan, tipo_plan, duracion_meses, estado, rut_socio FROM plan_entrenamiento ORDER BY codigo_plan";
        List<PlanEntrenamiento> planes = new ArrayList<>();

        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                String codigo = resultado.getString("codigo_plan");
                String tipo = resultado.getString("tipo_plan");
                int duracion = resultado.getInt("duracion_meses");
                String estado = resultado.getString("estado");
                String rutSocio = resultado.getString("rut_socio");

                Socio socio = socioDao.buscarPorRut(rutSocio);

                if ("SALA".equals(tipo)) {
                    String sqlSala = "SELECT turno_acceso, incluye_zona_funcional FROM plan_sala WHERE codigo_plan = ?";
                    try (PreparedStatement sentenciaSala = conexion.prepareStatement(sqlSala)) {
                        sentenciaSala.setString(1, codigo);
                        try (ResultSet resSala = sentenciaSala.executeQuery()) {
                            if (resSala.next()) {
                                planes.add(new PlanSala(
                                        codigo, duracion, estado, socio,
                                        resSala.getString("turno_acceso"),
                                        resSala.getBoolean("incluye_zona_funcional")
                                ));
                            }
                        }
                    }
                } else {
                    String sqlClases = "SELECT disciplina, pase_libre_multiclase FROM plan_clases WHERE codigo_plan = ?";
                    try (PreparedStatement sentenciaClases = conexion.prepareStatement(sqlClases)) {
                        sentenciaClases.setString(1, codigo);
                        try (ResultSet resClases = sentenciaClases.executeQuery()) {
                            if (resClases.next()) {
                                planes.add(new PlanClases(
                                        codigo, duracion, estado, socio,
                                        resClases.getString("disciplina"),
                                        resClases.getBoolean("pase_libre_multiclase")
                                ));
                            }
                        }
                    }
                }
            }
        }
        return planes;
    }

    @Override
    public boolean existeCodigo(String codigoPlan) throws SQLException {
        String sql = "SELECT codigo_plan FROM plan_entrenamiento WHERE codigo_plan = ?";
        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, codigoPlan);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }

    @Override
    public void actualizar(PlanEntrenamiento plan) throws SQLException {
        String sqlBase = "UPDATE plan_entrenamiento SET duracion_meses = ?, estado = ?, rut_socio = ? WHERE codigo_plan = ?";
        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sqlBase)
        ) {
            sentencia.setInt(1, plan.getDuracionMeses());
            sentencia.setString(2, plan.getEstado());
            sentencia.setString(3, plan.getSocio().getRut());
            sentencia.setString(4, plan.getCodigoPlan());
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el plan base a actualizar.");
            }
        }

        if ("SALA".equals(plan.getTipoPlan())) {
            PlanSala sala = (PlanSala) plan;
            String sqlSala = "UPDATE plan_sala SET turno_acceso = ?, incluye_zona_funcional = ? WHERE codigo_plan = ?";
            try (
                    Connection conexion = conexionBD.obtenerConexion();
                    PreparedStatement sentencia = conexion.prepareStatement(sqlSala)
            ) {
                sentencia.setString(1, sala.getTurnoAcceso());
                sentencia.setBoolean(2, sala.isIncluyeZonaFuncional());
                sentencia.setString(3, sala.getCodigoPlan());
                int filas = sentencia.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró el detalle de Plan Sala a actualizar.");
                }
            }
        } else {
            PlanClases clases = (PlanClases) plan;
            String sqlClases = "UPDATE plan_clases SET disciplina = ?, pase_libre_multiclase = ? WHERE codigo_plan = ?";
            try (
                    Connection conexion = conexionBD.obtenerConexion();
                    PreparedStatement sentencia = conexion.prepareStatement(sqlClases)
            ) {
                sentencia.setString(1, clases.getDisciplina());
                sentencia.setBoolean(2, clases.isPaseLibreMulticlase());
                sentencia.setString(3, clases.getCodigoPlan());
                int filas = sentencia.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró el detalle de Plan Clases a actualizar.");
                }
            }
        }
    }

    @Override
    public void eliminar(String codigoPlan, String tipoPlan) throws SQLException {
        String sqlHija = "SALA".equals(tipoPlan)
                ? "DELETE FROM plan_sala WHERE codigo_plan = ?"
                : "DELETE FROM plan_clases WHERE codigo_plan = ?";

        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentenciaHija = conexion.prepareStatement(sqlHija)
        ) {
            sentenciaHija.setString(1, codigoPlan);
            sentenciaHija.executeUpdate();
        }

        String sqlPadre = "DELETE FROM plan_entrenamiento WHERE codigo_plan = ?";
        try (
                Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentenciaPadre = conexion.prepareStatement(sqlPadre)
        ) {
            sentenciaPadre.setString(1, codigoPlan);
            int filas = sentenciaPadre.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se encontró el plan a eliminar.");
            }
        }
    }
}