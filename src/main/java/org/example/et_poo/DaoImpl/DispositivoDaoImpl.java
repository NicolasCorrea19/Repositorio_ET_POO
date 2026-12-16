package org.example.et_poo.DaoImpl;

import org.example.et_poo.Dao.DispositivoDAO;
import org.example.et_poo.Model.Consola;
import org.example.et_poo.Model.Dispositivo;
import org.example.et_poo.Model.Notebook;
import org.example.et_poo.Model.Smartphone;
import org.example.et_poo.Util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DispositivoDaoImpl implements DispositivoDAO {
    @Override
    public void guardar(String codigoOrden, Dispositivo dispositivo) {
        String sql = """
            INSERT INTO DISPOSITIVOS (
                CODIGO_ORDEN, TIPO, MARCA, MODELO, ANIO_LANZAMIENTO, NIVEL_DANO, COSTO_ESTIMADO,
                SISTEMA_OPERATIVO, TAMANO_PANTALLA,
                RAM_GB, TIPO_ALMACENAMIENTO, INCLUYE_CARGADOR,
                GENERACION, CANTIDAD_CONTROLES
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoOrden.trim().toUpperCase());
            ps.setString(2, dispositivo.getTipo().toUpperCase());
            ps.setString(3, dispositivo.getMarca());
            ps.setString(4, dispositivo.getModelo());
            ps.setInt(5, dispositivo.getLanzamiento());
            ps.setString(6, dispositivo.getGravedad());
            ps.setInt(7, dispositivo.calcularCostoEstimado());

            cargarCamposPorTipo(ps, dispositivo, 8);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public Dispositivo buscarPorCodigoOrden(String codigoOrden) {
        String sql = "SELECT * FROM DISPOSITIVOS WHERE CODIGO_ORDEN = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoOrden.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearDispositivo(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dispositivo> listarTodos() {
        return consultarLista("SELECT * FROM DISPOSITIVOS ORDER BY CODIGO_ORDEN", null);
    }

    @Override
    public List<Dispositivo> listarPorTipo(String tipo) {
        return consultarLista(
                "SELECT * FROM DISPOSITIVOS WHERE TIPO = ? ORDER BY CODIGO_ORDEN",
                tipo.trim().toUpperCase()
        );
    }

    @Override
    public boolean actualizar(String codigoOrden, Dispositivo dispositivo) {
        String sql = """
            UPDATE DISPOSITIVOS SET
                TIPO = ?, MARCA = ?, MODELO = ?, ANIO_LANZAMIENTO = ?, NIVEL_DANO = ?, COSTO_ESTIMADO = ?,
                SISTEMA_OPERATIVO = ?, TAMANO_PANTALLA = ?,
                RAM_GB = ?, TIPO_ALMACENAMIENTO = ?, INCLUYE_CARGADOR = ?,
                GENERACION = ?, CANTIDAD_CONTROLES = ?
            WHERE CODIGO_ORDEN = ?
            """;

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dispositivo.getTipo().toUpperCase());
            ps.setString(2, dispositivo.getMarca());
            ps.setString(3, dispositivo.getModelo());
            ps.setInt(4, dispositivo.getLanzamiento());
            ps.setString(5, dispositivo.getGravedad());
            ps.setInt(6, dispositivo.calcularCostoEstimado());

            cargarCamposPorTipo(ps, dispositivo, 7);
            ps.setString(14, codigoOrden.trim().toUpperCase());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminarPorCodigoOrden(String codigoOrden) {
        String sql = "DELETE FROM DISPOSITIVOS WHERE CODIGO_ORDEN = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoOrden.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar dispositivo: " + e.getMessage(), e);
        }
    }

    // --- Helpers internos ---

    private List<Dispositivo> consultarLista(String sql, String param) {
        List<Dispositivo> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDispositivo(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar dispositivos: " + e.getMessage(), e);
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

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException {
        String tipo = rs.getString("TIPO");
        return switch (tipo) {
            case "SMARTPHONE" -> new Smartphone(
                    rs.getString("MARCA"),
                    rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"),
                    rs.getString("NIVEL_DANO"),
                    rs.getString("SISTEMA_OPERATIVO"),
                    rs.getDouble("TAMANO_PANTALLA")
            );
            case "NOTEBOOK" -> new Notebook(
                    rs.getString("MARCA"),
                    rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"),
                    rs.getString("NIVEL_DANO"),
                    rs.getInt("RAM_GB"),
                    rs.getString("TIPO_ALMACENAMIENTO"),
                    rs.getInt("INCLUYE_CARGADOR") == 1
            );
            case "CONSOLA" -> new Consola(
                    rs.getString("MARCA"),
                    rs.getString("MODELO"),
                    rs.getInt("ANIO_LANZAMIENTO"),
                    rs.getString("NIVEL_DANO"),
                    rs.getString("GENERACION"),
                    rs.getInt("CANTIDAD_CONTROLES")
            );
            default -> throw new SQLException("Tipo de dispositivo desconocido: " + tipo);
        };
    }
}

