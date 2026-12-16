package org.example.et_poo.Controller;

import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.Model.Cliente;
import org.example.et_poo.Model.OrdenTrabajo;

import java.sql.SQLException;
import java.util.List;

public class ClienteController {
    private final ClienteDAO clienteDAO ;
    private final OrdenTrabajoDAO ordenTrabajoDAO;


    public ClienteController(ClienteDAO clienteDAO, OrdenTrabajoDAO ordenTrabajoDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenTrabajoDAO = ordenTrabajoDAO;
    }


    public Cliente registrarCliente(String rut, String nombreCompleto, String correo) throws SQLException {
        Cliente nuevoCliente = new Cliente(rut, nombreCompleto, correo);

        if (clienteDAO.buscarPorRut(nuevoCliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + nuevoCliente.getRut());
        }

        clienteDAO.guardar(nuevoCliente);
        return nuevoCliente;
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException{
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un RUT para buscar.");
        }
        return clienteDAO.buscarPorRut(rut.trim().toUpperCase());
    }

    public List<Cliente> listClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }
    public Cliente actualizarCliente(String rut, String nuevoNombre, String nuevoCorreo) throws SQLException{
        Cliente existente = buscarClientePorRut(rut);
        if (existente == null) {
            throw new IllegalArgumentException("No se encontró ningún cliente con el RUT: " + rut);
        }

        existente.setNombreCompleto(nuevoNombre);
        existente.setCorreo(nuevoCorreo);

        boolean actualizado = clienteDAO.actualizar(existente);
        if (!actualizado) {
            throw new IllegalStateException("No fue posible actualizar los datos del cliente en la base de datos.");
        }
        return existente;
    }
    public void eliminarCliente(String rut) throws SQLException{
        Cliente existente = buscarClientePorRut(rut);
        if (existente == null) {
            throw new IllegalArgumentException("No existe un cliente con el RUT: " + rut);
        }

        if (ordenTrabajoDAO != null) {
            List<OrdenTrabajo> ordenesCliente = ordenTrabajoDAO.listarPorClientes(existente.getRut());
            if (ordenesCliente != null && !ordenesCliente.isEmpty()) {
                throw new IllegalStateException("No se puede eliminar el cliente porque tiene órdenes de trabajo asociadas.");
            }
        }
        boolean eliminado = clienteDAO.eliminar(existente.getRut());
        if (!eliminado) {
            throw new IllegalStateException("No fue posible eliminar el cliente.");
        }
    }
}
