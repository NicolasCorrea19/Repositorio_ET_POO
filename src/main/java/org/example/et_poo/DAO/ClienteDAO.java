package org.example.et_poo.DAO;

import org.example.et_poo.Model.Cliente;
import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente cliente);
    Cliente buscarPorRut(String rut);
    List<Cliente> listarTodos();
}
