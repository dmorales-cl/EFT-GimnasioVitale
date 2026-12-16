package cl.duoc.eftgimnasiovitale.controller;

import cl.duoc.eftgimnasiovitale.model.PlanEntrenamiento;
import cl.duoc.eftgimnasiovitale.model.Socio;
import cl.duoc.eftgimnasiovitale.repository.PlanRepository;
import cl.duoc.eftgimnasiovitale.repository.SocioRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VitaleController {

    // Controles Bloque 1: Socios
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private Label lblMensajeSocio;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colSocioRut;
    @FXML private TableColumn<Socio, String> colSocioNombre;
    @FXML private TableColumn<Socio, String> colSocioTelefono;

    // Controles Bloque 2: Planes
    @FXML private TextField txtBuscarPlan;
    @FXML private Label lblMensajePlan;
    @FXML private TableView<PlanEntrenamiento> tablaPlanes;
    @FXML private TableColumn<PlanEntrenamiento, String> colPlanCodigo;
    @FXML private TableColumn<PlanEntrenamiento, String> colPlanTipo;
    @FXML private TableColumn<PlanEntrenamiento, String> colPlanSocio;
    @FXML private TableColumn<PlanEntrenamiento, String> colPlanDetalle;
    @FXML private TableColumn<PlanEntrenamiento, Integer> colPlanMeses;
    @FXML private TableColumn<PlanEntrenamiento, String> colPlanEstado;
    @FXML private TableColumn<PlanEntrenamiento, Integer> colPlanTotal;

    private final SocioRepository socioRepository = new SocioRepository();
    private final PlanRepository planRepository = new PlanRepository();

    private final ObservableList<PlanEntrenamiento> listaObservablePlanes = FXCollections.observableArrayList();
    private FilteredList<PlanEntrenamiento> listaFiltradaPlanes;

    @FXML
    private void initialize() {
        configurarTablaSocios();
        configurarTablaYBuscadorPlanes();
        cargarDatosDesdeBD();
    }

    private void configurarTablaSocios() {
        colSocioRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colSocioNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colSocioTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        tablaSocios.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtRutSocio.setText(seleccionado.getRut());
                txtRutSocio.setDisable(true);
                txtNombreSocio.setText(seleccionado.getNombreCompleto());
                txtTelefonoSocio.setText(seleccionado.getTelefono());
                lblMensajeSocio.setText("");
            }
        });
    }

    private void configurarTablaYBuscadorPlanes() {
        colPlanCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoPlan"));
        colPlanTipo.setCellValueFactory(new PropertyValueFactory<>("tipoPlan"));
        colPlanSocio.setCellValueFactory(new PropertyValueFactory<>("nombreSocio"));
        colPlanDetalle.setCellValueFactory(new PropertyValueFactory<>("detalleEspecifico"));
        colPlanMeses.setCellValueFactory(new PropertyValueFactory<>("duracionMeses"));
        colPlanEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPlanTotal.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().calcularCostoTotal()).asObject()
        );

        // Búsqueda dinámica en tiempo real con FilteredList
        listaFiltradaPlanes = new FilteredList<>(listaObservablePlanes, plan -> true);
        tablaPlanes.setItems(listaFiltradaPlanes);

        txtBuscarPlan.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            listaFiltradaPlanes.setPredicate(plan -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = plan.getCodigoPlan().toLowerCase().contains(filtro);
                boolean coincideNombre = plan.getNombreSocio().toLowerCase().contains(filtro);
                boolean coincideRut = plan.getRutSocio().toLowerCase().contains(filtro);
                return coincideCodigo || coincideNombre || coincideRut;
            });
        });
    }

    private void cargarDatosDesdeBD() {
        try {
            List<Socio> socios = socioRepository.buscarTodos();
            tablaSocios.setItems(FXCollections.observableArrayList(socios));

            List<PlanEntrenamiento> planes = planRepository.buscarTodos();
            listaObservablePlanes.setAll(planes);
        } catch (SQLException e) {
            mostrarErrorSocio("Error de conexión con MySQL al cargar datos.");
            mostrarErrorPlan("Error de conexión con MySQL al cargar datos.");
            e.printStackTrace();
        }
    }

    // CRUD SOCIOS

    @FXML
    private void guardarSocio() {
        String rut = txtRutSocio.getText().trim();
        String nombre = txtNombreSocio.getText().trim();
        String telefono = txtTelefonoSocio.getText().trim();

        if (!validarCamposSocio(rut, nombre, telefono)) {
            return;
        }

        try {
            if (socioRepository.buscarPorRut(rut) != null) {
                mostrarErrorSocio("Ya existe un socio registrado con ese RUT.");
                return;
            }
            Socio nuevoSocio = new Socio(rut, nombre, telefono);
            socioRepository.agregar(nuevoSocio);
            limpiarFormularioSocio();
            cargarDatosDesdeBD();
            mostrarExitoSocio("Socio registrado correctamente.");
        } catch (SQLException e) {
            mostrarErrorSocio("No fue posible guardar el socio en MySQL.");
            e.printStackTrace();
        }
    }

    @FXML
    private void actualizarSocio() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorSocio("Selecciona un socio de la tabla para actualizar.");
            return;
        }

        String rut = txtRutSocio.getText().trim();
        String nombre = txtNombreSocio.getText().trim();
        String telefono = txtTelefonoSocio.getText().trim();

        if (!validarCamposSocio(rut, nombre, telefono)) {
            return;
        }

        try {
            Socio socioEditado = new Socio(rut, nombre, telefono);
            socioRepository.actualizar(socioEditado);
            limpiarFormularioSocio();
            cargarDatosDesdeBD();
            mostrarExitoSocio("Socio actualizado correctamente.");
        } catch (SQLException e) {
            mostrarErrorSocio("No fue posible actualizar el socio.");
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminarSocio() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorSocio("Selecciona un socio de la tabla para eliminar.");
            return;
        }

        if (!confirmarEliminacion("Eliminar Socio",
                "¿Estás seguro de eliminar al socio " + seleccionado.getNombreCompleto() + "?")) {
            return;
        }

        try {
            socioRepository.eliminar(seleccionado.getRut());
            limpiarFormularioSocio();
            cargarDatosDesdeBD();
            mostrarExitoSocio("Socio eliminado correctamente.");
        } catch (SQLException e) {
            mostrarErrorSocio("No se puede eliminar el socio porque tiene planes asociados.");
            e.printStackTrace();
        }
    }

    @FXML
    private void limpiarFormularioSocio() {
        txtRutSocio.clear();
        txtRutSocio.setDisable(false);
        txtNombreSocio.clear();
        txtTelefonoSocio.clear();
        lblMensajeSocio.setText("");
        tablaSocios.getSelectionModel().clearSelection();
    }

    private boolean validarCamposSocio(String rut, String nombre, String telefono) {
        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            mostrarErrorSocio("Todos los campos del socio son obligatorios.");
            return false;
        }
        if (!rut.matches("\\d{7,8}-[0-9kK]")) {
            mostrarErrorSocio("Formato de RUT inválido. Ejemplo válido: 12345678-9");
            return false;
        }
        if (!telefono.matches("\\d{9}")) {
            mostrarErrorSocio("El teléfono debe tener exactamente 9 dígitos numéricos.");
            return false;
        }
        return true;
    }

    // Vista 2 Y CRUD PLANES

    @FXML
    private void abrirModalNuevoPlan() {
        abrirModalPlan(null);
    }

    @FXML
    private void abrirModalEditarPlan() {
        PlanEntrenamiento seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorPlan("Selecciona un plan de la tabla para editar.");
            return;
        }
        abrirModalPlan(seleccionado);
    }

    private void abrirModalPlan(PlanEntrenamiento planAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/eftgimnasiovitale/formulario-plan.fxml")
            );
            Parent root = loader.load();

            FormularioPlanController modalController = loader.getController();
            List<Socio> socios = socioRepository.buscarTodos();

            if (planAEditar == null) {
                modalController.prepararNuevoPlan(socios);
            } else {
                modalController.prepararEdicionPlan(planAEditar, socios);
            }

            Stage modalStage = new Stage();
            modalStage.setTitle(planAEditar == null ? "Registrar Nuevo Plan" : "Editar Plan");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tablaPlanes.getScene().getWindow());
            modalStage.setResizable(false);
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            if (modalController.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
                mostrarExitoPlan(planAEditar == null
                        ? "Plan registrado correctamente."
                        : "Plan actualizado correctamente.");
            }
        } catch (IOException | SQLException e) {
            mostrarErrorPlan("No se pudo abrir el formulario de planes.");
            e.printStackTrace();
        }
    }

    @FXML
    private void eliminarPlan() {
        PlanEntrenamiento seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarErrorPlan("Selecciona un plan de la tabla para eliminar.");
            return;
        }

        if (!confirmarEliminacion("Eliminar Plan",
                "¿Estás seguro de eliminar el plan " + seleccionado.getCodigoPlan() + "?")) {
            return;
        }

        try {
            planRepository.eliminar(seleccionado.getCodigoPlan(), seleccionado.getTipoPlan());
            cargarDatosDesdeBD();
            mostrarExitoPlan("Plan eliminado correctamente.");
        } catch (SQLException e) {
            mostrarErrorPlan("No fue posible eliminar el plan.");
            e.printStackTrace();
        }
    }

    private boolean confirmarEliminacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mostrarErrorSocio(String msg) {
        lblMensajeSocio.setStyle("-fx-text-fill: #c62828;");
        lblMensajeSocio.setText(msg);
    }

    private void mostrarExitoSocio(String msg) {
        lblMensajeSocio.setStyle("-fx-text-fill: #2e7d32;");
        lblMensajeSocio.setText(msg);
    }

    private void mostrarErrorPlan(String msg) {
        lblMensajePlan.setStyle("-fx-text-fill: #c62828;");
        lblMensajePlan.setText(msg);
    }

    private void mostrarExitoPlan(String msg) {
        lblMensajePlan.setStyle("-fx-text-fill: #2e7d32;");
        lblMensajePlan.setText(msg);
    }
}