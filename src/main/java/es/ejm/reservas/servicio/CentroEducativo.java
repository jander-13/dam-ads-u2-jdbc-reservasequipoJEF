package es.ejm.reservas.servicio;

import es.ejm.reservas.dao.DepartamentoDAO;
import es.ejm.reservas.dao.EspacioDAO;
import es.ejm.reservas.dao.ProfesorDAO;
import es.ejm.reservas.dao.ReservaDAO;
import es.ejm.reservas.modelo.Departamento;
import es.ejm.reservas.modelo.Espacio;
import es.ejm.reservas.modelo.EstadoReserva;
import es.ejm.reservas.modelo.Profesor;
import es.ejm.reservas.modelo.Reserva;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

public class CentroEducativo {
    private final DepartamentoDAO departamentoDAO;
    private final ProfesorDAO profesorDAO;
    private final EspacioDAO espacioDAO;
    private final ReservaDAO reservaDAO;

    public CentroEducativo() {
        this.departamentoDAO = new DepartamentoDAO();
        this.profesorDAO = new ProfesorDAO();
        this.espacioDAO = new EspacioDAO();
        this.reservaDAO = new ReservaDAO();
    }

    // ==================== DEPARTAMENTOS ====================

    public void altaDepartamento(Departamento departamento) throws Exception {
        if (departamento == null || departamento.getNombre() == null || departamento.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del departamento es obligatorio.");
        }
        for (Departamento d : departamentoDAO.listarTodos()) {
            if (d.getNombre().equalsIgnoreCase(departamento.getNombre().trim())) {
                throw new IllegalArgumentException("Ya existe un departamento con ese nombre.");
            }
        }
        departamento.setNombre(departamento.getNombre().trim());
        departamentoDAO.insertar(departamento);
    }

    public void modificarDepartamento(Departamento departamento) throws Exception {
        if (departamento == null || departamento.getNombre() == null || departamento.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del departamento es obligatorio.");
        }
        for (Departamento d : departamentoDAO.listarTodos()) {
            if (d.getIdDepartamento() != departamento.getIdDepartamento()
                    && d.getNombre().equalsIgnoreCase(departamento.getNombre().trim())) {
                throw new IllegalArgumentException("Ya existe otro departamento con ese nombre.");
            }
        }
        departamento.setNombre(departamento.getNombre().trim());
        departamentoDAO.actualizar(departamento);
    }

    public void bajaDepartamento(int idDepartamento) throws Exception {
        List<Profesor> profesores = profesorDAO.listarPorDepartamento(idDepartamento);
        if (!profesores.isEmpty()) {
            throw new IllegalStateException("No se puede eliminar el departamento porque tiene profesores asociados.");
        }
        departamentoDAO.eliminar(idDepartamento);
    }

    public List<Departamento> getDepartamentos() throws SQLException {
        return departamentoDAO.listarTodos();
    }

    // ==================== PROFESORES ====================

    public void altaProfesor(Profesor profesor) throws Exception {
        validarDatosProfesor(profesor);
        if (departamentoDAO.buscarPorId(profesor.getDepartamento().getIdDepartamento()) == null) {
            throw new IllegalArgumentException("El departamento seleccionado no existe.");
        }
        for (Profesor p : profesorDAO.listarTodos()) {
            if (p.getEmail().equalsIgnoreCase(profesor.getEmail().trim())) {
                throw new IllegalArgumentException("Ya existe un profesor con ese email.");
            }
        }
        profesorDAO.insertar(profesor);
    }

    public void modificarProfesor(Profesor profesor) throws Exception {
        validarDatosProfesor(profesor);
        if (departamentoDAO.buscarPorId(profesor.getDepartamento().getIdDepartamento()) == null) {
            throw new IllegalArgumentException("El departamento seleccionado no existe.");
        }
        for (Profesor p : profesorDAO.listarTodos()) {
            if (p.getIdProfesor() != profesor.getIdProfesor()
                    && p.getEmail().equalsIgnoreCase(profesor.getEmail().trim())) {
                throw new IllegalArgumentException("Ya existe otro profesor con ese email.");
            }
        }
        profesorDAO.actualizar(profesor);
    }

    public void bajaProfesor(int idProfesor) throws Exception {
        List<Reserva> reservas = reservaDAO.listarPorProfesor(idProfesor);
        if (!reservas.isEmpty()) {
            throw new IllegalStateException("No se puede eliminar el profesor porque tiene reservas asociadas.");
        }
        profesorDAO.eliminar(idProfesor);
    }

    public List<Profesor> getProfesores() throws SQLException {
        return profesorDAO.listarTodos();
    }

    public List<Profesor> getProfesoresPorDepartamento(int idDepartamento) throws SQLException {
        return profesorDAO.listarPorDepartamento(idDepartamento);
    }

    private void validarDatosProfesor(Profesor profesor) {
        if (profesor == null) {
            throw new IllegalArgumentException("Los datos del profesor no pueden ser nulos.");
        }
        if (profesor.getNombre() == null || profesor.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del profesor es obligatorio.");
        }
        if (profesor.getApellidos() == null || profesor.getApellidos().isBlank()) {
            throw new IllegalArgumentException("Los apellidos del profesor son obligatorios.");
        }
        if (profesor.getEmail() == null || profesor.getEmail().isBlank()) {
            throw new IllegalArgumentException("El email del profesor es obligatorio.");
        }
        if (profesor.getDepartamento() == null) {
            throw new IllegalArgumentException("Debe seleccionar un departamento.");
        }
    }

    // ==================== ESPACIOS ====================

