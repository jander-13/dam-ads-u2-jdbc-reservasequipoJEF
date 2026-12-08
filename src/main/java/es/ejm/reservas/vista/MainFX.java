package es.ejm.reservas.vista;

import es.ejm.reservas.modelo.Departamento;
import es.ejm.reservas.modelo.Espacio;
import es.ejm.reservas.modelo.EstadoReserva;
import es.ejm.reservas.modelo.Profesor;
import es.ejm.reservas.modelo.Reserva;
import es.ejm.reservas.servicio.CentroEducativo;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainFX extends Application {
    private final BorderPane root = new BorderPane();
    private final CentroEducativo centro = new CentroEducativo();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        try {
            // Comprobación inicial de conexión con la base de datos
            centro.getDepartamentos();
        } catch (SQLException e) {
            mostrarError("Error de conexión con la base de datos", e.getMessage());
        }

        root.setTop(crearMenu());
        root.setCenter(pantallaInicio());
        stage.setScene(new Scene(root, 1100, 680));
        stage.setTitle("Gestión de reservas - Centro Educativo (JDBC)");
        stage.show();
    }

    private MenuBar crearMenu() {
        Menu archivo = new Menu("Archivo");
        MenuItem inicio = new MenuItem("Inicio");
        inicio.setOnAction(e -> root.setCenter(pantallaInicio()));
        MenuItem salir = new MenuItem("Salir");
        salir.setOnAction(e -> System.exit(0));
        archivo.getItems().addAll(inicio, salir);

        Menu dep = new Menu("Departamentos");
        MenuItem ldep = new MenuItem("Listar");
        ldep.setOnAction(e -> root.setCenter(pantallaDepartamentos()));
        MenuItem ndep = new MenuItem("Nuevo");
        ndep.setOnAction(e -> root.setCenter(pantallaFormularioDepartamento(null)));
        dep.getItems().addAll(ldep, ndep);

        Menu prof = new Menu("Profesores");
        MenuItem lprof = new MenuItem("Listar");
        lprof.setOnAction(e -> root.setCenter(pantallaProfesores()));
        MenuItem nprof = new MenuItem("Nuevo");
        nprof.setOnAction(e -> root.setCenter(pantallaFormularioProfesor(null)));
        prof.getItems().addAll(lprof, nprof);

        Menu esp = new Menu("Espacios");
        MenuItem lesp = new MenuItem("Listar");
        lesp.setOnAction(e -> root.setCenter(pantallaEspacios()));
        MenuItem nesp = new MenuItem("Nuevo");
        nesp.setOnAction(e -> root.setCenter(pantallaFormularioEspacio(null)));
        esp.getItems().addAll(lesp, nesp);

        Menu res = new Menu("Reservas");
        MenuItem lres = new MenuItem("Listar");
        lres.setOnAction(e -> root.setCenter(pantallaReservas()));
        MenuItem nres = new MenuItem("Nueva reserva");
        nres.setOnAction(e -> root.setCenter(pantallaNuevaReserva()));
        res.getItems().addAll(lres, nres);

        return new MenuBar(archivo, dep, prof, esp, res);
    }

    private VBox pantallaInicio() {
        VBox box = new VBox(12);
        box.setPadding(new Insets(30));
        Label t = new Label("GESTIÓN DE RESERVAS");
        t.setStyle("-fx-font-size:28px;-fx-font-weight:bold;");
        Label s = new Label("Fuente de datos: Base de datos relacional MariaDB (JDBC)");
        s.setStyle("-fx-font-size:16px;");
        box.getChildren().addAll(t, s, new Label("Utilice el menú superior para gestionar departamentos, profesores, espacios y reservas."));
        return box;
    }

    // ==================== DEPARTAMENTOS ====================

    private VBox pantallaDepartamentos() {
        TableView<Departamento> tabla = new TableView<>();
        TableColumn<Departamento, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdDepartamento())));
        TableColumn<Departamento, String> nombre = new TableColumn<>("Nombre");
        nombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        tabla.getColumns().addAll(id, nombre);

        try {
            cargar(tabla, centro.getDepartamentos());
        } catch (SQLException e) {
            mostrarError("Error al cargar departamentos", e.getMessage());
        }

        Button modificar = new Button("Modificar seleccionado");
        modificar.setOnAction(e -> {
            Departamento d = tabla.getSelectionModel().getSelectedItem();
            if (d == null) {
                mostrarError("Aviso", "Seleccione un departamento.");
                return;
            }
            root.setCenter(pantallaFormularioDepartamento(d));
        });

        Button eliminar = new Button("Eliminar seleccionado");
        eliminar.setOnAction(e -> {
            Departamento d = tabla.getSelectionModel().getSelectedItem();
            if (d == null) {
                mostrarError("Aviso", "Seleccione un departamento.");
                return;
            }
            try {
                centro.bajaDepartamento(d.getIdDepartamento());
                cargar(tabla, centro.getDepartamentos());
                mostrarInfo("Departamento eliminado correctamente.");
            } catch (Exception ex) {
                mostrarError("No se puede eliminar", ex.getMessage());
            }
        });

        return contenedor("DEPARTAMENTOS", tabla, modificar, eliminar);
    }

    private VBox pantallaFormularioDepartamento(Departamento existente) {
        TextField nombre = campo("Nombre del departamento");
        if (existente != null) {
            nombre.setText(existente.getNombre());
        }

        Button guardar = new Button("Guardar");
        guardar.setOnAction(e -> {
            try {
                if (existente == null) {
                    centro.altaDepartamento(new Departamento(nombre.getText().trim()));
                    mostrarInfo("Departamento creado.");
                } else {
                    existente.setNombre(nombre.getText().trim());
                    centro.modificarDepartamento(existente);
                    mostrarInfo("Departamento modificado.");
                }
                root.setCenter(pantallaDepartamentos());
            } catch (Exception ex) {
                mostrarError("Error", ex.getMessage());
            }
        });

        String titulo = existente == null ? "NUEVO DEPARTAMENTO" : "MODIFICAR DEPARTAMENTO";
        return formulario(titulo, new Control[]{nombre, guardar}, new String[]{"Nombre"});
    }

    // ==================== PROFESORES ====================

    private VBox pantallaProfesores() {
        TableView<Profesor> tabla = new TableView<>();
        TableColumn<Profesor, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdProfesor())));
        TableColumn<Profesor, String> nombre = new TableColumn<>("Nombre");
        nombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        TableColumn<Profesor, String> apellidos = new TableColumn<>("Apellidos");
        apellidos.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getApellidos()));
        TableColumn<Profesor, String> email = new TableColumn<>("Email");
        email.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));
        TableColumn<Profesor, String> dep = new TableColumn<>("Departamento");
        dep.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDepartamento() == null ? "" : d.getValue().getDepartamento().getNombre()));
        tabla.getColumns().addAll(id, nombre, apellidos, email, dep);

        ComboBox<Departamento> filtroDep = new ComboBox<>();
        filtroDep.setPromptText("Filtrar por departamento...");
        Button btnFiltrar = new Button("Filtrar");
        Button btnTodos = new Button("Ver todos");

        try {
            filtroDep.setItems(FXCollections.observableArrayList(centro.getDepartamentos()));
            cargar(tabla, centro.getProfesores());
        } catch (SQLException e) {
            mostrarError("Error al cargar profesores", e.getMessage());
        }

        btnFiltrar.setOnAction(e -> {
            Departamento d = filtroDep.getValue();
            if (d == null) {
                mostrarError("Aviso", "Seleccione un departamento para filtrar.");
                return;
            }
            try {
                cargar(tabla, centro.getProfesoresPorDepartamento(d.getIdDepartamento()));
            } catch (SQLException ex) {
                mostrarError("Error al filtrar", ex.getMessage());
            }
        });

        btnTodos.setOnAction(e -> {
            filtroDep.setValue(null);
            try {
                cargar(tabla, centro.getProfesores());
            } catch (SQLException ex) {
                mostrarError("Error al cargar profesores", ex.getMessage());
            }
        });

        Button modificar = new Button("Modificar seleccionado");
        modificar.setOnAction(e -> {
            Profesor p = tabla.getSelectionModel().getSelectedItem();
            if (p == null) {
                mostrarError("Aviso", "Seleccione un profesor.");
                return;
            }
            root.setCenter(pantallaFormularioProfesor(p));
        });

        Button eliminar = new Button("Eliminar seleccionado");
        eliminar.setOnAction(e -> {
            Profesor p = tabla.getSelectionModel().getSelectedItem();
            if (p == null) {
                mostrarError("Aviso", "Seleccione un profesor.");
                return;
            }
            try {
                centro.bajaProfesor(p.getIdProfesor());
                cargar(tabla, centro.getProfesores());
                mostrarInfo("Profesor eliminado correctamente.");
            } catch (Exception ex) {
                mostrarError("No se puede eliminar", ex.getMessage());
            }
        });

        // Invocación a la función almacenada mediante CallableStatement
        Button contarReservas = new Button("Contar reservas activas");
        contarReservas.setOnAction(e -> {
            Profesor p = tabla.getSelectionModel().getSelectedItem();
            if (p == null) {
                mostrarError("Aviso", "Seleccione un profesor.");
                return;
            }
            try {
                int total = centro.contarReservasActivasProfesor(p.getIdProfesor());
                mostrarInfo("El profesor " + p.getNombre() + " " + p.getApellidos()
                        + " tiene " + total + " reserva(s) activa(s) (no canceladas).");
            } catch (SQLException ex) {
                mostrarError("Error al consultar función almacenada", ex.getMessage());
            }
        });

        HBox barraFiltros = new HBox(10, new Label("Departamento:"), filtroDep, btnFiltrar, btnTodos);
        VBox vista = contenedor("PROFESORES", tabla, modificar, eliminar, contarReservas);
        vista.getChildren().add(1, barraFiltros);
        return vista;
    }

    private VBox pantallaFormularioProfesor(Profesor existente) {
        TextField nombre = campo("Nombre");
        TextField apellidos = campo("Apellidos");
        TextField email = campo("Email");
        ComboBox<Departamento> dep = new ComboBox<>();
        dep.setMaxWidth(Double.MAX_VALUE);

        try {
            dep.setItems(FXCollections.observableArrayList(centro.getDepartamentos()));
        } catch (SQLException e) {
            mostrarError("Error al cargar departamentos", e.getMessage());
        }

        if (existente != null) {
            nombre.setText(existente.getNombre());
            apellidos.setText(existente.getApellidos());
            email.setText(existente.getEmail());
            dep.setValue(existente.getDepartamento());
        }

        Button guardar = new Button("Guardar");
        guardar.setOnAction(e -> {
            try {
                if (existente == null) {
                    centro.altaProfesor(new Profesor(
                            nombre.getText().trim(),
                            apellidos.getText().trim(),
                            email.getText().trim(),
                            dep.getValue()));
                    mostrarInfo("Profesor creado.");
                } else {
                    existente.setNombre(nombre.getText().trim());
                    existente.setApellidos(apellidos.getText().trim());
                    existente.setEmail(email.getText().trim());
                    existente.setDepartamento(dep.getValue());
                    centro.modificarProfesor(existente);
                    mostrarInfo("Profesor modificado.");
                }
                root.setCenter(pantallaProfesores());
            } catch (Exception ex) {
                mostrarError("Error", ex.getMessage());
            }
        });

        String titulo = existente == null ? "NUEVO PROFESOR" : "MODIFICAR PROFESOR";
        return formulario(titulo,
                new Control[]{nombre, apellidos, email, dep, guardar},
                new String[]{"Nombre", "Apellidos", "Email", "Departamento"});
    }

    // ==================== ESPACIOS ====================

    private VBox pantallaEspacios() {
        TableView<Espacio> tabla = new TableView<>();
        TableColumn<Espacio, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdEspacio())));
        TableColumn<Espacio, String> nombre = new TableColumn<>("Nombre");
        nombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        TableColumn<Espacio, String> tipo = new TableColumn<>("Tipo");
        tipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        TableColumn<Espacio, String> ubicacion = new TableColumn<>("Ubicación");
        ubicacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUbicacion()));
        TableColumn<Espacio, Number> cap = new TableColumn<>("Capacidad");
        cap.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCapacidad()));
        TableColumn<Espacio, String> equip = new TableColumn<>("Equipamiento");
        equip.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEquipamiento()));
        TableColumn<Espacio, String> disponible = new TableColumn<>("Disponible");
        disponible.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isDisponible() ? "Sí" : "No"));
        tabla.getColumns().addAll(id, nombre, tipo, ubicacion, cap, equip, disponible);

        try {
            cargar(tabla, centro.getEspacios());
        } catch (SQLException e) {
            mostrarError("Error al cargar espacios", e.getMessage());
        }

        Button modificar = new Button("Modificar seleccionado");
        modificar.setOnAction(e -> {
            Espacio x = tabla.getSelectionModel().getSelectedItem();
            if (x == null) {
                mostrarError("Aviso", "Seleccione un espacio.");
                return;
            }
            root.setCenter(pantallaFormularioEspacio(x));
        });

        Button cambiar = new Button("Cambiar disponibilidad");
        cambiar.setOnAction(e -> {
            Espacio x = tabla.getSelectionModel().getSelectedItem();
            if (x == null) {
                mostrarError("Aviso", "Seleccione un espacio.");
                return;
            }
            try {
                centro.modificarDisponibilidadEspacio(x.getIdEspacio(), !x.isDisponible());
                cargar(tabla, centro.getEspacios());
            } catch (SQLException ex) {
                mostrarError("Error al actualizar disponibilidad", ex.getMessage());
            }
        });

        Button eliminar = new Button("Eliminar seleccionado");
        eliminar.setOnAction(e -> {
            Espacio x = tabla.getSelectionModel().getSelectedItem();
            if (x == null) {
                mostrarError("Aviso", "Seleccione un espacio.");
                return;
            }
            try {
                centro.bajaEspacio(x.getIdEspacio());
                cargar(tabla, centro.getEspacios());
                mostrarInfo("Espacio eliminado correctamente.");
            } catch (Exception ex) {
                mostrarError("No se puede eliminar", ex.getMessage());
            }
        });

        return contenedor("ESPACIOS", tabla, modificar, cambiar, eliminar);
    }

    private VBox pantallaFormularioEspacio(Espacio existente) {
        TextField nombre = campo("Nombre");
        TextField tipo = campo("Tipo (ej. AULA_INFORMATICA, LABORATORIO...)");
        TextField ubicacion = campo("Ubicación");
        TextField cap = campo("Capacidad");
        TextField equipamiento = campo("Equipamiento");
        CheckBox disponible = new CheckBox("Disponible");
        disponible.setSelected(true);

        if (existente != null) {
            nombre.setText(existente.getNombre());
            tipo.setText(existente.getTipo());
            ubicacion.setText(existente.getUbicacion());
            cap.setText(String.valueOf(existente.getCapacidad()));
            equipamiento.setText(existente.getEquipamiento());
            disponible.setSelected(existente.isDisponible());
        }

        Button guardar = new Button("Guardar");
        guardar.setOnAction(e -> {
            try {
                int capacidadNum = Integer.parseInt(cap.getText().trim());
                if (existente == null) {
                    centro.altaEspacio(new Espacio(
                            nombre.getText().trim(),
                            tipo.getText().trim(),
                            ubicacion.getText().trim(),
                            capacidadNum,
                            equipamiento.getText().trim(),
                            disponible.isSelected()));
                    mostrarInfo("Espacio creado.");
                } else {
                    existente.setNombre(nombre.getText().trim());
                    existente.setTipo(tipo.getText().trim());
                    existente.setUbicacion(ubicacion.getText().trim());
                    existente.setCapacidad(capacidadNum);
                    existente.setEquipamiento(equipamiento.getText().trim());
                    existente.setDisponible(disponible.isSelected());
                    centro.modificarEspacio(existente);
                    mostrarInfo("Espacio modificado.");
                }
                root.setCenter(pantallaEspacios());
            } catch (NumberFormatException ex) {
                mostrarError("Error de formato", "La capacidad debe ser un número entero.");
            } catch (Exception ex) {
                mostrarError("Error", ex.getMessage());
            }
        });

        String titulo = existente == null ? "NUEVO ESPACIO" : "MODIFICAR ESPACIO";
        return formulario(titulo,
                new Control[]{nombre, tipo, ubicacion, cap, equipamiento, disponible, guardar},
                new String[]{"Nombre", "Tipo", "Ubicación", "Capacidad", "Equipamiento"});
    }

    // ==================== RESERVAS ====================

    private VBox pantallaReservas() {
        TableView<Reserva> tabla = new TableView<>();
        TableColumn<Reserva, String> id = new TableColumn<>("ID");
        id.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdReserva())));
        TableColumn<Reserva, String> fecha = new TableColumn<>("Fecha");
        fecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFecha().toString()));
        TableColumn<Reserva, String> horario = new TableColumn<>("Horario");
        horario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getHoraInicio() + " - " + d.getValue().getHoraFin()));
        TableColumn<Reserva, String> profesor = new TableColumn<>("Profesor");
        profesor.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProfesor().getNombre() + " " + d.getValue().getProfesor().getApellidos()));
        TableColumn<Reserva, String> espacio = new TableColumn<>("Espacio");
        espacio.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEspacio().getNombre()));
        TableColumn<Reserva, Number> asistentes = new TableColumn<>("Asistentes");
        asistentes.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getNumeroAsistentes()));
        TableColumn<Reserva, String> estado = new TableColumn<>("Estado");
        estado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().name()));
        TableColumn<Reserva, String> motivo = new TableColumn<>("Motivo");
        motivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotivo()));
        tabla.getColumns().addAll(id, fecha, horario, profesor, espacio, asistentes, estado, motivo);

        ComboBox<Profesor> filtroProf = new ComboBox<>();
        filtroProf.setPromptText("Profesor...");
        Button btnFiltrarProf = new Button("Filtrar profesor");

        ComboBox<Espacio> filtroEsp = new ComboBox<>();
        filtroEsp.setPromptText("Espacio...");
        Button btnFiltrarEsp = new Button("Filtrar espacio");

        Button btnTodas = new Button("Ver todas");

        try {
            filtroProf.setItems(FXCollections.observableArrayList(centro.getProfesores()));
            filtroEsp.setItems(FXCollections.observableArrayList(centro.getEspacios()));
            cargar(tabla, centro.getReservas());
        } catch (SQLException e) {
            mostrarError("Error al cargar reservas", e.getMessage());
        }

        btnFiltrarProf.setOnAction(e -> {
            Profesor p = filtroProf.getValue();
            if (p == null) {
                mostrarError("Aviso", "Seleccione un profesor.");
                return;
            }
            try {
                filtroEsp.setValue(null);
                cargar(tabla, centro.getReservasPorProfesor(p.getIdProfesor()));
            } catch (SQLException ex) {
                mostrarError("Error al filtrar", ex.getMessage());
            }
        });

        btnFiltrarEsp.setOnAction(e -> {
            Espacio esp = filtroEsp.getValue();
            if (esp == null) {
                mostrarError("Aviso", "Seleccione un espacio.");
                return;
            }
            try {
                filtroProf.setValue(null);
                cargar(tabla, centro.getReservasPorEspacio(esp.getIdEspacio()));
            } catch (SQLException ex) {
                mostrarError("Error al filtrar", ex.getMessage());
            }
        });

        btnTodas.setOnAction(e -> {
            filtroProf.setValue(null);
            filtroEsp.setValue(null);
            try {
                cargar(tabla, centro.getReservas());
            } catch (SQLException ex) {
                mostrarError("Error al cargar reservas", ex.getMessage());
            }
        });

        Button cancelar = new Button("Cancelar reserva seleccionada");
        cancelar.setOnAction(e -> {
            Reserva r = tabla.getSelectionModel().getSelectedItem();
            if (r == null) {
                mostrarError("Aviso", "Seleccione una reserva.");
                return;
            }
            try {
                centro.cancelarReserva(r.getIdReserva());
                cargar(tabla, centro.getReservas());
                mostrarInfo("Reserva cancelada.");
            } catch (SQLException ex) {
                mostrarError("Error al cancelar", ex.getMessage());
            }
        });

        HBox barraFiltros = new HBox(10, filtroProf, btnFiltrarProf, filtroEsp, btnFiltrarEsp, btnTodas);
        VBox vista = contenedor("RESERVAS", tabla, cancelar);
        vista.getChildren().add(1, barraFiltros);
        return vista;
    }

    private VBox pantallaNuevaReserva() {
        DatePicker fecha = new DatePicker(LocalDate.now());
        TextField inicio = campo("HH:mm (ej. 08:15)");
        TextField fin = campo("HH:mm (ej. 09:10)");
        TextField asist = campo("Número de asistentes");
        TextField motivo = campo("Motivo de la reserva");

        ComboBox<Profesor> profesor = new ComboBox<>();
        ComboBox<Espacio> espacio = new ComboBox<>();
        profesor.setMaxWidth(Double.MAX_VALUE);
        espacio.setMaxWidth(Double.MAX_VALUE);

        try {
            profesor.setItems(FXCollections.observableArrayList(centro.getProfesores()));
            espacio.setItems(FXCollections.observableArrayList(centro.getEspacios()));
        } catch (SQLException e) {
            mostrarError("Error al cargar datos", e.getMessage());
        }

        Button guardar = new Button("Crear reserva");
        guardar.setOnAction(e -> {
            try {
                LocalTime hInicio = LocalTime.parse(inicio.getText().trim());
                LocalTime hFin = LocalTime.parse(fin.getText().trim());
                int numAsistentes = Integer.parseInt(asist.getText().trim());

                Reserva nueva = new Reserva(
                        fecha.getValue(),
                        hInicio,
                        hFin,
                        profesor.getValue(),
                        espacio.getValue(),
                        numAsistentes,
                        EstadoReserva.CONFIRMADA,
                        motivo.getText().trim()
                );
                centro.crearReserva(nueva);
                mostrarInfo("Reserva creada correctamente.");
                root.setCenter(pantallaReservas());
            } catch (DateTimeParseException ex) {
                mostrarError("Formato de hora incorrecto", "Use el formato HH:mm (por ejemplo, 09:30).");
            } catch (NumberFormatException ex) {
                mostrarError("Formato incorrecto", "El número de asistentes debe ser un entero.");
            } catch (Exception ex) {
                mostrarError("No se puede crear la reserva", ex.getMessage());
            }
        });

        return formulario("NUEVA RESERVA",
                new Control[]{fecha, profesor, espacio, inicio, fin, asist, motivo, guardar},
                new String[]{"Fecha", "Profesor", "Espacio", "Hora inicio (HH:mm)", "Hora fin (HH:mm)", "Asistentes", "Motivo"});
    }

    // ==================== UTILIDADES DE INTERFAZ ====================

    private <T> void cargar(TableView<T> tabla, List<T> datos) {
        tabla.setItems(FXCollections.observableArrayList(datos));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private VBox contenedor(String titulo, TableView<?> tabla, Button... botones) {
        VBox b = new VBox(12);
        b.setPadding(new Insets(25));
        Label t = new Label(titulo);
        t.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        HBox acciones = new HBox(10, botones);
        VBox.setVgrow(tabla, Priority.ALWAYS);
        b.getChildren().addAll(t, tabla, acciones);
        return b;
    }

    private VBox formulario(String titulo, Control[] controles, String[] etiquetas) {
        VBox b = new VBox(10);
        b.setPadding(new Insets(30));
        Label t = new Label(titulo);
        t.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        b.getChildren().add(t);
        for (int i = 0; i < controles.length; i++) {
            if (i < etiquetas.length) {
                b.getChildren().add(new Label(etiquetas[i]));
            }
            b.getChildren().add(controles[i]);
        }
        return b;
    }

    private TextField campo(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    private void mostrarInfo(String m) {
        new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait();
    }

    private void mostrarError(String titulo, String m) {
        Alert alert = new Alert(Alert.AlertType.ERROR, m == null ? "Error desconocido" : m, ButtonType.OK);
        alert.setHeaderText(titulo);
        alert.showAndWait();
    }
}