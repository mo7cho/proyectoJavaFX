package com.duoc.tallermecanico.controller;

import com.duoc.tallermecanico.dao.RepuestoDaoException;
import com.duoc.tallermecanico.model.Filtro;
import com.duoc.tallermecanico.model.Neumatico;
import com.duoc.tallermecanico.model.Repuesto;
import com.duoc.tallermecanico.repository.RepuestoRepository;
import com.duoc.tallermecanico.repository.RepuestoRepositoryImpl;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.Year;
import java.util.List;
import java.util.Optional;

public class RepuestoController {
    private static final String TIPO_FILTRO = "Filtro";
    private static final String TIPO_NEUMATICO = "Neumático";

    private Repuesto repuestoSeleccionado = null;
    private final RepuestoRepository repo;

    public RepuestoController() {
        this.repo = new RepuestoRepositoryImpl();
    }

    // Controles del formulario
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecio;
    @FXML private CheckBox chkOriginal;
    @FXML private ComboBox<String> cmbTipoRepuesto;
    @FXML private CheckBox chkEspecifico;
    @FXML private Label lblOpcion;
    @FXML private ComboBox<String> cmbOpcion;
    @FXML private Label lblModo;
    @FXML private Button btnCrear;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private TextField txtBuscarId;

    // Controles de la tabla
    @FXML private TableView<Repuesto> tableRepuestos;
    @FXML private TableColumn<Repuesto, Number> colId;
    @FXML private TableColumn<Repuesto, String> colTipo;
    @FXML private TableColumn<Repuesto, String> colDescripcion;
    @FXML private TableColumn<Repuesto, String> colOriginal;
    @FXML private TableColumn<Repuesto, Number> colAnio;
    @FXML private TableColumn<Repuesto, Number> colPrecio;
    @FXML private TableColumn<Repuesto, String> colDetalle;
    @FXML private TableColumn<Repuesto, String> colCompatibilidad;

