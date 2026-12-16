package org.example.et_poo.Controller;

import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.Model.*;

import java.sql.SQLException;
import java.util.List;

public class OrdenTrabajoController {
    private final OrdenTrabajoDAO ordenDAO;
    private final ClienteDAO clienteDAO;

    public OrdenTrabajoController(OrdenTrabajoDAO ordenDAO, ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public OrdenTrabajo crearOrdenTrabajo(String rutCliente, Dispositivo dispositivo) throws SQLException{
        if (dispositivo == null) {
            throw new IllegalArgumentException("Debe proporcionar un dispositivo válido.");
        }


        Cliente cliente = clienteDAO.buscarPorRut(rutCliente != null ? rutCliente.trim().toUpperCase() : "");
        if (cliente == null) {
            throw new IllegalArgumentException("No se encontró ningún cliente con el RUT ingresado.");
        }


        long equiposActivosCliente = ordenDAO.listarPorClientes(cliente.getRut()).stream().filter(orden -> !orden.estaFinalizada()).count();
        if (equiposActivosCliente >= 3) {
            throw new IllegalArgumentException("El cliente ya tiene el máximo permitido de 3 dispositivos en taller (R2).");
        }


        validarCapacidadTaller(dispositivo);


        OrdenTrabajo nuevaOrden = new OrdenTrabajo(cliente, dispositivo);


        if (ordenDAO.buscarPorCodigo(nuevaOrden.getCodigo()) != null) {
            throw new IllegalStateException("El código generado (" + nuevaOrden.getCodigo() + ") ya existe el sistema.");
        }


        ordenDAO.guardar(nuevaOrden);
        return nuevaOrden;
    }

    public void avanzarEstadoOrden(String codigoOrden) throws SQLException{
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);

        orden.avanzarEstado();
        ordenDAO.actualizar(orden);
    }

    public int obtenerPresupuesto(String codigoOrden) throws SQLException{
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);
        return orden.calcularCostoEstimado();
    }

    public OrdenTrabajo buscarPorCodigo(String codigoOrden) throws SQLException{
        if (codigoOrden == null || codigoOrden.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el código de la orden de trabajo.");
        }
        OrdenTrabajo orden = ordenDAO.buscarPorCodigo(codigoOrden.trim().toUpperCase());
        if (orden == null) {
            throw new IllegalArgumentException("No existe una orden de trabajo con el código: " + codigoOrden);
        }
        return orden;
    }

    public List<OrdenTrabajo> listarTodasLasOrdenes() throws SQLException{
        return ordenDAO.listarTodas();
    }

    public List<OrdenTrabajo> listarOrdenesEnTaller() throws SQLException{
        return ordenDAO.listarActivas();
    }

    public OrdenTrabajo actualizarDispositivoDeOrden(String codigoOrden, Dispositivo dispositivoActualizado) throws SQLException{
        if (dispositivoActualizado == null) {
            throw new IllegalArgumentException("Debe proporcionar los datos del dispositivo.");
        }

        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);

        if (orden.estaFinalizada()) {
            throw new IllegalStateException("No se puede modificar una orden que ya fue entregada.");
        }

        if (!orden.getDispositivo().getClass().equals(dispositivoActualizado.getClass())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de dispositivo de una orden ya generada.");
        }

        orden.setDispositivo(dispositivoActualizado);
        ordenDAO.actualizar(orden);
        return orden;
    }

    public void eliminarOrdenTrabajo(String codigoOrden) throws SQLException{
        OrdenTrabajo orden = buscarPorCodigo(codigoOrden);

        boolean eliminada = ordenDAO.eliminar(orden.getCodigo());
        if (!eliminada) {
            throw new IllegalStateException("No fue posible eliminar la orden " + orden.getCodigo());
        }
    }

    private void validarCapacidadTaller(Dispositivo nuevoDispositivo) throws SQLException{
        List<OrdenTrabajo> activas = ordenDAO.listarActivas();

        if (nuevoDispositivo instanceof Smartphone) {
            long smartphonesEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Smartphone).count();

            if (smartphonesEnTaller >= 12) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 12 smartphones (R3).");
            }
        } else if (nuevoDispositivo instanceof Notebook) {
            long notebooksEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Notebook).count();

            if (notebooksEnTaller >= 8) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 8 notebooks (R3).");
            }
        } else if (nuevoDispositivo instanceof Consola) {
            long consolasEnTaller = activas.stream().filter(o -> o.getDispositivo() instanceof Consola).count();

            if (consolasEnTaller >= 5) {
                throw new IllegalStateException("Capacidad máxima alcanzada en taller: 5 consolas (R3)");
            }
        }
    }
}
