package org.example.et_poo.Controller;

import org.example.et_poo.Dao.DispositivoDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.Model.Dispositivo;
import org.example.et_poo.Model.OrdenTrabajo;

import java.sql.SQLException;
import java.util.List;


public class DispositivoController {
    private final DispositivoDAO dispositivoDAO;
    private final OrdenTrabajoDAO ordenTrabajoDAO;

    public DispositivoController(DispositivoDAO dispositivoDAO, OrdenTrabajoDAO ordenTrabajoDAO) {
        this.dispositivoDAO = dispositivoDAO;
        this.ordenTrabajoDAO = ordenTrabajoDAO;
    }

    public void registrarDispositivo(String codigoOrden, Dispositivo dispositivo) {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el código de la orden de trabajo.");
        }
        if (dispositivo == null) {
            throw new IllegalArgumentException("Debe proporcionar un dispositivo válido.");
        }
        dispositivoDAO.guardar(codigoOrden.trim().toUpperCase(), dispositivo);
    }

    public Dispositivo buscarPorCodigoOrden(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el código de la orden.");
        }
        Dispositivo dispositivo = dispositivoDAO.buscarPorCodigoOrden(codigoOrden.trim().toUpperCase());
        if (dispositivo == null) {
            throw new IllegalArgumentException("No se encontró ningún dispositivo asociado a la orden: " + codigoOrden);
        }
        return dispositivo;
    }

    public List<Dispositivo> listarTodos() {
        return dispositivoDAO.listarTodos();
    }

    public List<Dispositivo> listarPorTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el tipo (Smartphone, Notebook o Consola).");
        }
        return dispositivoDAO.listarPorTipo(tipo.trim());
    }

    public Dispositivo actualizarDispositivo(String codigoOrden, Dispositivo dispositivoActualizado) {
        if (dispositivoActualizado == null) {
            throw new IllegalArgumentException("Debe proporcionar los datos del dispositivo.");
        }
        Dispositivo existente = buscarPorCodigoOrden(codigoOrden);

        if (!existente.getClass().equals(dispositivoActualizado.getClass())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de dispositivo ya registrado.");
        }

        boolean actualizado = dispositivoDAO.actualizar(codigoOrden.trim().toUpperCase(), dispositivoActualizado);
        if (!actualizado) {
            throw new IllegalStateException("No fue posible actualizar el dispositivo.");
        }
        return dispositivoActualizado;
    }

    public void eliminarDispositivo(String codigoOrden) throws SQLException {
        String codigoLimpio = codigoOrden != null ? codigoOrden.trim().toUpperCase() : "";
        buscarPorCodigoOrden(codigoLimpio);

        if (ordenTrabajoDAO != null) {
            OrdenTrabajo orden = ordenTrabajoDAO.buscarPorCodigo(codigoLimpio);
            if (orden != null && !orden.estaFinalizada()) {
                throw new IllegalStateException("No se puede eliminar el dispositivo mientras su orden de trabajo esté activa.");
            }
        }

        boolean eliminado = dispositivoDAO.eliminarPorCodigoOrden(codigoLimpio);
        if (!eliminado) {
            throw new IllegalStateException("No fue posible eliminar el dispositivo.");
        }
    }
}