    public void altaEspacio(Espacio espacio) throws Exception {
        validarDatosEspacio(espacio);
        for (Espacio e : espacioDAO.listarTodos()) {
            if (e.getNombre().equalsIgnoreCase(espacio.getNombre().trim())) {
                throw new IllegalArgumentException("Ya existe un espacio con ese nombre.");
            }
        }
        espacioDAO.insertar(espacio);
    }

    public void modificarEspacio(Espacio espacio) throws Exception {
        validarDatosEspacio(espacio);
        for (Espacio e : espacioDAO.listarTodos()) {
            if (e.getIdEspacio() != espacio.getIdEspacio()
                    && e.getNombre().equalsIgnoreCase(espacio.getNombre().trim())) {
                throw new IllegalArgumentException("Ya existe otro espacio con ese nombre.");
            }
        }
        espacioDAO.actualizar(espacio);
    }

    public void modificarDisponibilidadEspacio(int idEspacio, boolean disponible) throws SQLException {
        espacioDAO.actualizarDisponibilidad(idEspacio, disponible);
    }

    public void bajaEspacio(int idEspacio) throws Exception {
        List<Reserva> reservas = reservaDAO.listarPorEspacio(idEspacio);
        if (!reservas.isEmpty()) {
            throw new IllegalStateException("No se puede eliminar el espacio porque tiene reservas asociadas.");
        }
        espacioDAO.eliminar(idEspacio);
    }

    public List<Espacio> getEspacios() throws SQLException {
        return espacioDAO.listarTodos();
    }

    private void validarDatosEspacio(Espacio espacio) {
        if (espacio == null) {
            throw new IllegalArgumentException("Los datos del espacio no pueden ser nulos.");
        }
        if (espacio.getNombre() == null || espacio.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del espacio es obligatorio.");
        }
        if (espacio.getTipo() == null || espacio.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo de espacio es obligatorio.");
        }
        if (espacio.getUbicacion() == null || espacio.getUbicacion().isBlank()) {
            throw new IllegalArgumentException("La ubicación del espacio es obligatoria.");
        }
        if (espacio.getCapacidad() <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0.");
        }
    }

    // ==================== RESERVAS ====================

    public void crearReserva(Reserva reserva) throws Exception {
        if (reserva == null || reserva.getFecha() == null || reserva.getHoraInicio() == null || reserva.getHoraFin() == null) {
            throw new IllegalArgumentException("La fecha y las horas de inicio y fin son obligatorias.");
        }
        if (reserva.getProfesor() == null || reserva.getEspacio() == null) {
            throw new IllegalArgumentException("Debe seleccionar un profesor y un espacio.");
        }
        if (reserva.getMotivo() == null || reserva.getMotivo().isBlank()) {
            throw new IllegalArgumentException("El motivo de la reserva es obligatorio.");
        }
        if (!reserva.getHoraFin().isAfter(reserva.getHoraInicio())) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la hora de inicio.");
        }
        if (reserva.getNumeroAsistentes() <= 0) {
            throw new IllegalArgumentException("El número de asistentes debe ser mayor que 0.");
        }

        Espacio espacioActual = espacioDAO.buscarPorId(reserva.getEspacio().getIdEspacio());
        if (espacioActual == null) {
            throw new IllegalArgumentException("El espacio seleccionado no existe.");
        }
        if (!espacioActual.isDisponible()) {
            throw new IllegalStateException("El espacio seleccionado no está disponible.");
        }
        if (reserva.getNumeroAsistentes() > espacioActual.getCapacidad()) {
            throw new IllegalArgumentException("El número de asistentes (" + reserva.getNumeroAsistentes()
                    + ") supera la capacidad del espacio (" + espacioActual.getCapacidad() + ").");
        }

        if (profesorDAO.buscarPorId(reserva.getProfesor().getIdProfesor()) == null) {
            throw new IllegalArgumentException("El profesor seleccionado no existe.");
        }


        for (Reserva existente : reservaDAO.listarTodas()) {
            if (existente.getEstado() == EstadoReserva.CANCELADA) {
                continue;
            }
            if (existente.getFecha().equals(reserva.getFecha())
                    && haySolapamiento(reserva.getHoraInicio(), reserva.getHoraFin(), existente.getHoraInicio(), existente.getHoraFin())) {

                if (existente.getEspacio().getIdEspacio() == espacioActual.getIdEspacio()) {
                    throw new IllegalStateException("El espacio ya está reservado en ese horario ("
                            + existente.getHoraInicio() + " - " + existente.getHoraFin() + ").");
                }
                if (existente.getProfesor().getIdProfesor() == reserva.getProfesor().getIdProfesor()) {
                    throw new IllegalStateException("El profesor ya tiene otra reserva en ese horario ("
                            + existente.getHoraInicio() + " - " + existente.getHoraFin() + ").");
                }
            }
        }

        if (reserva.getEstado() == null) {
            reserva.setEstado(EstadoReserva.CONFIRMADA);
        }
        reservaDAO.insertar(reserva);
    }

    private boolean haySolapamiento(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {

        return inicio1.isBefore(fin2) && fin1.isAfter(inicio2);
    }

    public void cancelarReserva(int idReserva) throws SQLException {
        reservaDAO.cancelar(idReserva);
    }

    public List<Reserva> getReservas() throws SQLException {
        return reservaDAO.listarTodas();
    }

    public List<Reserva> getReservasPorProfesor(int idProfesor) throws SQLException {
        return reservaDAO.listarPorProfesor(idProfesor);
    }

    public List<Reserva> getReservasPorEspacio(int idEspacio) throws SQLException {
        return reservaDAO.listarPorEspacio(idEspacio);
    }

    public int contarReservasActivasProfesor(int idProfesor) throws SQLException {
        return reservaDAO.contarReservasActivasProfesor(idProfesor);
    }
}