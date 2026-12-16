package org.example.et_poo.Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.DaoImpl.ClienteDaoImpl;
import org.example.et_poo.DaoImpl.OrdenTrabajoDaoImpl;
import org.example.et_poo.Model.*;

import java.sql.SQLException;
import java.util.List;

public class OrdenTrabajoController {

    private final OrdenTrabajoDAO ordenDAO;
    private final ClienteDAO clienteDAO;
    private final ObservableList<OrdenTrabajo> listaOrdenes = FXCollections.observableArrayList();

    // Formulario nueva orden
    @FXML private TextField txtRutOrden;
    @FXML private ComboBox<String> cbTipoDispositivo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtLanzamiento;
    @FXML private ComboBox<String> cbGravedad;

    @FXML private VBox paneSmartphone;
    @FXML private TextField txtSistemaOperativo;
    @FXML private TextField txtPantallaPulgadas;

    @FXML private VBox paneNotebook;
    @FXML private TextField txtRamGb;
    @FXML private TextField txtTipoAlmacenamiento;
    @FXML private CheckBox chkIncluyeCargador;

    @FXML private VBox paneConsola;
    @FXML private TextField txtGeneracion;
    @FXML private TextField txtCantidadControles;

    @FXML private Label lblMensajeOrden;

    // Filtros y tabla de seguimiento
    @FXML private TextField txtBuscarCodigoOrden;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private CheckBox chkSoloActivas;

    @FXML private TableView<OrdenTrabajo> tblOrdenes;
    @FXML private TableColumn<OrdenTrabajo, String> colCodigoOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colFechaOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colClienteOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colTipoDispositivo;
    @FXML private TableColumn<OrdenTrabajo, String> colEquipoOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colEstadoOrden;
    @FXML private TableColumn<OrdenTrabajo, String> colCostoEstimado;

    public OrdenTrabajoController() {
        this.ordenDAO = new OrdenTrabajoDaoImpl();
        this.clienteDAO = new ClienteDaoImpl();
    }

