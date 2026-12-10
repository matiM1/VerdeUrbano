package org.example.controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;
import org.example.DAO.OrdenJardineriaDAO;

import java.util.ArrayList;
import java.util.List;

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
    private ComboBox<String> cmbTipoOrden;

    @FXML
    private ToggleGroup grupoSolicitante;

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
    private Label lblCampo1;

    @FXML
    private TextField txtCampo1;

    @FXML
    private Label lblCampo2;

    @FXML
    private TextField txtCampo2;

    @FXML
    private Label lblMensajeError;

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    private final OrdenJardineriaDAO ordenDAO = new OrdenJardineriaDAO();
    private OrdenJardineria ordenEnEdicion;
    private Runnable onGuardadoExitoso;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.getSelectionModel().selectFirst();

        cmbTipoOrden.setItems(FXCollections.observableArrayList("Poda", "Riego"));
        cmbTipoOrden.getSelectionModel().selectFirst();

        cmbTipoOrden.valueProperty().addListener((obs, oldVal, newVal) -> configurarCamposPorTipo(newVal));

        if (grupoSolicitante != null) {
            grupoSolicitante.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> actualizarModoSolicitante());
        } else {
            rbSolicitanteExistente.selectedProperty().addListener((obs, oldVal, newVal) -> actualizarModoSolicitante());
            rbSolicitanteNuevo.selectedProperty().addListener((obs, oldVal, newVal) -> actualizarModoSolicitante());
        }

        cargarSolicitantesDesdeOrdenes();
        configurarCamposPorTipo(cmbTipoOrden.getValue());
        actualizarModoSolicitante();
    }

    public void setOnGuardadoExitoso(Runnable onGuardadoExitoso) {
        this.onGuardadoExitoso = onGuardadoExitoso;
    }

    public void prepararEdicion(OrdenJardineria orden) {
        this.ordenEnEdicion = orden;
        if (orden == null) {
            return;
        }

        txtCodigo.setText(seguro(orden.getCodigo()));
        txtCodigo.setDisable(true);
        txtCodigo.setEditable(false);

        if (txtDescripcion != null) {
            txtDescripcion.setText(seguro(orden.getDescripcion()));
        }
        if (txtCantidadVisitas != null) {
            txtCantidadVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        }
        if (orden.getEstado() != null) {
            cmbEstado.setValue(normalizarEstado(orden.getEstado()));
        }

        if (orden instanceof Poda poda) {
            cmbTipoOrden.setValue("Poda");
            configurarCamposPorTipo("Poda");
            txtCampo1.setText(String.valueOf(poda.getPlantas()));
            txtCampo2.setText(seguro(poda.getAltura()));
        } else if (orden instanceof Riego riego) {
            cmbTipoOrden.setValue("Riego");
            configurarCamposPorTipo("Riego");
            txtCampo1.setText(seguro(riego.getSistema()));
            txtCampo2.setText(seguro(riego.getSector()));
        }

        if (orden.getSolicitante() != null) {
            rbSolicitanteNuevo.setSelected(true);
            actualizarModoSolicitante();
            if (txtCodigoSolicitante != null) {
                txtCodigoSolicitante.setText(seguro(orden.getSolicitante().getCodigo()));
            }
            if (txtNombreSolicitante != null) {
                txtNombreSolicitante.setText(seguro(orden.getSolicitante().getNombre()));
            }
            if (txtCorreoSolicitante != null) {
                txtCorreoSolicitante.setText(seguro(orden.getSolicitante().getCorreo()));
            }
        }
    }

    private void configurarCamposPorTipo(String tipo) {
        lblMensajeError.setText("");
        if ("Riego".equalsIgnoreCase(tipo)) {
            lblCampo1.setText("Sistema (goteo / aspersion):");
            txtCampo1.setPromptText("goteo o aspersion");
            txtCampo1.setDisable(false);

            lblCampo2.setText("Sector (interior / exterior):");
            txtCampo2.setPromptText("interior o exterior");
            txtCampo2.setDisable(false);
        } else {
            lblCampo1.setText("Plantas (1 - 500):");
            txtCampo1.setPromptText("Ej: 10");
            txtCampo1.setDisable(false);

            lblCampo2.setText("Altura (baja / alta):");
            txtCampo2.setPromptText("baja o alta");
            txtCampo2.setDisable(false);
        }
    }

    private void actualizarModoSolicitante() {
        boolean usarExistente = rbSolicitanteExistente != null && rbSolicitanteExistente.isSelected();
        if (cmbSolicitanteExistente != null) {
            cmbSolicitanteExistente.setDisable(!usarExistente);
        }

        boolean bloquearNuevo = usarExistente;
        if (txtCodigoSolicitante != null) txtCodigoSolicitante.setDisable(bloquearNuevo);
        if (txtNombreSolicitante != null) txtNombreSolicitante.setDisable(bloquearNuevo);
        if (txtCorreoSolicitante != null) txtCorreoSolicitante.setDisable(bloquearNuevo);

        if (usarExistente && cmbSolicitanteExistente != null) {
            Solicitante sel = cmbSolicitanteExistente.getValue();
            if (sel != null) {
                rellenarCamposSolicitante(sel);
            }
        }
    }

    private void rellenarCamposSolicitante(Solicitante sel) {
        if (txtCodigoSolicitante != null) txtCodigoSolicitante.setText(seguro(sel.getCodigo()));
        if (txtNombreSolicitante != null) txtNombreSolicitante.setText(seguro(sel.getNombre()));
        if (txtCorreoSolicitante != null) txtCorreoSolicitante.setText(seguro(sel.getCorreo()));
    }

    private void cargarSolicitantesDesdeOrdenes() {
        if (cmbSolicitanteExistente == null) {
            return;
        }
        List<Solicitante> encontrados = new ArrayList<>();
        try {
            List<OrdenJardineria> ordenes = ordenDAO.Listar();
            for (OrdenJardineria o : ordenes) {
                if (o.getSolicitante() != null && o.getSolicitante().getCodigo() != null) {
                    boolean yaExiste = encontrados.stream()
                            .anyMatch(s -> s.getCodigo() != null
                                    && s.getCodigo().equalsIgnoreCase(o.getSolicitante().getCodigo()));
                    if (!yaExiste) {
                        encontrados.add(o.getSolicitante());
                    }
                }
            }
        } catch (Exception ignored) {
        }
        cmbSolicitanteExistente.setItems(FXCollections.observableArrayList(encontrados));
        cmbSolicitanteExistente.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && rbSolicitanteExistente != null && rbSolicitanteExistente.isSelected()) {
                rellenarCamposSolicitante(newVal);
            }
        });
    }

    @FXML
    private void onGuardar() {
        lblMensajeError.setText("");

        String codigo = textoSeguro(txtCodigo);
        String descripcion = textoSeguro(txtDescripcion);
        String estado = cmbEstado.getValue();
        String tipo = cmbTipoOrden.getValue();

        if (codigo.isEmpty()) {
            lblMensajeError.setText("Debe ingresar un código de orden.");
            return;
        }
        if (descripcion.isEmpty()) {
            lblMensajeError.setText("Debe ingresar una descripción.");
            return;
        }
        if (estado == null || estado.isBlank()) {
            lblMensajeError.setText("Debe seleccionar un estado.");
            return;
        }
        if (tipo == null || tipo.isBlank()) {
            lblMensajeError.setText("Debe seleccionar un tipo de orden.");
            return;
        }

        int cantidadVisitas;
        try {
            cantidadVisitas = Integer.parseInt(textoSeguro(txtCantidadVisitas));
            if (cantidadVisitas <= 0) {
                lblMensajeError.setText("La cantidad de visitas debe ser mayor que 0.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMensajeError.setText("Ingrese una cantidad de visitas numérica válida.");
            return;
        }

        Solicitante solicitante = obtenerSolicitanteValidado();
        if (solicitante == null) {
            return;
        }

        OrdenJardineria ordenConstruida;
        try {
            if ("Poda".equalsIgnoreCase(tipo)) {
                if (txtCampo1.isDisabled() || txtCampo2.isDisabled()) {
                    lblMensajeError.setText("Los campos de Poda están deshabilitados.");
                    return;
                }
                int plantas = Integer.parseInt(textoSeguro(txtCampo1));
                String altura = textoSeguro(txtCampo2);
                ordenConstruida = new Poda(codigo, descripcion, cantidadVisitas, estado, solicitante, plantas, altura);
            } else if ("Riego".equalsIgnoreCase(tipo)) {
                if (txtCampo1.isDisabled() || txtCampo2.isDisabled()) {
                    lblMensajeError.setText("Los campos de Riego están deshabilitados.");
                    return;
                }
                String sistema = textoSeguro(txtCampo1);
                String sector = textoSeguro(txtCampo2);
                ordenConstruida = new Riego(codigo, descripcion, cantidadVisitas, estado, solicitante, sistema, sector);
            } else {
                lblMensajeError.setText("Tipo de orden no válido.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMensajeError.setText("El número de plantas debe ser un entero válido.");
            return;
        } catch (IllegalArgumentException e) {
            lblMensajeError.setText(e.getMessage());
            return;
        }

        try {
            if (ordenEnEdicion == null) {
                ordenDAO.Insertar(ordenConstruida);
            } else {
                ordenDAO.actualizar(ordenConstruida);
            }

            if (onGuardadoExitoso != null) {
                onGuardadoExitoso.run();
            }
            cerrarVentana();
        } catch (Exception e) {
            lblMensajeError.setText("Error al guardar en base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Solicitante obtenerSolicitanteValidado() {
        if (rbSolicitanteExistente != null && rbSolicitanteExistente.isSelected()) {
            Solicitante seleccionado = cmbSolicitanteExistente != null ? cmbSolicitanteExistente.getValue() : null;
            if (seleccionado == null) {
                lblMensajeError.setText("Seleccione un solicitante existente o elija 'Solicitante nuevo'.");
                return null;
            }
            return seleccionado;
        }

        String codigoSol = (txtCodigoSolicitante != null && !txtCodigoSolicitante.isDisabled()) ? textoSeguro(txtCodigoSolicitante) : "";
        String nombreSol = (txtNombreSolicitante != null && !txtNombreSolicitante.isDisabled()) ? textoSeguro(txtNombreSolicitante) : "";
        String correoSol = (txtCorreoSolicitante != null && !txtCorreoSolicitante.isDisabled()) ? textoSeguro(txtCorreoSolicitante) : "";

        if (codigoSol.isEmpty() || nombreSol.isEmpty() || correoSol.isEmpty()) {
            lblMensajeError.setText("Complete código, nombre y correo del solicitante.");
            return null;
        }
        return new Solicitante(codigoSol, nombreSol, correoSol);
    }

    private String textoSeguro(TextField campo) {
        return (campo == null || campo.getText() == null) ? "" : campo.getText().trim();
    }

    private String normalizarEstado(String estado) {
        return switch (estado) {
            case "pendiente", "Pendiente" -> "Pendiente";
            case "enProceso", "En proceso", "En Proceso" -> "En proceso";
            case "finalizada", "Finalizada" -> "Finalizada";
            default -> estado;
        };
    }

    private String seguro(String valor) {
        return valor == null ? "" : valor;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}