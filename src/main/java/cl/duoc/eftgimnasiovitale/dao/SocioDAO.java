package cl.duoc.eftgimnasiovitale.dao;

import cl.duoc.eftgimnasiovitale.model.Socio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO implements ISocioDAO {

    private final ConexionBD conexionBD = new ConexionBD();

    @Override
    public void agregar(Socio socio) throws SQLException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, socio.getRut());
            sentencia.setString(2, socio.getNombreCompleto());
            sentencia.setString(3, socio.getTelefono());
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se pudo insertar el socio en la base de datos.");
            }
        }
    }

    @Override
    public List<Socio> buscarTodos() throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";
        List<Socio> socios = new ArrayList<>();
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Socio socio = new Socio(
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono")
                );
                socios.add(socio);
            }
        }
        return socios;
    }

    @Override
    public Socio buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return new Socio(
                            resultado.getString("rut"),
                            resultado.getString("nombre_completo"),
                            resultado.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public void actualizar(Socio socio) throws SQLException {
        String sql = "UPDATE socio SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, socio.getNombreCompleto());
            sentencia.setString(2, socio.getTelefono());
            sentencia.setString(3, socio.getRut());
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se encontró el socio a actualizar.");
            }
        }
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM socio WHERE rut = ?";
        try (Connection conexion = conexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, rut);
            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se encontró el socio a eliminar.");
            }
        }
    }
}
