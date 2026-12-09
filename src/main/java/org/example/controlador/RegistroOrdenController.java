package org.example.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.dao.OrdenJardineriaDAO;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;

public class RegistroOrdenController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtCantidadVisitas;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private ComboBox<Solicitante> cmbSolicitante;

    @FXML
    private TextField txtCodigoSolicitante;

    @FXML
    private TextField txtNombreSolicitante;

    @FXML
    private TextField txtCorreoSolicitante;

    @FXML
    private ComboBox<String> cmbTipoOrden;

    @FXML
    private Label lblCampo1;

    @FXML
    private TextField txtCampo1;

    @FXML
    private Label lblCampo2;

    @FXML
    private TextField txtCampo2;

    @FXML
    private Label lblError;

    private final OrdenJardineriaDAO ordenDAO = new OrdenJardineriaDAO();
    private OrdenJardineria ordenCreada;
    private Runnable onGuardarCallback;

    @FXML
    public void initialize() {
        if (cmbEstado != null) {
            cmbEstado.setItems(FXCollections.observableArrayList(
                    "pendiente", "enProceso", "finalizada"
            ));
            cmbEstado.getSelectionModel().select("pendiente");
        }

        if (cmbTipoOrden != null) {
            cmbTipoOrden.setItems(FXCollections.observableArrayList("Poda", "Riego"));
            cmbTipoOrden.getSelectionModel().select("Poda");
        }

        if (lblError != null) {
            lblError.setText("");
        }

        actualizarCamposPorTipo();
    }

    public void setOnGuardarCallback(Runnable onGuardarCallback) {
        this.onGuardarCallback = onGuardarCallback;
    }

    public OrdenJardineria getOrdenCreada() {
        return ordenCreada;
    }

    @FXML
    private void onCambiarTipoOrden() {
        actualizarCamposPorTipo();
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoOrden != null ? cmbTipoOrden.getValue() : "Poda";
        if ("Riego".equalsIgnoreCase(tipo)) {
            if (lblCampo1 != null) lblCampo1.setText("Sistema:");
            if (txtCampo1 != null) {
                txtCampo1.setPromptText("goteo o aspersion");
                txtCampo1.setDisable(false);
            }
            if (lblCampo2 != null) lblCampo2.setText("Sector:");
            if (txtCampo2 != null) {
                txtCampo2.setPromptText("interior o exterior");
                txtCampo2.setDisable(false);
            }
        } else {
            if (lblCampo1 != null) lblCampo1.setText("Plantas:");
            if (txtCampo1 != null) {
                txtCampo1.setPromptText("Cantidad de plantas (1-500)");
                txtCampo1.setDisable(false);
            }
            if (lblCampo2 != null) lblCampo2.setText("Altura:");
            if (txtCampo2 != null) {
                txtCampo2.setPromptText("baja o alta");
                txtCampo2.setDisable(false);
            }
        }
    }

    @FXML
    private void onGuardar() {
        limpiarError();

        String codigo = textoSeguro(txtCodigo);
        String descripcion = textoSeguro(txtDescripcion);
        String visitasTexto = textoSeguro(txtCantidadVisitas);
        String estado = cmbEstado != null && cmbEstado.getValue() != null ? cmbEstado.getValue() : "pendiente";
        String tipo = cmbTipoOrden != null ? cmbTipoOrden.getValue() : null;

        if (codigo.isEmpty()) {
            mostrarError("Debes ingresar el código de la orden.");
            return;
        }
        if (descripcion.isEmpty()) {
            mostrarError("Debes ingresar una descripción.");
            return;
        }
        if (visitasTexto.isEmpty()) {
            mostrarError("Debes ingresar la cantidad de visitas.");
            return;
        }
        if (tipo == null || tipo.isBlank()) {
            mostrarError("Debes seleccionar el tipo de orden (Poda o Riego).");
            return;
        }

        Solicitante solicitante = obtenerSolicitanteFormulario();
        if (solicitante == null) {
            return;
        }

        String campo1 = textoSeguro(txtCampo1);
        String campo2 = textoSeguro(txtCampo2);

        if (campo1.isEmpty() || campo2.isEmpty()) {
            mostrarError("Debes completar ambos campos específicos de " + tipo + ".");
            return;
        }

        try {
            int cantidadVisitas = Integer.parseInt(visitasTexto);
            if (cantidadVisitas <= 0) {
                mostrarError("La cantidad de visitas debe ser mayor a 0.");
                return;
            }

            OrdenJardineria nuevaOrden;
            if ("Poda".equalsIgnoreCase(tipo)) {
                int cantidadPlantas = Integer.parseInt(campo1);
                nuevaOrden = new Poda(
                        codigo,
                        descripcion,
                        cantidadVisitas,
                        estado,
                        solicitante,
                        cantidadPlantas,
                        campo2.toLowerCase()
                );
            } else {
                nuevaOrden = new Riego(
                        codigo,
                        descripcion,
                        cantidadVisitas,
                        estado,
                        solicitante,
                        campo1.toLowerCase(),
                        campo2.toLowerCase()
                );
            }

            ordenDAO.Insertar(nuevaOrden);
            this.ordenCreada = nuevaOrden;

            if (onGuardarCallback != null) {
                onGuardarCallback.run();
            }

            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Revisa que visitas y plantas sean números enteros válidos.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al guardar la orden: " + e.getMessage());
        }
    }

    private Solicitante obtenerSolicitanteFormulario() {
        Solicitante seleccionado = cmbSolicitante != null ? cmbSolicitante.getValue() : null;
        if (seleccionado != null) {
            return seleccionado;
        }

        String codSol = textoSeguro(txtCodigoSolicitante);
        String nomSol = textoSeguro(txtNombreSolicitante);
        String corSol = textoSeguro(txtCorreoSolicitante);

        if (codSol.isEmpty() || nomSol.isEmpty()) {
            mostrarError("Selecciona un solicitante o ingresa al menos código y nombre de uno nuevo.");
            return null;
        }

        return new Solicitante(codSol, nomSol, corSol);
    }

    @FXML
    private void onVolver() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        if (txtCodigo != null && txtCodigo.getScene() != null) {
            Stage stage = (Stage) txtCodigo.getScene().getWindow();
            stage.close();
        }
    }

    private String textoSeguro(TextField field) {
        if (field == null || field.getText() == null) {
            return "";
        }
        return field.getText().trim();
    }

    private void mostrarError(String mensaje) {
        if (lblError != null) {
            lblError.setText(mensaje);
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validación");
            alert.setHeaderText(null);
            alert.setContentText(mensaje);
            alert.showAndWait();
        }
    }

    private void limpiarError() {
        if (lblError != null) {
            lblError.setText("");
        }
    }
}