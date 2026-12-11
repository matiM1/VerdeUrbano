package org.example.controlador;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.DAO.RepositorioSolicitudes;
import org.example.Modelo.ErrorBaseDatosException;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.ValidacionException;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class GestionSolicitudesController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cmbFiltroTipo;

    @FXML
    private TableView<OrdenJardineria> tblSolicitudes;

    @FXML
    private TableColumn<OrdenJardineria, String> colCodigo;

    @FXML
    private TableColumn<OrdenJardineria, String> colTipo;

    @FXML
    private TableColumn<OrdenJardineria, String> colSolicitante;

    @FXML
    private TableColumn<OrdenJardineria, String> colEstado;

    @FXML
    private TableColumn<OrdenJardineria, String> colValor;

    @FXML
    private Label lblEstado;

    private final RepositorioSolicitudes repositorio = new RepositorioSolicitudes();
    private final ObservableList<OrdenJardineria> listaBase = FXCollections.observableArrayList();
    private FilteredList<OrdenJardineria> listaFiltrada;

    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        formatoMoneda.setMaximumFractionDigits(0);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Poda", "Riego"));
        cmbFiltroTipo.getSelectionModel().select("Todos");

        configurarColumnas();
        configurarFiltros();
        cargarSolicitudesDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colSolicitante.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getSolicitante().getCodigo() + " - " + data.getValue().getSolicitante().getNombre()));
        colEstado.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));

        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-pendiente", "badge-proceso", "badge-finalizada");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    String lower = item.toLowerCase();
                    if (lower.contains("pendiente")) {
                        getStyleClass().add("badge-pendiente");
                    } else if (lower.contains("proceso")) {
                        getStyleClass().add("badge-proceso");
                    } else if (lower.contains("finalizada")) {
                        getStyleClass().add("badge-finalizada");
                    }
                }
            }
        });

        colValor.setCellValueFactory(data ->
                new SimpleStringProperty(formatoMoneda.format(data.getValue().calcularValor())));
    }

    private void configurarFiltros() {
        listaFiltrada = new FilteredList<>(listaBase, p -> true);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());

        tblSolicitudes.setItems(listaFiltrada);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String tipo = cmbFiltroTipo.getValue();
        listaFiltrada.setPredicate(orden -> orden != null && orden.coincide(texto, tipo));
    }

    public void cargarSolicitudesDesdeBD() {
        try {
            lblEstado.setText("");
            listaBase.setAll(repositorio.listar());
            aplicarFiltro();
        } catch (RuntimeException e) {
            lblEstado.setText("No se pudieron cargar las solicitudes: " + e.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        lblEstado.setText("");
        abrirFormularioOrden(null, "Registrar Solicitud");
    }

    @FXML
    private void onEditar() {
        lblEstado.setText("");
        OrdenJardineria seleccionada = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Sin selección", "Debes seleccionar una solicitud de la tabla para editarla.");
            return;
        }
        if (seleccionada.estaFinalizada()) {
            mostrarAdvertencia("Solicitud finalizada",
                    "La solicitud " + seleccionada.getCodigo() + " está Finalizada y no puede editarse.");
            return;
        }
        abrirFormularioOrden(seleccionada, "Editar Solicitud — " + seleccionada.getCodigo());
    }

    @FXML
    private void onAvanzarEstado() {
        lblEstado.setText("");
        OrdenJardineria seleccionada = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Sin selección", "Selecciona una solicitud para avanzar su estado.");
            return;
        }
        if (seleccionada.estaFinalizada()) {
            mostrarAdvertencia("Solicitud finalizada",
                    "La solicitud " + seleccionada.getCodigo() + " ya está Finalizada y no puede avanzar.");
            return;
        }
        try {
            String nuevoEstado = seleccionada.getEstado().siguiente().getEtiqueta();
            repositorio.avanzarEstado(seleccionada.getCodigo());
            cargarSolicitudesDesdeBD();
            lblEstado.setText("Solicitud " + seleccionada.getCodigo() + " ahora está: " + nuevoEstado + ".");
        } catch (ValidacionException | ErrorBaseDatosException e) {
            mostrarError("No se pudo avanzar el estado", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        lblEstado.setText("");
        OrdenJardineria seleccionada = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Sin selección", "Selecciona primero una solicitud para poder eliminarla.");
            return;
        }
        if (seleccionada.estaFinalizada()) {
            mostrarAdvertencia("Solicitud finalizada",
                    "La solicitud " + seleccionada.getCodigo() + " está Finalizada y no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionada.getCodigo());
                cargarSolicitudesDesdeBD();
                lblEstado.setText("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (ValidacionException | ErrorBaseDatosException e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormularioOrden(OrdenJardineria ordenEditar, String tituloVentana) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/verdeurbano/registro-orden.fxml"));
            Parent root = loader.load();

            RegistroOrdenController controller = loader.getController();
            controller.setOnGuardadoExitoso(this::cargarSolicitudesDesdeBD);
            if (ordenEditar != null) {
                controller.prepararEdicion(ordenEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(tituloVentana);
            modal.initModality(Modality.APPLICATION_MODAL);
            if (tblSolicitudes.getScene() != null && tblSolicitudes.getScene().getWindow() != null) {
                modal.initOwner(tblSolicitudes.getScene().getWindow());
            }
            modal.setScene(new Scene(root));
            modal.showAndWait();
        } catch (Exception e) {
            mostrarError("Error al abrir formulario", "No se pudo abrir registro-orden.fxml: " + e.getMessage());
        }
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
