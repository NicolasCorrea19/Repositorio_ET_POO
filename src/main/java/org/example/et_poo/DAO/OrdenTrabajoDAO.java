package org.example.et_poo.DAO;

import org.example.et_poo.Model.OrdenTrabajo;

import java.util.List;

public interface OrdenTrabajoDAO {
    void guardar(OrdenTrabajo orden);
    OrdenTrabajo buscarPorCodigo(String codigo);
    List<OrdenTrabajo> listarTodas();
    List<OrdenTrabajo> listarActivas();
    List<OrdenTrabajo> listarPorClientes(String rutCliente);
    void actualizar(OrdenTrabajo orden);
}
