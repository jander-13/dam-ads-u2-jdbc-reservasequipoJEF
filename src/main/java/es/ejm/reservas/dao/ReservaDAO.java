package es.ejm.reservas.dao;

import es.ejm.reservas.conexion.ConexionBD;
import es.ejm.reservas.modelo.Departamento;
import es.ejm.reservas.modelo.Espacio;
import es.ejm.reservas.modelo.EstadoReserva;
import es.ejm.reservas.modelo.Profesor;
import es.ejm.reservas.modelo.Reserva;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    private static final String SELECT_BASE = """
            SELECT r.id_reserva, r.fecha, r.hora_inicio, r.hora_fin,
                   r.numero_asistentes, r.estado, r.motivo,
                   p.id_profesor, p.nombre AS nombre_profesor, p.apellidos, p.email,
                   d.id_departamento, d.nombre AS nombre_departamento,
                   e.id_espacio, e.nombre AS nombre_espacio, e.tipo, e.ubicacion,
                   e.capacidad, e.equipamiento, e.disponible
            FROM reservas r
            INNER JOIN profesores p ON r.id_profesor = p.id_profesor
            INNER JOIN departamentos d ON p.id_departamento = d.id_departamento
            INNER JOIN espacios e ON r.id_espacio = e.id_espacio
            """;

    public void insertar(Reserva reserva) throws SQLException {
        String sql = """
                INSERT INTO reservas (fecha, hora_inicio, hora_fin, id_profesor, id_espacio, numero_asistentes, estado, motivo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(reserva.getFecha()));
            ps.setTime(2, Time.valueOf(reserva.getHoraInicio()));
            ps.setTime(3, Time.valueOf(reserva.getHoraFin()));
            ps.setInt(4, reserva.getProfesor().getIdProfesor());
            ps.setInt(5, reserva.getEspacio().getIdEspacio());
            ps.setInt(6, reserva.getNumeroAsistentes());
            ps.setString(7, reserva.getEstado().name());
            ps.setString(8, reserva.getMotivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    reserva.setIdReserva(rs.getInt(1));
                }
            }
        }
    }

    public void cancelar(int idReserva) throws SQLException {
        String sql = "UPDATE reservas SET estado = 'CANCELADA' WHERE id_reserva = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    public List<Reserva> listarTodas() throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY r.fecha, r.hora_inicio";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    public List<Reserva> listarPorProfesor(int idProfesor) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE r.id_profesor = ? ORDER BY r.fecha, r.hora_inicio";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProfesor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    public List<Reserva> listarPorEspacio(int idEspacio) throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE r.id_espacio = ? ORDER BY r.fecha, r.hora_inicio";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEspacio);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    public int contarReservasActivasProfesor(int idProfesor) throws SQLException {
        String sql = "{? = call fn_contar_reservas_profesor(?)}";
        try (Connection con = ConexionBD.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.registerOutParameter(1, Types.INTEGER);
            cs.setInt(2, idProfesor);
            cs.execute();
            return cs.getInt(1);
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        Departamento dep = new Departamento(
                rs.getInt("id_departamento"),
                rs.getString("nombre_departamento")
        );
        Profesor prof = new Profesor(
                rs.getInt("id_profesor"),
                rs.getString("nombre_profesor"),
                rs.getString("apellidos"),
                rs.getString("email"),
                dep
        );
        Espacio esp = new Espacio(
                rs.getInt("id_espacio"),
                rs.getString("nombre_espacio"),
                rs.getString("tipo"),
                rs.getString("ubicacion"),
                rs.getInt("capacidad"),
                rs.getString("equipamiento"),
                rs.getBoolean("disponible")
        );
        return new Reserva(
                rs.getInt("id_reserva"),
                rs.getDate("fecha").toLocalDate(),
                rs.getTime("hora_inicio").toLocalTime(),
                rs.getTime("hora_fin").toLocalTime(),
                prof,
                esp,
                rs.getInt("numero_asistentes"),
                EstadoReserva.valueOf(rs.getString("estado")),
                rs.getString("motivo")
        );
    }
}