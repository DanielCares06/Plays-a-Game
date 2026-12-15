package cl.playsagame.playsagame.controller;

import cl.playsagame.playsagame.model.*;
import cl.playsagame.playsagame.repository.SesionRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class PrincipalController {
    @FXML private TextField txtBuscar;
    @FXML private TableView<Sesion> tabla;
    @FXML private TableColumn<Sesion, String> colCodigo;
    @FXML private TableColumn<Sesion, String> colTipo;
    @FXML private TableColumn<Sesion, String> colCliente;
    @FXML private TableColumn<Sesion, String> colEstado;
    @FXML private TableColumn<Sesion, String> colTotal;

    private final SesionRepository repositorio = new SesionRepository();
    private final ObservableList<Sesion> sesiones = FXCollections.observableArrayList();
    private FilteredList<Sesion> filtradas;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(tipoDe(d.getValue())));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty("$" + d.getValue().calcularTotal()));

        filtradas = new FilteredList<>(sesiones, s -> true);
        tabla.setItems(filtradas);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> filtrar(nuevo));

        tabla.setRowFactory(tv -> new TableRow<Sesion>() {
            @Override
            protected void updateItem(Sesion sesion, boolean vacio) {
                super.updateItem(sesion, vacio);
                getStyleClass().removeAll("fila-reservada", "fila-juego", "fila-finalizada");
                if (!vacio && sesion != null) {
                    if (sesion.getEstado().equals("Reservada")) {
                        getStyleClass().add("fila-reservada");
                    } else if (sesion.getEstado().equals("En juego")) {
                        getStyleClass().add("fila-juego");
                    } else {
                        getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });
        cargarDatos();
    }

    private String tipoDe(Sesion sesion) {
        if (sesion instanceof SesionConsola) {
            return "Consola";
        }
        return "Computador";
    }

    private void filtrar(String texto) {
        String t = texto.trim().toLowerCase();
        filtradas.setPredicate(s -> t.isEmpty()
                || s.getCodigo().toLowerCase().contains(t)
                || s.getCliente().getRut().toLowerCase().contains(t)
                || s.getCliente().getNombre().toLowerCase().contains(t));
    }

    private void cargarDatos() {
        try {
            sesiones.setAll(repositorio.listar());
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar las sesiones: " + e.getMessage());
        }
    }

    @FXML
    private void nueva() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Sesion sesion = tabla.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            mostrarAviso("Seleccione una sesión de la tabla");
            return;
        }
        if (sesion.getEstado().equals("Finalizada")) {
            mostrarAviso("Una sesión finalizada no se puede editar");
            return;
        }
        abrirFormulario(sesion);
    }

    @FXML
    private void eliminar() {
        Sesion sesion = tabla.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            mostrarAviso("Seleccione una sesión de la tabla");
            return;
        }
        if (sesion.getEstado().equals("Finalizada")) {
            mostrarAviso("Una sesión finalizada no se puede eliminar");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la sesión " + sesion.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                repositorio.eliminar(sesion.getCodigo());
                cargarDatos();
            } catch (IllegalStateException e){
                mostrarAviso(e.getMessage());
            }catch (SQLException e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    @FXML
    private void avanzarEstado() {
        Sesion sesion = tabla.getSelectionModel().getSelectedItem();
        if (sesion == null) {
            mostrarAviso("Seleccione una sesión de la tabla");
            return;
        }
        try {
            repositorio.avanzarEstado(sesion.getCodigo());
            cargarDatos();
        } catch (IllegalStateException e) {
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            mostrarError("No se pudo actualizar: " + e.getMessage());
        }
    }

    private void abrirFormulario(Sesion sesion) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/playsagame/playsagame/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.setSesion(sesion);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            if (sesion == null) {
                ventana.setTitle("Nueva sesión");
            } else {
                ventana.setTitle("Editar sesión");
            }
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();
            cargarDatos();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}