package cl.duoc.torneofutbolito.controller;

import cl.duoc.torneofutbolito.App;
import cl.duoc.torneofutbolito.dao.EquipoDAOImpl;
import cl.duoc.torneofutbolito.dao.PersistenciaException;
import cl.duoc.torneofutbolito.model.Equipo;
import cl.duoc.torneofutbolito.repository.EquipoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colNombre;
    @FXML private TableColumn<Equipo, String> colDelegado;
    @FXML private TableColumn<Equipo, Number> colJugadores;
    @FXML private TableColumn<Equipo, Number> colPartidos;
    @FXML private TableColumn<Equipo, Number> colDifGol;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colTotal;
    @FXML private Label lblResumen;
    @FXML private TextField txtBuscar;

    private final EquipoRepository repository = new EquipoRepository(new EquipoDAOImpl());
    private final ObservableList<Equipo> listaObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        FilteredList<Equipo> listaFiltrada = new FilteredList<>(listaObservable, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, textoNuevo) -> {
            String filtro = (textoNuevo == null) ? "" : textoNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(equipo -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return equipo.getCodigo().toLowerCase().contains(filtro)
                        || equipo.getNombreEquipo().toLowerCase().contains(filtro)
                        || equipo.getDelegado().getNombreCompleto().toLowerCase().contains(filtro)
                        || equipo.getDelegado().getRut().toLowerCase().contains(filtro);
            });
        });

        SortedList<Equipo> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaEquipos.comparatorProperty());
        tablaEquipos.setItems(listaOrdenada);


        tablaEquipos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                lblResumen.setText(sel.generarResumenLiquidacion());
            } else {
                lblResumen.setText("Seleccione un equipo para ver el detalle de cuota por jugador.");
            }
        });

        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoEquipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEquipo()));
        colDelegado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDelegado().toString()));
        colJugadores.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidadJugadores()));
        colPartidos.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPartidosJugados()));
        colDifGol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDiferenciaGol()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().calcularMontoFinal())
        ));
    }

    @FXML
    public void cargarDatos() {
        try {
            listaObservable.setAll(repository.obtenerTodos());
            tablaEquipos.setPlaceholder(new Label("No hay equipos inscritos en el torneo."));
            lblResumen.setStyle("");
            lblResumen.setText("Seleccione un equipo para ver el detalle de cuota por jugador.");
        } catch (PersistenciaException e) {
            listaObservable.clear();
            tablaEquipos.setPlaceholder(new Label("No se puede encontrar la base de datos. Verifique que MySQL esté activo."));
            lblResumen.setStyle("-fx-text-fill: #c1121f; -fx-font-weight: bold;");
            lblResumen.setText("Aviso: No se puede encontrar la base de datos.");
        }
    }


    @FXML
    private void handleNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Debe seleccionar un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminar() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Debe seleccionar un equipo para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar el equipo " + seleccionado.getNombreEquipo() + " (" + seleccionado.getCodigo() + ")?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarEquipo(seleccionado.getCodigo());
                cargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Equipo equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/torneofutbolito/view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(App.class.getResource("/cl/duoc/torneofutbolito/css/estilos.css").toExternalForm());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, equipoEditar);

            Stage stage = new Stage();
            stage.setTitle(equipoEditar == null ? "Nuevo Equipo" : "Editar Equipo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}