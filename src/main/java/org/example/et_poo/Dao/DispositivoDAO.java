package org.example.et_poo.Dao;

import org.example.et_poo.Model.Dispositivo;
import java.util.List;

public interface DispositivoDAO {
    void guardar(String codigoOrden, Dispositivo dispositivo);
    Dispositivo buscarPorCodigoOrden(String codigoOrden);
    List<Dispositivo> listarTodos();
    List<Dispositivo> listarPorTipo(String tipo);

    boolean actualizar(String codigoOrden, Dispositivo dispositivo);
    boolean eliminarPorCodigoOrden(String codigoOrden);
}
