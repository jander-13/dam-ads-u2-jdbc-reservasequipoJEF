package es.ejm.reservas.dao;

import es.ejm.reservas.conexion.ConexionBD;
import es.ejm.reservas.modelo.Departamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoDAO {

    public void insertar(Departamento departamento) throws SQLException {
        String sql = "INSERT INTO departamentos (nombre) VALUES (?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, departamento.getNombre());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    departamento.setIdDepartamento(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(Departamento departamento) throws SQLException {
        String sql = "UPDATE departamentos SET nombre = ? WHERE id_departamento = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, departamento.getNombre());
            ps.setInt(2, departamento.getIdDepartamento());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idDepartamento) throws SQLException {
        String sql = "DELETE FROM departamentos WHERE id_departamento = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDepartamento);
            ps.executeUpdate();
        }
    }

    public List<Departamento> listarTodos() throws SQLException {
        List<Departamento> lista = new ArrayList<>();
        String sql = "SELECT id_departamento, nombre FROM departamentos ORDER BY id_departamento";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Departamento d = new Departamento(
                        rs.getInt("id_departamento"),
                        rs.getString("nombre")
                );
                lista.add(d);
            }
        }
        return lista;
    }

    public Departamento buscarPorId(int idDepartamento) throws SQLException {
        String sql = "SELECT id_departamento, nombre FROM departamentos WHERE id_departamento = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDepartamento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Departamento(
                            rs.getInt("id_departamento"),
                            rs.getString("nombre")
                    );
                }
            }
        }
        return null;
    }
}