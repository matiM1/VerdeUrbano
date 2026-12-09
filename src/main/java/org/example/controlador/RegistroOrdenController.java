package org.example.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.DAO.OrdenJardineriaDAO;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;

public class RegistroOrdenController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidadVisitas;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private ComboBox<Solicitante> cmbSolicitante;
    @FXML private TextField txtCodSolicitante;
    @FXML private TextField txtNombreSolicitante;
    @FXML private TextField txtCorreoSolicitante;

    @FXML private ComboBox<String> cmbTipoOrden;
    @FXML private Label lblCampo1;
    @FXML private TextField txtCampo1;
    @FXML private TextField txtCampo2;

    @FXML private Label lblError;

    private final OrdenJardineriaDAO ordenDAO = new OrdenJardineriaDAO();
    private boolean modoNuevoSolicitante = false;
    private Runnable onGuardadoCallback;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList("pendiente", "enProceso", "finalizada"));
        cmbEstado.getSelectionModel().select("pendiente");

        cmbTipoOrden.setItems(FXCollections.observableArrayList("Poda", "Riego"));
        cmbTipoOrden.getSelectionModel().select("Poda");

        setCamposNuevoSolicitanteHabilitados(false);
        onCambiarTipoOrden();
    }

    public void setOnGuardadoCallback(Runnable callback) {
        this.onGuardadoCallback = callback;
    }

    @FXML
    private void onNuevoSolicitante() {
        modoNuevoSolicitante = !modoNuevoSolicitante;
        setCamposNuevoSolicitanteHabilitados(modoNuevoSolicitante);
        if (modoNuevoSolicitante) {
            cmbSolicitante.getSelectionModel().clearSelection();
        }
    }

    private void setCamposNuevoSolicitanteHabilitados(boolean habilitado) {
        txtCodSolicitante.setDisable(!habilitado);
        txtNombreSolicitante.setDisable(!habilitado);
        txtCorreoSolicitante.setDisable(!habilitado);
    }

    @FXML
    private void onCambiarTipoOrden() {
        String tipo = cmbTipoOrden.getValue();
        if ("Riego".equals(tipo)) {
            lblCampo1.setText("Sistema / Sector:");
            txtCampo1.setPromptText("goteo o aspersion");
            txtCampo2.setPromptText("interior o exterior");
        } else {
            lblCampo1.setText("Plantas / Altura:");
            txtCampo1.setPromptText("1 a 500");
            txtCampo2.setPromptText("baja o alta");
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String estado = cmbEstado.getValue();

            if (codigo.isEmpty()) {
                throw new IllegalArgumentException("El código de la orden es obligatorio.");
            }
            if (descripcion.isEmpty()) {
                throw new IllegalArgumentException("La descripción no debe estar vacía.");
            }

            int cantidadVisitas = Integer.parseInt(txtCantidadVisitas.getText().trim());
            Solicitante solicitante = obtenerSolicitante();

            String tipo = cmbTipoOrden.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar Poda o Riego.");
            }

            OrdenJardineria nuevaOrden;
            if ("Poda".equals(tipo)) {
                int plantas = Integer.parseInt(txtCampo1.getText().trim());
                String altura = txtCampo2.getText().trim();
                nuevaOrden = new Poda(codigo, descripcion, cantidadVisitas, estado, solicitante, plantas, altura);
            } else {
                String sistema = txtCampo1.getText().trim();
                String sector = txtCampo2.getText().trim();
                nuevaOrden = new Riego(codigo, descripcion, cantidadVisitas, estado, solicitante, sistema, sector);
            }

            ordenDAO.Insertar(nuevaOrden);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registro exitoso");
            alert.setHeaderText(null);
            alert.setContentText("La orden se guardó correctamente.");
            alert.showAndWait();

            if (onGuardadoCallback != null) {
                onGuardadoCallback.run();
            }
            cerrarVentana();

        } catch (NumberFormatException e) {
            lblError.setText("Verifica que cantidad de visitas y plantas sean números enteros válidos.");
        } catch (Exception e) {
            lblError.setText(e.getMessage());
        }
    }

    private Solicitante obtenerSolicitante() {
        if (modoNuevoSolicitante) {
            String codSol = txtCodSolicitante.getText().trim();
            String nombreSol = txtNombreSolicitante.getText().trim();
            String correoSol = txtCorreoSolicitante.getText().trim();
            if (codSol.isEmpty() || nombreSol.isEmpty() || correoSol.isEmpty()) {
                throw new IllegalArgumentException("Completa código, nombre y correo del nuevo solicitante.");
            }
            return new Solicitante(codSol, nombreSol, correoSol);
        }

        Solicitante seleccionado = cmbSolicitante.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Selecciona un solicitante o crea uno nuevo.");
        }
        return seleccionado;
    }

    @FXML
    private void onVolver() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}