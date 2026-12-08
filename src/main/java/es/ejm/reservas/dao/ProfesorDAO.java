package es.ejm.reservas.dao;

import es.ejm.reservas.conexion.ConexionBD;
import es.ejm.reservas.modelo.Departamento;
import es.ejm.reservas.modelo.Profesor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProfesorDAO {

    public void insertar(Profesor profesor) throws SQLException {
        String sql = "INSERT INTO profesores (nombre, apellidos, email, id_departamento) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, profesor.getNombre());
            ps.setString(2, profesor.getApellidos());
            ps.setString(3, profesor.getEmail());
            ps.setInt(4, profesor.getDepartamento().getIdDepartamento());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    profesor.setIdProfesor(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(Profesor profesor) throws SQLException {
        String sql = "UPDATE profesores SET nombre = ?, apellidos = ?, email = ?, id_departamento = ? WHERE id_profesor = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, profesor.getNombre());
            ps.setString(2, profesor.getApellidos());
            ps.setString(3, profesor.getEmail());
            ps.setInt(4, profesor.getDepartamento().getIdDepartamento());
            ps.setInt(5, profesor.getIdProfesor());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProfesor) throws SQLException {
        String sql = "DELETE FROM profesores WHERE id_profesor = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProfesor);
            ps.executeUpdate();
        }
    }

    public List<Profesor> listarTodos() throws SQLException {
        List<Profesor> lista = new ArrayList<>();
        String sql = """
                SELECT p.id_profesor, p.nombre, p.apellidos, p.email,
                       d.id_departamento, d.nombre AS nombre_departamento
                FROM profesores p
                INNER JOIN departamentos d ON p.id_departamento = d.id_departamento
                ORDER BY p.id_profesor
                """;
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProfesor(rs));
            }
        }
        return lista;
    }

    public List<Profesor> listarPorDepartamento(int idDepartamento) throws SQLException {
        List<Profesor> lista = new ArrayList<>();
        String sql = """
                SELECT p.id_profesor, p.nombre, p.apellidos, p.email,
                       d.id_departamento, d.nombre AS nombre_departamento
                FROM profesores p
                INNER JOIN departamentos d ON p.id_departamento = d.id_departamento
                WHERE p.id_departamento = ?
                ORDER BY p.apellidos, p.nombre
                """;
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDepartamento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProfesor(rs));
                }
            }
        }
        return lista;
    }

    public Profesor buscarPorId(int idProfesor) throws SQLException {
        String sql = """
                SELECT p.id_profesor, p.nombre, p.apellidos, p.email,
                       d.id_departamento, d.nombre AS nombre_departamento
                FROM profesores p
                INNER JOIN departamentos d ON p.id_departamento = d.id_departamento
                WHERE p.id_profesor = ?
                """;
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProfesor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProfesor(rs);
                }
            }
        }
        return null;
    }

    private Profesor mapearProfesor(ResultSet rs) throws SQLException {
        Departamento dep = new Departamento(
                rs.getInt("id_departamento"),
                rs.getString("nombre_departamento")
        );
        return new Profesor(
                rs.getInt("id_profesor"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("email"),
                dep
        );
    }
}