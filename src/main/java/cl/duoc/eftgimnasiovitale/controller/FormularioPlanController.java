package cl.duoc.eftgimnasiovitale.controller;

import cl.duoc.eftgimnasiovitale.model.PlanClases;
import cl.duoc.eftgimnasiovitale.model.PlanEntrenamiento;
import cl.duoc.eftgimnasiovitale.model.PlanSala;
import cl.duoc.eftgimnasiovitale.model.Socio;
import cl.duoc.eftgimnasiovitale.repository.PlanRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class FormularioPlanController {

    @FXML private Label lblTituloModal;
    @FXML private ComboBox<String> cmbTipoPlan;
    @FXML private ComboBox<Socio> cmbSocioPlan;
    @FXML private TextField txtCodigoPlan;
    @FXML private TextField txtDuracionMeses;
    @FXML private ComboBox<String> cmbEstadoPlan;

    @FXML private VBox boxSala;
    @FXML private ComboBox<String> cmbTurnoSala;
    @FXML private CheckBox chkZonaFuncional;

    @FXML private VBox boxClases;
    @FXML private ComboBox<String> cmbDisciplinaClases;
    @FXML private CheckBox chkPaseLibre;

    @FXML private Label lblMensajeModal;

    private final PlanRepository planRepository = new PlanRepository();
    private boolean esModoEdicion = false;
    private String estadoOriginal = null;
    private boolean guardadoExitoso = false;

    @FXML
    private void initialize() {
        cmbTipoPlan.getItems().addAll("SALA", "CLASES");
        cmbEstadoPlan.getItems().addAll("Pendiente pago", "Activo", "Finalizado", "Cancelado");
        cmbEstadoPlan.setValue("Pendiente pago");

        cmbTurnoSala.getItems().addAll("Mañana", "Tarde", "Full");
        cmbDisciplinaClases.getItems().addAll("Spinning", "Crossfit", "Yoga");

        boxSala.setDisable(true);
        boxClases.setDisable(true);

        cmbTipoPlan.valueProperty().addListener((obs, anterior, tipoSeleccionado) -> {
            actualizarCamposPorTipo(tipoSeleccionado);
        });
    }

    private void actualizarCamposPorTipo(String tipoSeleccionado) {
        boolean esSala = "SALA".equals(tipoSeleccionado);
        boolean esClases = "CLASES".equals(tipoSeleccionado);

        boxSala.setDisable(!esSala);
        boxClases.setDisable(!esClases);

        if (!esSala) {
            cmbTurnoSala.setValue(null);
            chkZonaFuncional.setSelected(false);
        }
        if (!esClases) {
            cmbDisciplinaClases.setValue(null);
            chkPaseLibre.setSelected(false);
        }
    }

    public void prepararNuevoPlan(List<Socio> sociosDisponibles) {
        this.esModoEdicion = false;
        lblTituloModal.setText("Nuevo Plan de Entrenamiento");
        cmbSocioPlan.setItems(FXCollections.observableArrayList(sociosDisponibles));
        cmbEstadoPlan.setValue("Pendiente pago");
        txtCodigoPlan.setDisable(false);
        cmbTipoPlan.setDisable(false);
    }

    public void prepararEdicionPlan(PlanEntrenamiento plan, List<Socio> sociosDisponibles) {
        this.esModoEdicion = true;
        this.estadoOriginal = plan.getEstado();
        lblTituloModal.setText("Editar Plan: " + plan.getCodigoPlan());
        cmbSocioPlan.setItems(FXCollections.observableArrayList(sociosDisponibles));

        // Código cargado y bloqueado en modo edición
        txtCodigoPlan.setText(plan.getCodigoPlan());
        txtCodigoPlan.setDisable(true);
        cmbTipoPlan.setValue(plan.getTipoPlan());
        cmbTipoPlan.setDisable(true);

        txtDuracionMeses.setText(String.valueOf(plan.getDuracionMeses()));
        cmbEstadoPlan.setValue(plan.getEstado());

        for (Socio s : cmbSocioPlan.getItems()) {
            if (s.getRut().equals(plan.getRutSocio())) {
                cmbSocioPlan.setValue(s);
                break;
            }
        }

        if (plan instanceof PlanSala) {
            PlanSala sala = (PlanSala) plan;
            cmbTurnoSala.setValue(sala.getTurnoAcceso());
            chkZonaFuncional.setSelected(sala.isIncluyeZonaFuncional());
        } else if (plan instanceof PlanClases) {
            PlanClases clases = (PlanClases) plan;
            cmbDisciplinaClases.setValue(clases.getDisciplina());
            chkPaseLibre.setSelected(clases.isPaseLibreMulticlase());
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    @FXML
    private void guardar() {
        String codigo = txtCodigoPlan.getText().trim().toUpperCase();
        Socio socio = cmbSocioPlan.getValue();
        String tipo = cmbTipoPlan.getValue();
        String duracionTexto = txtDuracionMeses.getText().trim();
        String nuevoEstado = cmbEstadoPlan.getValue();

        if (codigo.isEmpty() || socio == null || tipo == null || duracionTexto.isEmpty() || nuevoEstado == null) {
            lblMensajeModal.setText("Completa todos los campos obligatorios.");
            return;
        }

        if (!codigo.matches("PLN-\\d{4}")) {
            lblMensajeModal.setText("El código debe tener formato PLN-0001 (4 dígitos).");
            return;
        }

        int meses;
        try {
            meses = Integer.parseInt(duracionTexto);
            if (meses < 1 || meses > 24) {
                lblMensajeModal.setText("La duración debe estar entre 1 y 24 meses.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMensajeModal.setText("La duración debe ser un número entero.");
            return;
        }

        if (!esModoEdicion && !"Pendiente pago".equals(nuevoEstado)) {
            lblMensajeModal.setText("Todo plan nuevo debe iniciar en estado 'Pendiente pago'.");
            return;
        }

        if (esModoEdicion && !esTransicionEstadoValida(estadoOriginal, nuevoEstado)) {
            lblMensajeModal.setText("Transición de estado no permitida: " + estadoOriginal + " -> " + nuevoEstado);
            return;
        }

        PlanEntrenamiento plan;
        if ("SALA".equals(tipo)) {
            String turno = cmbTurnoSala.getValue();
            if (turno == null) {
                lblMensajeModal.setText("Selecciona un turno de acceso para Plan Sala.");
                return;
            }
            plan = new PlanSala(codigo, meses, nuevoEstado, socio, turno, chkZonaFuncional.isSelected());
        } else {
            String disciplina = cmbDisciplinaClases.getValue();
            if (disciplina == null) {
                lblMensajeModal.setText("Selecciona una disciplina para Plan Clases.");
                return;
            }
            plan = new PlanClases(codigo, meses, nuevoEstado, socio, disciplina, chkPaseLibre.isSelected());
        }

        try {
            if (!esModoEdicion) {
                if (planRepository.existeCodigo(codigo)) {
                    lblMensajeModal.setText("Ya existe un plan registrado con el código " + codigo);
                    return;
                }
                planRepository.agregar(plan);
            } else {
                planRepository.actualizar(plan);
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (SQLException e) {
            lblMensajeModal.setText("Error al guardar en MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void cancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigoPlan.getScene().getWindow();
        stage.close();
    }

    private boolean esTransicionEstadoValida(String actual, String siguiente) {
        if (actual == null || actual.equals(siguiente)) {
            return true;
        }
        if ("Pendiente pago".equals(actual)) {
            return "Activo".equals(siguiente) || "Cancelado".equals(siguiente);
        }
        if ("Activo".equals(actual)) {
            return "Finalizado".equals(siguiente) || "Cancelado".equals(siguiente);
        }
        return false;
    }
}