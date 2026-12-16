package org.example.et_poo.Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.DaoImpl.ClienteDaoImpl;
import org.example.et_poo.DaoImpl.OrdenTrabajoDaoImpl;
import org.example.et_poo.Model.Cliente;
import org.example.et_poo.Model.OrdenTrabajo;

import java.sql.SQLException;
import java.util.List;

public class ClienteController {

    private final ClienteDAO clienteDAO;
    private final OrdenTrabajoDAO ordenTrabajoDAO;
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtCorreoCliente;

    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRutCliente;
    @FXML private TableColumn<Cliente, String> colNombreCliente;
    @FXML private TableColumn<Cliente, String> colCorreoCliente;

    // Constructor vacío obligatorio para que JavaFX (FXMLLoader) pueda cargar la vista
    public ClienteController() {
        this.clienteDAO = new ClienteDaoImpl();
        this.ordenTrabajoDAO = new OrdenTrabajoDaoImpl();
    }

    public ClienteController(ClienteDAO clienteDAO, OrdenTrabajoDAO ordenTrabajoDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenTrabajoDAO = ordenTrabajoDAO;
    }

    @FXML
    public void initialize() {
        // Configurar columnas de la tabla
        colRutCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getRut()));
        colNombreCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getNombreCompleto()));
        colCorreoCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCorreo()));

        tblClientes.setItems(listaClientes);

        // Al hacer clic en una fila, rellena los campos del formulario
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtRutCliente.setText(seleccionado.getRut());
                txtNombreCliente.setText(seleccionado.getNombreCompleto());
                txtCorreoCliente.setText(seleccionado.getCorreo());
            }
        });

        cargarClientes();
    }

    @FXML
    public void registrarCliente() {
        try {
            Cliente nuevoCliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtCorreoCliente.getText()
            );

            if (clienteDAO.buscarPorRut(nuevoCliente.getRut()) != null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Duplicado", "Ya existe un cliente con el RUT " + nuevoCliente.getRut());
                return;
            }

            clienteDAO.guardar(nuevoCliente);
            cargarClientes();
            limpiarCampos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente registrado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void buscarClientePorRut() {
        String rut = txtRutCliente.getText();
        if (rut == null || rut.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Debe ingresar un RUT para buscar.");
            return;
        }

        try {
            Cliente encontrado = clienteDAO.buscarPorRut(rut.trim().toUpperCase());
            if (encontrado == null) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados", "No se encontró un cliente con el RUT " + rut);
                return;
            }

            txtRutCliente.setText(encontrado.getRut());
            txtNombreCliente.setText(encontrado.getNombreCompleto());
            txtCorreoCliente.setText(encontrado.getCorreo());
            tblClientes.getSelectionModel().select(encontrado);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void actualizarCliente() {
        String rut = txtRutCliente.getText();
        if (rut == null || rut.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione o ingrese el RUT del cliente a actualizar.");
            return;
        }

        try {
            Cliente existente = clienteDAO.buscarPorRut(rut.trim().toUpperCase());
            if (existente == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrado", "No existe ningún cliente con el RUT " + rut);
                return;
            }

            existente.setNombreCompleto(txtNombreCliente.getText());
            existente.setCorreo(txtCorreoCliente.getText());

            if (clienteDAO.actualizar(existente)) {
                cargarClientes();
                limpiarCampos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente actualizado correctamente.");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No fue posible actualizar los datos del cliente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void eliminarCliente() {
        String rut = txtRutCliente.getText();
        if (rut == null || rut.trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione o ingrese el RUT del cliente a eliminar.");
            return;
        }

        try {
            Cliente existente = clienteDAO.buscarPorRut(rut.trim().toUpperCase());
            if (existente == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrado", "No existe un cliente con el RUT " + rut);
                return;
            }

            List<OrdenTrabajo> ordenesCliente = ordenTrabajoDAO.listarPorClientes(existente.getRut());
            if (ordenesCliente != null && !ordenesCliente.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "No permitido", "No se puede eliminar el cliente porque tiene órdenes de trabajo asociadas.");
                return;
            }

            if (clienteDAO.eliminar(existente.getRut())) {
                cargarClientes();
                limpiarCampos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Cliente eliminado correctamente.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    public void limpiarCampos() {
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtCorreoCliente.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(clienteDAO.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
