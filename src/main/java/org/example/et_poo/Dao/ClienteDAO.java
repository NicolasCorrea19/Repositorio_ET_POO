package org.example.et_poo.Dao;

import org.example.et_poo.Model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente cliente) throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(String rut) throws SQLException;
}
