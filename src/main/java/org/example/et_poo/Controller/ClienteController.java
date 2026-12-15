package org.example.et_poo.Controller;

import org.example.et_poo.DAO.ClienteDAO;
import org.example.et_poo.Model.Cliente;

import java.util.List;

public class ClienteController {
    private final ClienteDAO clienteDAO;

    public ClienteController(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente registrarCliente(String rut, String nombreCompleto, String correo) {
        Cliente nuevoCliente = new Cliente(rut, nombreCompleto, correo);

        if (clienteDAO.buscarPorRut(nuevoCliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + nuevoCliente.getRut());
        }

        clienteDAO.guardar(nuevoCliente);
        return nuevoCliente;
    }

    public Cliente buscarClientePorRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar un RUT para buscar.");
        }
        return clienteDAO.buscarPorRut(rut.trim().toUpperCase());
    }

    public List<Cliente> listClientes() {
        return clienteDAO.listarTodos();
    }
}