    public OrdenTrabajoController(OrdenTrabajoDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    @FXML
    public void initialize() {
        // Configurar paneles de dispositivo
        actualizarPanelesEspecificos(null);
        cbTipoDispositivo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarPanelesEspecificos(nuevoTipo));

        // Configurar columnas de la tabla
        colCodigoOrden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colFechaOrden.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getFechaIngreso())));
        colClienteOrden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombreCompleto()));
        colTipoDispositivo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDispositivo().getClass().getSimpleName()));
        colEquipoOrden.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDispositivo().getMarca() + " " + d.getValue().getDispositivo().getModelo()));
        colEstadoOrden.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colCostoEstimado.setCellValueFactory(d -> new SimpleStringProperty("$" + d.getValue().calcularCostoEstimado()));

        tblOrdenes.setItems(listaOrdenes);
        cbFiltroTipo.setValue("Todos");

        refrescarOrdenes();
    }

    private void actualizarPanelesEspecificos(String tipo) {
        paneSmartphone.setDisable(!"Smartphone".equalsIgnoreCase(tipo));
        paneNotebook.setDisable(!"Notebook".equalsIgnoreCase(tipo));
        paneConsola.setDisable(!"Consola".equalsIgnoreCase(tipo));
    }

    // ==================== EVENTOS DEL FORMULARIO ====================

    @FXML
    public void crearOrden() {
        try {
            String rut = txtRutOrden.getText();
            String tipo = cbTipoDispositivo.getValue();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            String gravedad = cbGravedad.getValue();

            if (tipo == null || gravedad == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Seleccione el tipo de dispositivo y la gravedad del daño.");
                return;
            }

            int anioLanzamiento = Integer.parseInt(txtLanzamiento.getText().trim());
            Dispositivo dispositivo = construirDispositivo(tipo, marca, modelo, anioLanzamiento, gravedad);

            OrdenTrabajo nuevaOrden = crearOrdenTrabajo(rut, dispositivo);

            lblMensajeOrden.setText("Orden creada: " + nuevaOrden.getCodigo());
            limpiarFormulario();
            refrescarOrdenes();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden creada",
                    "Se registró la orden " + nuevaOrden.getCodigo() + " con costo estimado $" + nuevaOrden.calcularCostoEstimado());

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico inválido",
                    "Revise que Año, Pantalla, RAM o Cantidad de controles sean números válidos.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private Dispositivo construirDispositivo(String tipo, String marca, String modelo, int anio, String gravedad) {
        return switch (tipo.toUpperCase()) {
            case "SMARTPHONE" -> new Smartphone(
                    marca, modelo, anio, gravedad,
                    txtSistemaOperativo.getText(),
                    Double.parseDouble(txtPantallaPulgadas.getText().trim()));
            case "NOTEBOOK" -> new Notebook(
                    marca, modelo, anio, gravedad,
                    Integer.parseInt(txtRamGb.getText().trim()),
                    txtTipoAlmacenamiento.getText(),
                    chkIncluyeCargador.isSelected());
            case "CONSOLA" -> new Consola(
                    marca, modelo, anio, gravedad,
                    txtGeneracion.getText(),
                    Integer.parseInt(txtCantidadControles.getText().trim()));
            default -> throw new IllegalArgumentException("Tipo de dispositivo no soportado: " + tipo);
        };
    }

    @FXML
    public void limpiarFormulario() {
        txtRutOrden.clear();
        cbTipoDispositivo.getSelectionModel().clearSelection();
        txtMarca.clear();
        txtModelo.clear();
        txtLanzamiento.clear();
        cbGravedad.getSelectionModel().clearSelection();

        txtSistemaOperativo.clear();
        txtPantallaPulgadas.clear();

        txtRamGb.clear();
        txtTipoAlmacenamiento.clear();
        chkIncluyeCargador.setSelected(false);

        txtGeneracion.clear();
        txtCantidadControles.clear();

        actualizarPanelesEspecificos(null);
    }

    // ==================== EVENTOS DE LA TABLA ====================

    @FXML
    public void buscarOrden() {
        try {
            OrdenTrabajo orden = buscarPorCodigo(txtBuscarCodigoOrden.getText());
            listaOrdenes.setAll(orden);
            tblOrdenes.getSelectionModel().select(orden);
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Búsqueda", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void filtrarOrdenes() {
        try {
            List<OrdenTrabajo> base = chkSoloActivas.isSelected() ? listarOrdenesEnTaller() : listarTodasLasOrdenes();
            String tipoFiltro = cbFiltroTipo.getValue();

            if (tipoFiltro != null && !"Todos".equalsIgnoreCase(tipoFiltro)) {
                base = base.stream()
                        .filter(o -> o.getDispositivo().getClass().getSimpleName().equalsIgnoreCase(tipoFiltro))
                        .toList();
            }

            listaOrdenes.setAll(base);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al filtrar órdenes", e.getMessage());
        }
    }

    @FXML
    public void refrescarOrdenes() {
        txtBuscarCodigoOrden.clear();
        filtrarOrdenes();
    }

    @FXML
    public void avanzarEstado() {
        OrdenTrabajo seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección", "Seleccione una orden de la tabla.");
            return;
        }

        try {
            avanzarEstadoOrden(seleccionada.getCodigo());
            refrescarOrdenes();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado", "La orden " + seleccionada.getCodigo() + " avanzó de estado.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void verPresupuesto() {
        OrdenTrabajo seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección", "Seleccione una orden de la tabla.");
            return;
        }

        try {
            int costo = obtenerPresupuesto(seleccionada.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Presupuesto",
                    "Orden: " + seleccionada.getCodigo() + "\nCosto estimado: $" + costo);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void eliminarOrden() {
        OrdenTrabajo seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección", "Seleccione una orden de la tabla.");
            return;
        }

        try {
            eliminarOrdenTrabajo(seleccionada.getCodigo());
            refrescarOrdenes();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Orden " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // ==================== LÓGICA DE NEGOCIO ====================

    public OrdenTrabajo crearOrdenTrabajo(String rutCliente, Dispositivo dispositivo) throws SQLException {
        if (dispositivo == null) {
            throw new IllegalArgumentException("Debe proporcionar un dispositivo válido.");
        }

        Cliente cliente = clienteDAO.buscarPorRut(rutCliente != null ? rutCliente.trim().toUpperCase() : "");
        if (cliente == null) {
            throw new IllegalArgumentException("No se encontró ningún cliente con el RUT ingresado.");
        }

        long equiposActivosCliente = ordenDAO.listarPorClientes(cliente.getRut()).stream()
                .filter(orden -> !orden.estaFinalizada())
                .count();
        if (equiposActivosCliente >= 3) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo permitido de 3 dispositivos en taller (R2).");
        }

        validarCapacidadTaller(dispositivo);

        OrdenTrabajo nuevaOrden = new OrdenTrabajo(cliente, dispositivo);

        if (ordenDAO.buscarPorCodigo(nuevaOrden.getCodigo()) != null) {
            throw new IllegalStateException("El código generado (" + nuevaOrden.getCodigo() + ") ya existe en el sistema.");
        }

        ordenDAO.guardar(nuevaOrden);
        return nuevaOrden;
    }

    public void avanzarEstadoOrden(String codigoOrden) throws SQLException {
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);
        orden.avanzarEstado();
        ordenDAO.actualizar(orden);
    }

    public int obtenerPresupuesto(String codigoOrden) throws SQLException {
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);
        return orden.calcularCostoEstimado();
    }

    public OrdenTrabajo buscarPorCodigo(String codigoOrden) throws SQLException {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el código de la orden de trabajo.");
        }
        OrdenTrabajo orden = ordenDAO.buscarPorCodigo(codigoOrden.trim().toUpperCase());
        if (orden == null) {
            throw new IllegalArgumentException("No existe una orden de trabajo con el código: " + codigoOrden);
        }
        return orden;
    }

    public List<OrdenTrabajo> listarTodasLasOrdenes() throws SQLException {
        return ordenDAO.listarTodas();
    }

    public List<OrdenTrabajo> listarOrdenesEnTaller() throws SQLException {
        return ordenDAO.listarActivas();
    }

    public void eliminarOrdenTrabajo(String codigoOrden) throws SQLException {
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);
        boolean eliminada = ordenDAO.eliminar(orden.getCodigo());
        if (!eliminada) {
            throw new IllegalStateException("No fue posible eliminar la orden " + orden.getCodigo());
        }
    }

    private void validarCapacidadTaller(Dispositivo nuevoDispositivo) throws SQLException {
        List<OrdenTrabajo> activas = ordenDAO.listarActivas();

        if (nuevoDispositivo instanceof Smartphone) {
            long smartphonesEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Smartphone).count();
            if (smartphonesEnTaller >= 12) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 12 smartphones (R3).");
            }
        } else if (nuevoDispositivo instanceof Notebook) {
            long notebooksEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Notebook).count();
            if (notebooksEnTaller >= 8) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 8 notebooks (R3).");
            }
        } else if (nuevoDispositivo instanceof Consola) {
            long consolasEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Consola).count();
            if (consolasEnTaller >= 5) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 5 consolas (R3).");
            }
        }
    }
}