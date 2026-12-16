package org.example.et_poo.Dao;

import org.example.et_poo.Model.OrdenTrabajo;

import java.sql.SQLException;
import java.util.List;

public interface OrdenTrabajoDAO {
    void guardar(OrdenTrabajo orden) throws SQLException;
    OrdenTrabajo buscarPorCodigo(String codigo) throws SQLException;
    List<OrdenTrabajo> listarTodas() throws SQLException;
    List<OrdenTrabajo> listarActivas() throws  SQLException;
    List<OrdenTrabajo> listarPorClientes(String rutCliente) throws SQLException;
    void actualizar(OrdenTrabajo orden) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
}
