package cl.duoc.torneofutbolito.controller;

import cl.duoc.torneofutbolito.dao.PersistenciaException;
import cl.duoc.torneofutbolito.model.*;
import cl.duoc.torneofutbolito.repository.EquipoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTituloForm;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombreEquipo;
    @FXML private TextField txtJugadores;
    @FXML private TextField txtPartidos;
    @FXML private TextField txtDifGol;
    @FXML private ComboBox<EstadoTorneo> cmbEstado;

    @FXML private TextField txtRutDelegado;
    @FXML private TextField txtNombreDelegado;
    @FXML private TextField txtTelefonoDelegado;

    @FXML private VBox boxEquipoNuevo;
    @FXML private TextField txtBarrio;
    @FXML private ComboBox<String> cmbNivel;

    @FXML private VBox boxEquipoHistorico;
    @FXML private TextField txtTorneosPrevios;
    @FXML private ComboBox<String> cmbMejorPuesto;

    private EquipoRepository repository;
    private Equipo equipoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Equipo Nuevo", "Equipo Histórico");
        cmbTipo.getSelectionModel().selectFirst();

        cmbEstado.getItems().setAll(EstadoTorneo.values());
        cmbEstado.getSelectionModel().select(EstadoTorneo.INSCRITO);

        cmbNivel.getItems().addAll("Amateur", "Intermedio", "Competitivo");
        cmbNivel.getSelectionModel().selectFirst();

        cmbMejorPuesto.getItems().addAll("Campeón", "Podio", "Fase de Eliminación", "Fase de Grupos");
        cmbMejorPuesto.getSelectionModel().selectFirst();

        cmbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarPanelTipo(nuevo));
    }

    private void actualizarPanelTipo(String tipo) {
        boolean esNuevo = "Equipo Nuevo".equals(tipo);
        boxEquipoNuevo.setVisible(esNuevo);
        boxEquipoNuevo.setManaged(esNuevo);
        boxEquipoHistorico.setVisible(!esNuevo);
        boxEquipoHistorico.setManaged(!esNuevo);
    }

    public void inicializarDatos(EquipoRepository repository, Equipo equipoEditar) {
        this.repository = repository;
        this.equipoEnEdicion = equipoEditar;

        if (equipoEditar != null) {
            lblTituloForm.setText("Editar Equipo: " + equipoEditar.getCodigo());
            txtCodigo.setText(equipoEditar.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setDisable(true);

            txtNombreEquipo.setText(equipoEditar.getNombreEquipo());
            txtJugadores.setText(String.valueOf(equipoEditar.getCantidadJugadores()));
            txtPartidos.setText(String.valueOf(equipoEditar.getPartidosJugados()));
            txtDifGol.setText(String.valueOf(equipoEditar.getDiferenciaGol()));
            cmbEstado.setValue(equipoEditar.getEstado());

            txtRutDelegado.setText(equipoEditar.getDelegado().getRut());
            txtNombreDelegado.setText(equipoEditar.getDelegado().getNombreCompleto());
            txtTelefonoDelegado.setText(equipoEditar.getDelegado().getTelefono());

            if (equipoEditar instanceof EquipoNuevo) {
                EquipoNuevo nuevo = (EquipoNuevo) equipoEditar;
                cmbTipo.setValue("Equipo Nuevo");
                txtBarrio.setText(nuevo.getBarrioOrigen());
                cmbNivel.setValue(nuevo.getNivelInicial());
            } else if (equipoEditar instanceof EquipoHistorico) {
                EquipoHistorico hist = (EquipoHistorico) equipoEditar;
                cmbTipo.setValue("Equipo Histórico");
                txtTorneosPrevios.setText(String.valueOf(hist.getTorneosPrevios()));
                cmbMejorPuesto.setValue(hist.getMejorPuesto());
            }
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            int jugadores = Integer.parseInt(txtJugadores.getText().trim());
            int partidos = Integer.parseInt(txtPartidos.getText().trim());
            int difGol = Integer.parseInt(txtDifGol.getText().trim());

            Delegado delegado = new Delegado(
                    txtRutDelegado.getText(),
                    txtNombreDelegado.getText(),
                    txtTelefonoDelegado.getText()
            );

            Equipo equipo;
            if ("Equipo Nuevo".equals(cmbTipo.getValue())) {
                equipo = new EquipoNuevo(
                        txtCodigo.getText(),
                        txtNombreEquipo.getText(),
                        jugadores,
                        partidos,
                        difGol,
                        cmbEstado.getValue(),
                        delegado,
                        txtBarrio.getText(),
                        cmbNivel.getValue()
                );
            } else {
                int torneosPrevios = Integer.parseInt(txtTorneosPrevios.getText().trim());
                equipo = new EquipoHistorico(
                        txtCodigo.getText(),
                        txtNombreEquipo.getText(),
                        jugadores,
                        partidos,
                        difGol,
                        cmbEstado.getValue(),
                        delegado,
                        torneosPrevios,
                        cmbMejorPuesto.getValue()
                );
            }

            if (equipoEnEdicion == null) {
                repository.registrarEquipo(equipo);
            } else {
                repository.actualizarEquipo(equipo);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarError("Los campos numéricos (jugadores, partidos, diferencia de gol y torneos previos) deben contener números enteros válidos.");
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error de Validación");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}