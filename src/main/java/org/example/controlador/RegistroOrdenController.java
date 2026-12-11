package org.example.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.DAO.RepositorioSolicitudes;
import org.example.Modelo.ErrorBaseDatosException;
import org.example.Modelo.EstadoSolicitud;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;
import org.example.Modelo.ValidacionException;

public class RegistroOrdenController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtDescripcion;

    @FXML
    private TextField txtCantidadVisitas;

    @FXML
    private ComboBox<EstadoSolicitud> cmbEstado;

    @FXML
    private ComboBox<String> cmbTipoOrden;

    @FXML
    private RadioButton rbSolicitanteExistente;

    @FXML
    private RadioButton rbSolicitanteNuevo;

    @FXML
    private ComboBox<Solicitante> cmbSolicitanteExistente;

    @FXML
    private TextField txtCodigoSolicitante;

    @FXML
    private TextField txtNombreSolicitante;

    @FXML
    private TextField txtCorreoSolicitante;


    @FXML
    private TextField txtPlantas;

    @FXML
    private ComboBox<String> cmbAltura;


    @FXML
    private ComboBox<String> cmbSistema;

    @FXML
    private ComboBox<String> cmbSector;

    @FXML
    private Label lblMensajeError;

    @FXML
    private Button btnCancelar;

    private final RepositorioSolicitudes repositorio = new RepositorioSolicitudes();
    private OrdenJardineria ordenEnEdicion;
    private Runnable onGuardadoExitoso;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoSolicitud.values()));
        cmbEstado.setValue(EstadoSolicitud.PENDIENTE);
        cmbEstado.setDisable(true);

        cmbTipoOrden.setItems(FXCollections.observableArrayList("Poda", "Riego"));
        cmbTipoOrden.getSelectionModel().selectFirst();
        cmbAltura.setItems(FXCollections.observableArrayList("baja", "alta"));
        cmbSistema.setItems(FXCollections.observableArrayList("goteo", "aspersion"));
        cmbSector.setItems(FXCollections.observableArrayList("interior", "exterior"));

        cmbTipoOrden.valueProperty().addListener((obs, oldVal, newVal) -> configurarCamposPorTipo(newVal));
        rbSolicitanteExistente.selectedProperty().addListener((obs, oldVal, newVal) -> actualizarModoSolicitante());
        cmbSolicitanteExistente.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && rbSolicitanteExistente.isSelected()) {
                rellenarCamposSolicitante(newVal);
            }
        });

        configurarCamposPorTipo(cmbTipoOrden.getValue());
        actualizarModoSolicitante();
        cargarSolicitantes();
    }

    public void setOnGuardadoExitoso(Runnable onGuardadoExitoso) {
        this.onGuardadoExitoso = onGuardadoExitoso;
    }

    public void prepararEdicion(OrdenJardineria orden) {
        this.ordenEnEdicion = orden;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidadVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        cmbEstado.setValue(orden.getEstado());

        cmbTipoOrden.setValue(orden.getTipo());
        cmbTipoOrden.setDisable(true);
        if (orden instanceof Poda) {
            Poda poda = (Poda) orden;
            txtPlantas.setText(String.valueOf(poda.getPlantas()));
            cmbAltura.setValue(poda.getAltura());
        } else if (orden instanceof Riego) {
            Riego riego = (Riego) orden;
            cmbSistema.setValue(riego.getSistema());
            cmbSector.setValue(riego.getSector());
        }

        seleccionarSolicitanteExistente(orden.getSolicitante().getCodigo());
    }

    private void seleccionarSolicitanteExistente(String codigo) {
        rbSolicitanteExistente.setSelected(true);
        for (Solicitante s : cmbSolicitanteExistente.getItems()) {
            if (s.getCodigo().equalsIgnoreCase(codigo)) {
                cmbSolicitanteExistente.setValue(s);
                break;
            }
        }
        actualizarModoSolicitante();
    }

    // RF6: solo se habilitan los campos del tipo elegido
    private void configurarCamposPorTipo(String tipo) {
        lblMensajeError.setText("");
        boolean esPoda = "Poda".equals(tipo);

        txtPlantas.setDisable(!esPoda);
        cmbAltura.setDisable(!esPoda);
        cmbSistema.setDisable(esPoda);
        cmbSector.setDisable(esPoda);
    }

    private void actualizarModoSolicitante() {
        boolean usarExistente = rbSolicitanteExistente.isSelected();
        cmbSolicitanteExistente.setDisable(!usarExistente);
        txtCodigoSolicitante.setDisable(usarExistente);
        txtNombreSolicitante.setDisable(usarExistente);
        txtCorreoSolicitante.setDisable(usarExistente);

        Solicitante seleccionado = cmbSolicitanteExistente.getValue();
        if (usarExistente && seleccionado != null) {
            rellenarCamposSolicitante(seleccionado);
        }
    }

    private void rellenarCamposSolicitante(Solicitante s) {
        txtCodigoSolicitante.setText(s.getCodigo());
        txtNombreSolicitante.setText(s.getNombre());
        txtCorreoSolicitante.setText(s.getCorreo());
    }

    private void cargarSolicitantes() {
        try {
            cmbSolicitanteExistente.setItems(FXCollections.observableArrayList(repositorio.listarSolicitantes()));
        } catch (RuntimeException e) {
            lblMensajeError.setText(e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        lblMensajeError.setText("");
        try {
            boolean solicitanteNuevo = rbSolicitanteNuevo.isSelected();
            Solicitante solicitante = obtenerSolicitante(solicitanteNuevo);
            OrdenJardineria orden = construirOrden(solicitante);

            if (ordenEnEdicion == null) {
                repositorio.registrar(orden, solicitanteNuevo);
            } else {
                repositorio.actualizar(orden, solicitanteNuevo);
            }

            if (onGuardadoExitoso != null) {
                onGuardadoExitoso.run();
            }
            cerrarVentana();
        } catch (ValidacionException | ErrorBaseDatosException e) {
            lblMensajeError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Solicitante obtenerSolicitante(boolean solicitanteNuevo) {
        if (!solicitanteNuevo) {
            Solicitante seleccionado = cmbSolicitanteExistente.getValue();
            if (seleccionado == null) {
                throw new ValidacionException("Seleccione un solicitante existente o elija Solicitante nuevo.");
            }
            return seleccionado;
        }
        return new Solicitante(txtCodigoSolicitante.getText(), txtNombreSolicitante.getText(),
                txtCorreoSolicitante.getText());
    }

    private OrdenJardineria construirOrden(Solicitante solicitante) {
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int visitas = leerEntero(txtCantidadVisitas.getText(), "las visitas debe ser un número entero.");

        EstadoSolicitud estado = ordenEnEdicion == null ? EstadoSolicitud.PENDIENTE : ordenEnEdicion.getEstado();

        if ("Poda".equals(cmbTipoOrden.getValue())) {
            int plantas = leerEntero(txtPlantas.getText(), "las plantas debe ser un número entero.");
            return new Poda(codigo, descripcion, visitas, estado, solicitante, plantas, cmbAltura.getValue());
        }
        return new Riego(codigo, descripcion, visitas, estado, solicitante,
                cmbSistema.getValue(), cmbSector.getValue());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}
