package cl.playsagame.playsagame.controller;

import cl.playsagame.playsagame.model.*;
import cl.playsagame.playsagame.repository.SesionRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.SQLException;

public class FormularioController {
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCelular;
    @FXML private TextField txtJuego;
    @FXML private ComboBox<Integer> cmbHoras;
    @FXML private ComboBox<Integer> cmbJugadores;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbModelo;
    @FXML private ComboBox<String> cmbEquipo;
    @FXML private ComboBox<String> cmbAccesorio;

    private final SesionRepository repositorio = new SesionRepository();
    private Sesion sesionEditada;

    @FXML
    public void initialize() {
        cmbHoras.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8));
        cmbJugadores.setItems(FXCollections.observableArrayList(1, 2, 3, 4));
        cmbTipo.setItems(FXCollections.observableArrayList("Consola", "Computador"));
        cmbModelo.setItems(FXCollections.observableArrayList("PS5", "PS5 Pro", "Xbox Series S", "Xbox Series X"));
        cmbEquipo.setItems(FXCollections.observableArrayList("R5+RTX3060", "R7+RTX5060"));
        cmbAccesorio.setItems(FXCollections.observableArrayList("Ninguno", "Control", "Volante"));

        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo(null);
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esConsola = "Consola".equals(tipo);
        boolean esComputador = "Computador".equals(tipo);
        cmbModelo.setDisable(!esConsola);
        cmbJugadores.setDisable(!esConsola);
        cmbEquipo.setDisable(!esComputador);
        cmbAccesorio.setDisable(!esComputador);
    }

    public void setSesion(Sesion sesion) {
        sesionEditada = sesion;
        if (sesion == null) {
            return;
        }
        txtCodigo.setText(sesion.getCodigo());
        txtRut.setText(sesion.getCliente().getRut());
        txtNombre.setText(sesion.getCliente().getNombre());
        txtCelular.setText(sesion.getCliente().getCelular());
        txtJuego.setText(sesion.getJuego());
        cmbHoras.setValue(sesion.getHoras());

        if (sesion instanceof SesionConsola) {
            SesionConsola c = (SesionConsola) sesion;
            cmbTipo.setValue("Consola");
            cmbModelo.setValue(c.getModelo());
            cmbJugadores.setValue(c.getJugadores());
        } else {
            SesionComputador p = (SesionComputador) sesion;
            cmbTipo.setValue("Computador");
            cmbEquipo.setValue(p.getEquipo());
            cmbAccesorio.setValue(p.getAccesorio());
        }
        txtCodigo.setDisable(true);
        txtRut.setDisable(true);
        txtNombre.setDisable(true);
        txtCelular.setDisable(true);
        cmbTipo.setDisable(true);
    }

    @FXML
    private void guardar() {
        try {
            if (cmbTipo.getValue() == null) {
                throw new IllegalArgumentException("Seleccione el tipo de sesión");
            }
            if (cmbHoras.getValue() == null) {
                throw new IllegalArgumentException("Seleccione las horas");
            }
            if (cmbTipo.getValue().equals("Consola") && cmbJugadores.getValue() == null) {
                throw new IllegalArgumentException("Seleccione la cantidad de jugadores");
            }
            if (sesionEditada == null) {
                registrarNueva();
            } else {
                actualizarExistente();
            }
            cerrar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en la base de datos: " + e.getMessage());
        }
    }

    private void registrarNueva() throws SQLException {
        String codigo = txtCodigo.getText().trim();
        Cliente cliente = obtenerCliente();
        String juego = txtJuego.getText().trim();
        Sesion sesion;
        if (cmbTipo.getValue().equals("Consola")) {
            sesion = new SesionConsola(codigo, cliente, juego, cmbHoras.getValue(),
                    "Reservada", cmbModelo.getValue(), cmbJugadores.getValue());
        } else {
            sesion = new SesionComputador(codigo, cliente, juego, cmbHoras.getValue(),
                    "Reservada", cmbEquipo.getValue(), cmbAccesorio.getValue());
        }
        if (repositorio.buscarPorCodigo(codigo) != null) {
            throw new IllegalArgumentException("Ya existe una sesión con ese código");
        }
        repositorio.registrar(sesion);
    }

    private Cliente obtenerCliente() throws SQLException {
        String rut = txtRut.getText().trim();
        Cliente existente = repositorio.buscarCliente(rut);
        if (existente != null) {
            return existente;
        }
        return new Cliente(rut, txtNombre.getText().trim(), txtCelular.getText().trim());
    }

    private void actualizarExistente() throws SQLException {
        sesionEditada.setJuego(txtJuego.getText().trim());
        sesionEditada.setHoras(cmbHoras.getValue());
        if (sesionEditada instanceof SesionConsola) {
            SesionConsola c = (SesionConsola) sesionEditada;
            c.setModelo(cmbModelo.getValue());
            c.setJugadores(cmbJugadores.getValue());
        } else {
            SesionComputador p = (SesionComputador) sesionEditada;
            p.setEquipo(cmbEquipo.getValue());
            p.setAccesorio(cmbAccesorio.getValue());
        }
        repositorio.actualizar(sesionEditada);
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarAviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}