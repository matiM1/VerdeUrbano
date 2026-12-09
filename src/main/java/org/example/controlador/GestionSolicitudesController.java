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
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;
import org.example.dao.OrdenJardineriaDAO;

import java.net.URL;
import java.text.NumberFormat;
import java.util.List;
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

    private final OrdenJardineriaDAO ordenDAO = new OrdenJardineriaDAO();
    private final ObservableList<OrdenJardineria> listaBase = FXCollections.observableArrayList();
    private FilteredList<OrdenJardineria> listaFiltrada;

    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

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
        colCodigo.setCellValueFactory(data ->
                new SimpleStringProperty(nuloSeguro(data.getValue().getCodigo())));

        colTipo.setCellValueFactory(data ->
                new SimpleStringProperty(obtenerTipo(data.getValue())));

        colSolicitante.setCellValueFactory(data ->
                new SimpleStringProperty(formatearSolicitante(data.getValue().getSolicitante())));

        colEstado.setCellValueFactory(data ->
                new SimpleStringProperty(formatearEstado(data.getValue().getEstado())));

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

        colValor.setCellValueFactory(data -> {
            int valor = data.getValue().calcularValor();
            return new SimpleStringProperty(formatoMoneda.format(valor));
        });
    }

    private void configurarFiltros() {
        listaFiltrada = new FilteredList<>(listaBase, p -> true);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());

        tblSolicitudes.setItems(listaFiltrada);
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(orden -> {
            if (orden == null) {
                return false;
            }

            if (tipoSeleccionado != null && !"Todos".equalsIgnoreCase(tipoSeleccionado)) {
                if (!obtenerTipo(orden).equalsIgnoreCase(tipoSeleccionado)) {
                    return false;
                }
            }

            if (texto.isEmpty()) {
                return true;
            }

            String codigoOrden = nuloSeguro(orden.getCodigo()).toLowerCase();
            Solicitante sol = orden.getSolicitante();
            String codSol = sol != null ? nuloSeguro(sol.getCodigo()).toLowerCase() : "";
            String nomSol = sol != null ? nuloSeguro(sol.getNombre()).toLowerCase() : "";

            return codigoOrden.contains(texto) || codSol.contains(texto) || nomSol.contains(texto);
        });
    }

    public void cargarSolicitudesDesdeBD() {
        try {
            lblEstado.setText("");
            List<OrdenJardineria> datos = ordenDAO.Listar();
            listaBase.setAll(datos);
            aplicarFiltro();
        } catch (Exception e) {
            lblEstado.setText("No se pudieron cargar las solicitudes desde la base de datos: " + e.getMessage());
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
        abrirFormularioOrden(seleccionada, "Editar Solicitud — " + seleccionada.getCodigo());
    }

    @FXML
    private void onEliminar() {
        lblEstado.setText("");
        OrdenJardineria seleccionada = tblSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Sin selección", "Selecciona primero una solicitud para poder eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                ordenDAO.eliminar(seleccionada.getCodigo());
                cargarSolicitudesDesdeBD();
                lblEstado.setText("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
            } catch (Exception e) {
                mostrarError("Error al eliminar", "No se pudo eliminar la solicitud: " + e.getMessage());
            }
        }
    }

    private void abrirFormularioOrden(OrdenJardineria ordenEditar, String tituloVentana) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/verdeurbano/registro-orden.fxml")
            );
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

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/org/example/verdeurbano/estilos.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            modal.setScene(scene);
            modal.showAndWait();
        } catch (Exception e) {
            mostrarError("Error al abrir formulario", "No se pudo abrir registro-orden.fxml: " + e.getMessage());
        }
    }

    private String obtenerTipo(OrdenJardineria orden) {
        if (orden instanceof Poda) {
            return "Poda";
        }
        if (orden instanceof Riego) {
            return "Riego";
        }
        return "Orden";
    }

    private String formatearSolicitante(Solicitante sol) {
        if (sol == null) {
            return "";
        }
        String cod = nuloSeguro(sol.getCodigo()).trim();
        String nom = nuloSeguro(sol.getNombre()).trim();
        if (cod.isEmpty()) {
            return nom;
        }
        if (nom.isEmpty()) {
            return cod;
        }
        return cod + " - " + nom;
    }

    private String formatearEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return "Pendiente";
        }
        return switch (estado.trim()) {
            case "pendiente", "Pendiente" -> "Pendiente";
            case "enProceso", "En proceso", "En Proceso" -> "En proceso";
            case "finalizada", "Finalizada" -> "Finalizada";
            default -> estado;
        };
    }

    private String nuloSeguro(String valor) {
        return valor == null ? "" : valor;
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