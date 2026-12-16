package org.example.et_poo.DaoImpl;

import org.example.et_poo.Dao.OrdenTrabajoDAO;
import org.example.et_poo.Model.*;
import org.example.et_poo.Util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class OrdenTrabajoDaoImpl implements OrdenTrabajoDAO {

    private static final String SELECT_BASE = """
        SELECT o.*, c.NOMBRE_COMPLETO, c.CORREO
        FROM ORDENES_TRABAJO o
        JOIN CLIENTES c ON o.RUT_CLIENTE = c.RUT
        """;

    @Override
    public void guardar(OrdenTrabajo orden) {
        Dispositivo d = orden.getDispositivo();
        String sql = """
            INSERT INTO ORDENES_TRABAJO (
                CODIGO_OT, RUT_CLIENTE, FECHA_INGRESO, INDICE_ESTADO,
                TIPO_DISPOSITIVO, MARCA, MODELO, ANIO_LANZAMIENTO, NIVEL_DANO, COSTO_ESTIMADO,
                SISTEMA_OPERATIVO, TAMANO_PANTALLA,
                RAM_GB, TIPO_ALMACENAMIENTO, INCLUYE_CARGADOR,
                GENERACION, CANTIDAD_CONTROLES
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getCliente().getRut());
            ps.setDate(3, Date.valueOf(orden.getFechaIngreso()));
            ps.setInt(4, orden.getIndiceEstado());
            ps.setString(5, orden.getTipoDispositivo().toUpperCase());
            ps.setString(6, d.getMarca());
            ps.setString(7, d.getModelo());
            ps.setInt(8, d.getLanzamiento());
            ps.setString(9, d.getGravedad());
            ps.setInt(10, orden.calcularCostoEstimado());

            cargarCamposPorTipo(ps, d, 11);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar orden: " + e.getMessage(), e);
        }
    }

    @Override
    public OrdenTrabajo buscarPorCodigo(String codigo) {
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
    public List<OrdenTrabajo> listarTodas() {
        return consultarLista(SELECT_BASE + " ORDER BY o.CODIGO_OT", null);
    }

    @Override
    public List<OrdenTrabajo> listarActivas() {
        int estadoFinal = OrdenTrabajo.ESTADOS_VALIDOS.length - 1;
        return consultarLista(SELECT_BASE + " WHERE o.INDICE_ESTADO < " + estadoFinal + " ORDER BY o.CODIGO_OT", null);
    }

    @Override
    public List<OrdenTrabajo> listarPorClientes(String rutCliente) {
        return consultarLista(SELECT_BASE + " WHERE o.RUT_CLIENTE = ? ORDER BY o.CODIGO_OT", rutCliente.trim().toUpperCase());
    }

    @Override
    public void actualizar(OrdenTrabajo orden) {
        String sql = "UPDATE ORDENES_TRABAJO SET INDICE_ESTADO = ? WHERE CODIGO_OT = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orden.getIndiceEstado());
            ps.setString(2, orden.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar orden: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM ORDENES_TRABAJO WHERE CODIGO_OT = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar orden: " + e.getMessage(), e);
        }
    }
    private List<OrdenTrabajo> consultarLista(String sql, String param) {
        List<OrdenTrabajo> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearOrden(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar órdenes: " + e.getMessage(), e);
        }
    }

    private void cargarCamposPorTipo(PreparedStatement ps, Dispositivo d, int i) throws SQLException {
        ps.setNull(i, Types.VARCHAR);
        ps.setNull(i + 1, Types.DOUBLE);
        ps.setNull(i + 2, Types.INTEGER);
        ps.setNull(i + 3, Types.VARCHAR);
        ps.setNull(i + 4, Types.INTEGER);
        ps.setNull(i + 5, Types.VARCHAR);
        ps.setNull(i + 6, Types.INTEGER);

        if (d instanceof Smartphone s) {
            ps.setString(i, s.getSistemaOperativo());
            ps.setDouble(i + 1, s.getPantallaPulgadas());
        } else if (d instanceof Notebook n) {
            ps.setInt(i + 2, n.getRamGb());
            ps.setString(i + 3, n.getTipoAlmacenamiento());
            ps.setInt(i + 4, n.isIncluyeCargador() ? 1 : 0);
        } else if (d instanceof Consola c) {
            ps.setString(i + 5, c.getGeneracion());
            ps.setInt(i + 6, c.getCantidadControles());
        }
    }

    private OrdenTrabajo mapearOrden(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("RUT_CLIENTE"),
                rs.getString("NOMBRE_COMPLETO"),
                rs.getString("CORREO")
        );

        String tipo = rs.getString("TIPO_DISPOSITIVO");
        Dispositivo d = switch (tipo) {
            case "SMARTPHONE" -> new Smartphone(
                    rs.getString("MARCA"), rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"), rs.getString("NIVEL_DANO"),
                    rs.getString("SISTEMA_OPERATIVO"), rs.getDouble("TAMANO_PANTALLA")
            );
            case "NOTEBOOK" -> new Notebook(
                    rs.getString("MARCA"), rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"), rs.getString("NIVEL_DANO"),
                    rs.getInt("RAM_GB"), rs.getString("TIPO_ALMACENAMIENTO"),
                    rs.getInt("INCLUYE_CARGADOR") == 1
            );
            case "CONSOLA" -> new Consola(
                    rs.getString("MARCA"), rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"), rs.getString("NIVEL_DANO"),
                    rs.getString("GENERACION"), rs.getInt("CANTIDAD_CONTROLES")
            );
            default -> throw new SQLException("Tipo desconocido: " + tipo);
        };

        return new OrdenTrabajo(
                rs.getString("CODIGO_OT"),
                cliente,
                d,
                rs.getDate("FECHA_INGRESO").toLocalDate(),
                rs.getInt("INDICE_ESTADO")
        );
    }
}
