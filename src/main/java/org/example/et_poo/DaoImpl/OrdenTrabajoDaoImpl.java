package org.example.et_poo.DaoImpl;

import org.example.et_poo.Dao.DispositivoDAO;
import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.Model.*;
import org.example.et_poo.Util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrdenTrabajoDaoImpl implements OrdenTrabajoDAO {
    private final DispositivoDAO dispositivoDAO = new DispositivoDaoImpl();

    private static final String SELECT_BASE = """
        SELECT o.CODIGO_OT, o.RUT_CLIENTE, o.FECHA_INGRESO, o.INDICE_ESTADO,
               c.NOMBRE_COMPLETO, c.CORREO
        FROM ORDENES_TRABAJO o
        JOIN CLIENTES c ON o.RUT_CLIENTE = c.RUT
        """;

    @Override
    public void guardar(OrdenTrabajo orden) throws SQLException{
        String sql = """
            INSERT INTO ORDENES_TRABAJO (CODIGO_OT, RUT_CLIENTE, FECHA_INGRESO, INDICE_ESTADO)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getCliente().getRut());
            ps.setDate(3, Date.valueOf(orden.getFechaIngreso()));
            ps.setInt(4, orden.getIndiceEstado());
            ps.executeUpdate();

            // Primero se guarda la orden (padre) y luego el dispositivo (hijo)
            dispositivoDAO.guardar(orden.getCodigo(), orden.getDispositivo());
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar orden de trabajo: " + e.getMessage(), e);
        }
    }

    @Override
    public OrdenTrabajo buscarPorCodigo(String codigo) throws SQLException{
        String sql = SELECT_BASE + " WHERE o.CODIGO_OT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearOrden(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar orden: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrdenTrabajo> listarTodas() throws SQLException {
        return consultarLista(SELECT_BASE + " ORDER BY o.CODIGO_OT", null);
    }

    @Override
    public List<OrdenTrabajo> listarActivas() throws SQLException{
        int estadoFinal = OrdenTrabajo.ESTADOS_VALIDOS.length - 1;
        return consultarLista(
                SELECT_BASE + " WHERE o.INDICE_ESTADO < " + estadoFinal + " ORDER BY o.CODIGO_OT",
                null
        );
    }

    @Override
    public List<OrdenTrabajo> listarPorClientes(String rutCliente) throws SQLException{
        return consultarLista(
                SELECT_BASE + " WHERE o.RUT_CLIENTE = ? ORDER BY o.CODIGO_OT",
                rutCliente.trim().toUpperCase()
        );
    }

    @Override
    public void actualizar(OrdenTrabajo orden) throws SQLException{
        String sql = "UPDATE ORDENES_TRABAJO SET INDICE_ESTADO = ? WHERE CODIGO_OT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orden.getIndiceEstado());
            ps.setString(2, orden.getCodigo());
            ps.executeUpdate();

            // También actualiza el dispositivo si se modificó algo en él
            dispositivoDAO.actualizar(orden.getCodigo(), orden.getDispositivo());
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar orden: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo){
        // Gracias a ON DELETE CASCADE en Oracle, al borrar la orden se borra su dispositivo
        String sql = "DELETE FROM ORDENES_TRABAJO WHERE CODIGO_OT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar orden: " + e.getMessage(), e);
        }
    }

    // --- Helpers internos ---

    private List<OrdenTrabajo> consultarLista(String sql, String param){
        List<OrdenTrabajo> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearOrden(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar órdenes: " + e.getMessage(), e);
        }
    }

    private OrdenTrabajo mapearOrden(ResultSet rs) throws SQLException {
        String codigo = rs.getString("CODIGO_OT");

        Cliente cliente = new Cliente(
                rs.getString("RUT_CLIENTE"),
                rs.getString("NOMBRE_COMPLETO"),
                rs.getString("CORREO")
        );

        Dispositivo dispositivo = dispositivoDAO.buscarPorCodigoOrden(codigo);

        return new OrdenTrabajo(
                codigo,
                cliente,
                dispositivo,
                rs.getDate("FECHA_INGRESO").toLocalDate(),
                rs.getInt("INDICE_ESTADO")
        );
    }
    public void sincronizarContadores() {
        String sql = "SELECT CODIGO_OT FROM ORDENES_TRABAJO";
        int maxSm = 0;
        int maxNb = 0;
        int maxCon = 0;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("CODIGO_OT"); // Ej: SM-0004, CON-012
                String[] partes = codigo.split("-");
                if (partes.length == 2) {
                    int numero = Integer.parseInt(partes[1]);
                    switch (partes[0]) {
                        case "SM"  -> maxSm = Math.max(maxSm, numero);
                        case "NB"  -> maxNb = Math.max(maxNb, numero);
                        case "CON" -> maxCon = Math.max(maxCon, numero);
                    }
                }
            }

            OrdenTrabajo.inicializarContadores(maxSm, maxNb, maxCon);
        } catch (SQLException e) {
            throw new RuntimeException("Error al sincronizar contadores de OT: " + e.getMessage(), e);
        }
    }
}

