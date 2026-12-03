package cl.duoc.brisamarina.controller;

import cl.duoc.brisamarina.dao.HabitacionDAO;
import cl.duoc.brisamarina.dao.HabitacionDAOImpl;
import cl.duoc.brisamarina.dao.PersistenciaException;
import cl.duoc.brisamarina.model.Estandar;
import cl.duoc.brisamarina.model.Habitacion;
import cl.duoc.brisamarina.model.Suite;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz HabitacionDAO.
 */
public class MainController {

    // =====================================================================
    // PRÁCTICA: asigna aquí tu implementación de HabitacionDAO
    //           (por ejemplo: = new MiImplementacionDAO();).
    //           No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final HabitacionDAO dao = new HabitacionDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtSuperficie;
    @FXML private TextField txtVista;
    @FXML private CheckBox chkAnticipada;
    @FXML private CheckBox chkDesayuno;
    @FXML private TextField txtCamas;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Habitacion> tabla;
    @FXML private TableColumn<Habitacion, Integer> colId;
    @FXML private TableColumn<Habitacion, String> colTipo;
    @FXML private TableColumn<Habitacion, String> colCodigo;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, Double> colSuperficie;
    @FXML private TableColumn<Habitacion, String> colCosto;

    @FXML private Label lblMensaje;

    /** Habitación que se está editando; null cuando el formulario registra una nueva. */
    private Habitacion habitacionEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Suite.TIPO, Estandar.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCapacidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCapacidad()));
        colSuperficie.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSuperficie()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoNoche())));
        tabla.setPlaceholder(new Label("No hay habitaciones para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Habitacion habitacion;
        try {
            habitacion = crearHabitacionDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (habitacionEnEdicion == null) {
                dao.insertar(habitacion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(habitacion) + " registrada correctamente.");
            } else {
                habitacion.setId(habitacionEnEdicion.getId());
                dao.actualizar(habitacion);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(habitacion) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Habitacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una habitación de la tabla para editar.");
            return;
        }
        habitacionEnEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCapacidad.setText(String.valueOf(seleccionada.getCapacidad()));
        txtSuperficie.setText(String.valueOf(seleccionada.getSuperficie()));
        if (seleccionada instanceof Suite suite) {
            txtVista.setText(suite.getVista());
            chkAnticipada.setSelected(suite.isReservaAnticipada());
            chkDesayuno.setSelected(suite.isDesayunoIncluido());
        } else if (seleccionada instanceof Estandar estandar) {
            txtCamas.setText(String.valueOf(estandar.getCamas()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando la habitación " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Habitacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una habitación de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (habitacionEnEdicion != null && habitacionEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todas las habitaciones desde el almacenamiento y las muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de HabitacionDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Habitacion crearHabitacionDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de habitación.");
        }
        String codigo = txtCodigo.getText();
        int capacidad = leerEntero(txtCapacidad.getText(), "La capacidad debe ser un número entero.");
        double superficie = leerDecimal(txtSuperficie.getText(), "La superficie debe ser un número.");

        if (Suite.TIPO.equals(tipo)) {
            return new Suite(codigo, capacidad, superficie, txtVista.getText(),
                    chkAnticipada.isSelected(), chkDesayuno.isSelected());
        }
        int camas = leerEntero(txtCamas.getText(), "La cantidad de camas debe ser un número entero.");
        return new Estandar(codigo, capacidad, superficie, camas);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esSuite = Suite.TIPO.equals(cbTipo.getValue());
        boolean esEstandar = Estandar.TIPO.equals(cbTipo.getValue());
        txtVista.setDisable(!esSuite);
        chkAnticipada.setDisable(!esSuite);
        chkDesayuno.setDisable(!esSuite);
        txtCamas.setDisable(!esEstandar);
    }

    private void limpiarFormulario() {
        habitacionEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtCapacidad.clear();
        txtSuperficie.clear();
        txtVista.clear();
        chkAnticipada.setSelected(false);
        chkDesayuno.setSelected(false);
        txtCamas.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Habitacion habitacion) {
        return habitacion.getCodigo() + " (" + habitacion.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
