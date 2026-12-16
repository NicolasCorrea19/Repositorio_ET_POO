package org.example.et_poo.Repository;

import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Dao.DispositivoDAO;
import org.example.et_poo.DaoImpl.ClienteDaoImpl;
import org.example.et_poo.DaoImpl.DispositivoDaoImpl;
import org.example.et_poo.DaoImpl.OrdenTrabajoDaoImpl;
import org.example.et_poo.Model.Cliente;
import org.example.et_poo.Model.Dispositivo;
import org.example.et_poo.Model.OrdenTrabajo;

import java.sql.SQLException;
import java.util.List;

public class TallerRepository {
    private static final int MAX_POR_CLIENTE = 3;
    private static final int MAX_SMARTPHONES = 12;
    private static final int MAX_NOTEBOOKS = 8;
    private static final int MAX_CONSOLAS = 5;

    private final ClienteDAO clienteDAO;
    private final OrdenTrabajoDaoImpl ordenDAO;
    private final DispositivoDAO dispositivoDAO;

    public TallerRepository() {
        this.clienteDAO = new ClienteDaoImpl();
        this.ordenDAO = new OrdenTrabajoDaoImpl();
        this.dispositivoDAO = new DispositivoDaoImpl();
        this.ordenDAO.sincronizarContadores(); // Evita códigos OT repetidos al reiniciar
    }

    // ==================== CLIENTES ====================

    public void registrarCliente(Cliente cliente) throws SQLException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalStateException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }
        clienteDAO.guardar(cliente);
    }

    public Cliente buscarCliente(String rut) throws SQLException {
        return clienteDAO.buscarPorRut(rut);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public boolean actualizarCliente(Cliente cliente) throws SQLException {
        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminarCliente(String rut) throws SQLException {
        if (!ordenDAO.listarPorClientes(rut).isEmpty()) {
            throw new IllegalStateException("No se puede eliminar un cliente que tiene órdenes asociadas.");
        }
        return clienteDAO.eliminar(rut);
    }

    // ==================== ÓRDENES DE TRABAJO ====================

    public OrdenTrabajo registrarOrden(Cliente cliente, Dispositivo dispositivo) throws SQLException {
        // 1. Asegurar que el cliente exista en la BD
        if (clienteDAO.buscarPorRut(cliente.getRut()) == null) {
            clienteDAO.guardar(cliente);
        }

        // 2. Validar R2: Máximo 3 dispositivos activos en taller por cliente
        long activasCliente = ordenDAO.listarPorClientes(cliente.getRut()).stream()
                .filter(o -> !o.estaFinalizada())
                .count();
        if (activasCliente >= MAX_POR_CLIENTE) {
            throw new IllegalStateException("R2: El cliente ya tiene " + MAX_POR_CLIENTE + " dispositivos en taller.");
        }

        // 3. Validar R3: Capacidad máxima en taller por tipo de dispositivo
        String tipo = dispositivo.getTipo().toUpperCase();
        int limite = switch (tipo) {
            case "SMARTPHONE" -> MAX_SMARTPHONES;
            case "NOTEBOOK"   -> MAX_NOTEBOOKS;
            case "CONSOLA"    -> MAX_CONSOLAS;
            default -> throw new IllegalArgumentException("Tipo de dispositivo no soportado: " + tipo);
        };

        long activasPorTipo = ordenDAO.listarActivas().stream()
                .filter(o -> o.getTipoDispositivo().equalsIgnoreCase(tipo))
                .count();
        if (activasPorTipo >= limite) {
            throw new IllegalStateException("R3: Capacidad máxima alcanzada para " + tipo + " (" + limite + ").");
        }

        // 4. Crear y guardar la orden (junto a su dispositivo)
        OrdenTrabajo nuevaOrden = new OrdenTrabajo(cliente, dispositivo);
        ordenDAO.guardar(nuevaOrden);
        return nuevaOrden;
    }

    public void avanzarEstadoOrden(String codigoOt) throws SQLException{
        OrdenTrabajo orden = ordenDAO.buscarPorCodigo(codigoOt);
        if (orden == null) {
            throw new IllegalArgumentException("No existe la orden con código " + codigoOt);
        }
        orden.avanzarEstado();
        ordenDAO.actualizar(orden);
    }

    public OrdenTrabajo buscarOrden(String codigoOt) throws SQLException{
        return ordenDAO.buscarPorCodigo(codigoOt);
    }

    public List<OrdenTrabajo> listarTodasLasOrdenes() throws SQLException{
        return ordenDAO.listarTodas();
    }

    public List<OrdenTrabajo> listarOrdenesActivas() throws SQLException{
        return ordenDAO.listarActivas();
    }

    public List<OrdenTrabajo> listarOrdenesPorCliente(String rut) throws SQLException{
        return ordenDAO.listarPorClientes(rut);
    }

    public boolean eliminarOrden(String codigoOt) {
        return ordenDAO.eliminar(codigoOt);
    }

    // ==================== DISPOSITIVOS ====================

    public List<Dispositivo> listarDispositivosPorTipo(String tipo) {
        return dispositivoDAO.listarPorTipo(tipo);
    }
}