    @FXML
    public void initialize() {
        configurarFormulario();
        configurarColumnas();
        cargarTabla();

        tableRepuestos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarRepuestoEnFormulario(seleccionado);
            }
        });
    }

    private void configurarFormulario() {
        cmbTipoRepuesto.setItems(FXCollections.observableArrayList(TIPO_FILTRO, TIPO_NEUMATICO));
        cmbTipoRepuesto.valueProperty().addListener((obs, anterior, actual) -> actualizarOpciones(actual));
        cmbTipoRepuesto.getSelectionModel().selectFirst();
        actualizarOpciones(cmbTipoRepuesto.getValue());
        modoNuevo();
    }

    // Cambia etiquetas y opciones del ComboBox según el tipo elegido
    private void actualizarOpciones(String tipo) {
        if (TIPO_FILTRO.equals(tipo)) {
            lblOpcion.setText("Tipo de filtro:");
            chkEspecifico.setText("¿Es reutilizable?");
            cmbOpcion.setItems(FXCollections.observableArrayList(Filtro.TIPOS_FILTRO));
        } else if (TIPO_NEUMATICO.equals(tipo)) {
            lblOpcion.setText("Rodado:");
            chkEspecifico.setText("¿Es radial?");
            cmbOpcion.setItems(FXCollections.observableArrayList(Neumatico.RODADOS));
        } else {
            lblOpcion.setText("Opción:");
            chkEspecifico.setText("Característica");
            cmbOpcion.getItems().clear();
        }
        cmbOpcion.setValue(null);
        chkEspecifico.setSelected(false);
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colOriginal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isEsOriginal() ? "Sí" : "No"));
        colAnio.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAnioModeloCompatible()));
        colPrecio.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrecio()));

        colTipo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Filtro ? TIPO_FILTRO : TIPO_NEUMATICO));

        colDetalle.setCellValueFactory(c -> {
            Repuesto r = c.getValue();
            if (r instanceof Filtro f) {
                return new SimpleStringProperty(f.getTipoFiltro()
                        + (f.isEsReutilizable() ? " (reutilizable)" : " (desechable)"));
            } else if (r instanceof Neumatico n) {
                return new SimpleStringProperty(n.getRodado()
                        + (n.isEsRadial() ? " (radial)" : " (no radial)"));
            }
            return new SimpleStringProperty("");
        });

        // Campo calculado: no se persiste en la BD
        colCompatibilidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCompatibilidad()));
    }

    private void cargarRepuestoEnFormulario(Repuesto r) {
        this.repuestoSeleccionado = r;
        txtDescripcion.setText(r.getDescripcion());
        txtAnio.setText(String.valueOf(r.getAnioModeloCompatible()));
        txtPrecio.setText(String.valueOf(r.getPrecio()));
        chkOriginal.setSelected(r.isEsOriginal());

        if (r instanceof Filtro f) {
            cmbTipoRepuesto.setValue(TIPO_FILTRO);
            cmbOpcion.setValue(f.getTipoFiltro());
            chkEspecifico.setSelected(f.isEsReutilizable());
        } else if (r instanceof Neumatico n) {
            cmbTipoRepuesto.setValue(TIPO_NEUMATICO);
            cmbOpcion.setValue(n.getRodado());
            chkEspecifico.setSelected(n.isEsRadial());
        }

        cmbTipoRepuesto.setDisable(true);
        lblModo.setText("Modo: Editando ID #" + r.getId());
        btnCrear.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    private void modoNuevo() {
        repuestoSeleccionado = null;
        cmbTipoRepuesto.setDisable(false);
        lblModo.setText("Modo: Nuevo Repuesto");
        btnCrear.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    @FXML
    public void limpiarFormulario() {
        txtDescripcion.clear();
        txtAnio.clear();
        txtPrecio.clear();
        txtBuscarId.clear();
        chkOriginal.setSelected(false);
        tableRepuestos.getSelectionModel().clearSelection();
        cmbTipoRepuesto.getSelectionModel().selectFirst();
        actualizarOpciones(cmbTipoRepuesto.getValue());
        modoNuevo();
    }

    // ---------- CRUD ----------

    @FXML
    public void crearRepuesto() {
        Repuesto nuevo = construirDesdeFormulario(0);
        if (nuevo == null) return;
        try {
            repo.crearRepuesto(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Repuesto creado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (RepuestoDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void actualizarRepuesto() {
        if (repuestoSeleccionado == null) return;
        Repuesto modificado = construirDesdeFormulario(repuestoSeleccionado.getId());
        if (modificado == null) return;

        if (!confirmar("Confirmar actualización",
                "¿Actualizar el repuesto #" + repuestoSeleccionado.getId() + "?",
                "Los cambios se guardarán en la base de datos.")) {
            return;
        }
        try {
            repo.actualizarRepuesto(repuestoSeleccionado.getId(), modificado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Repuesto actualizado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (RepuestoDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    public void eliminarRepuesto() {
        if (repuestoSeleccionado == null) return;

        if (!confirmar("Confirmar eliminación",
                "¿Eliminar '" + repuestoSeleccionado.getDescripcion() + "'?",
                "Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            repo.eliminarRepuestoPorId(repuestoSeleccionado.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Repuesto eliminado correctamente.");
            limpiarFormulario();
            cargarTabla();
        } catch (RepuestoDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // Mostrar por ID
    @FXML
    public void buscarPorId() {
        long id;
        try {
            id = Long.parseLong(txtBuscarId.getText().trim());
            if (id <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido", "El ID debe ser un número entero mayor a 0.");
            return;
        }
        try {
            Repuesto encontrado = repo.obtenerRepuestoPorId(id);
            if (encontrado == null) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados", "No existe un repuesto con ID " + id + ".");
                return;
            }
            // Si está en la tabla, se selecciona (el listener carga el formulario)
            for (Repuesto r : tableRepuestos.getItems()) {
                if (r.getId() == id) {
                    tableRepuestos.getSelectionModel().select(r);
                    return;
                }
            }
            cargarRepuestoEnFormulario(encontrado);
        } catch (RepuestoDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    // ---------- Validación y utilidades ----------

    // Valida el formulario y arma el objeto. Devuelve null si algo falla (ya mostró la alerta).
    private Repuesto construirDesdeFormulario(long id) {
        String error = validarFormulario();
        if (!error.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", error);
            return null;
        }
        try {
            String descripcion = txtDescripcion.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            boolean original = chkOriginal.isSelected();
            boolean especifico = chkEspecifico.isSelected();
            String opcion = cmbOpcion.getValue();

            if (TIPO_FILTRO.equals(cmbTipoRepuesto.getValue())) {
                return new Filtro(id, original, descripcion, anio, precio, especifico, opcion);
            }
            return new Neumatico(id, original, descripcion, anio, precio, especifico, opcion);
        } catch (IllegalArgumentException e) {
            // Validación del modelo (setters)
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
            return null;
        }
    }

    private String validarFormulario() {
        StringBuilder sb = new StringBuilder();

        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            sb.append("- La descripción no puede estar vacía.\n");
        } else if (descripcion.length() > 100) {
            sb.append("- La descripción no puede superar los 100 caracteres.\n");
        }

        int anioMaximo = Year.now().getValue();
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 1900 || anio > anioMaximo) {
                sb.append("- El año debe estar entre 1900 y ").append(anioMaximo).append(".\n");
            }
        } catch (NumberFormatException e) {
            sb.append("- El año debe ser un número entero (ej: 2015).\n");
        }

        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            if (Double.isNaN(precio) || Double.isInfinite(precio) || precio <= 0) {
                sb.append("- El precio debe ser mayor a 0.\n");
            }
        } catch (NumberFormatException e) {
            sb.append("- El precio debe ser un número (ej: 15990.5).\n");
        }

        String tipo = cmbTipoRepuesto.getValue();
        if (tipo == null) {
            sb.append("- Selecciona el tipo de repuesto.\n");
        } else {
            List<String> validas = TIPO_FILTRO.equals(tipo) ? Filtro.TIPOS_FILTRO : Neumatico.RODADOS;
            String etiqueta = TIPO_FILTRO.equals(tipo) ? "tipo de filtro" : "rodado";
            if (cmbOpcion.getValue() == null || !validas.contains(cmbOpcion.getValue())) {
                sb.append("- Selecciona un ").append(etiqueta).append(" válido.\n");
            }
        }
        return sb.toString();
    }

    private void cargarTabla() {
        try {
            List<Repuesto> lista = repo.obtenerRepuestos();
            tableRepuestos.setItems(FXCollections.observableArrayList(lista));
        } catch (RepuestoDaoException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private boolean confirmar(String titulo, String encabezado, String contenido) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);
        Optional<ButtonType> resultado = alerta.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
