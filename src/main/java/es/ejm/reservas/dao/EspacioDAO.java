package es.ejm.reservas.dao;

import es.ejm.reservas.conexion.ConexionBD;
import es.ejm.reservas.modelo.Espacio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EspacioDAO {

    public void insertar(Espacio espacio) throws SQLException {
        String sql = "INSERT INTO espacios (nombre, tipo, ubicacion, capacidad, equipamiento, disponible) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, espacio.getNombre());
            ps.setString(2, espacio.getTipo());
            ps.setString(3, espacio.getUbicacion());
            ps.setInt(4, espacio.getCapacidad());
            ps.setString(5, espacio.getEquipamiento());
            ps.setBoolean(6, espacio.isDisponible());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    espacio.setIdEspacio(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(Espacio espacio) throws SQLException {
        String sql = "UPDATE espacios SET nombre = ?, tipo = ?, ubicacion = ?, capacidad = ?, equipamiento = ?, disponible = ? WHERE id_espacio = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, espacio.getNombre());
            ps.setString(2, espacio.getTipo());
            ps.setString(3, espacio.getUbicacion());
            ps.setInt(4, espacio.getCapacidad());
            ps.setString(5, espacio.getEquipamiento());
            ps.setBoolean(6, espacio.isDisponible());
            ps.setInt(7, espacio.getIdEspacio());
            ps.executeUpdate();
        }
    }

    public void actualizarDisponibilidad(int idEspacio, boolean disponible) throws SQLException {
        String sql = "UPDATE espacios SET disponible = ? WHERE id_espacio = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, disponible);
            ps.setInt(2, idEspacio);
            ps.executeUpdate();
        }
    }

    public void eliminar(int idEspacio) throws SQLException {
        String sql = "DELETE FROM espacios WHERE id_espacio = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEspacio);
            ps.executeUpdate();
        }
    }

    public List<Espacio> listarTodos() throws SQLException {
        List<Espacio> lista = new ArrayList<>();
        String sql = "SELECT id_espacio, nombre, tipo, ubicacion, capacidad, equipamiento, disponible FROM espacios ORDER BY id_espacio";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEspacio(rs));
            }
        }
        return lista;
    }

    public Espacio buscarPorId(int idEspacio) throws SQLException {
        String sql = "SELECT id_espacio, nombre, tipo, ubicacion, capacidad, equipamiento, disponible FROM espacios WHERE id_espacio = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEspacio(rs);
                }
            }
        }
        return null;
    }

    private Espacio mapearEspacio(ResultSet rs) throws SQLException {
        return new Espacio(
                rs.getInt("id_espacio"),
                rs.getString("nombre"),
                rs.getString("tipo"),
                rs.getString("ubicacion"),
                rs.getInt("capacidad"),
                rs.getString("equipamiento"),
                rs.getBoolean("disponible")
        );
    }
}