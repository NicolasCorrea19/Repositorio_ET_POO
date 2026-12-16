package org.example.et_poo.DaoImpl;

import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Model.Cliente;
import org.example.et_poo.Util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDaoImpl implements ClienteDAO {
    @Override
    public void guardar(Cliente cliente) throws SQLException{
        String sql = "INSERT INTO CLIENTES (RUT, NOMBRE_COMPLETO, CORREO) VALUES (?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT RUT, NOMBRE_COMPLETO, CORREO FROM CLIENTES WHERE RUT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("RUT"),
                            rs.getString("NOMBRE_COMPLETO"),
                            rs.getString("CORREO")
                    );
                }
            }
        }
        return null;
    }
    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT RUT, NOMBRE_COMPLETO, CORREO FROM CLIENTES ORDER BY NOMBRE_COMPLETO";
        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_COMPLETO"),
                        rs.getString("CORREO")
                ));
            }
        }
        return lista;
    }
    @Override
    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE CLIENTES SET NOMBRE_COMPLETO = ?, CORREO = ? WHERE RUT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNombreCompleto());
            ps.setString(2, c.getCorreo());
            ps.setString(3, c.getRut());
            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM CLIENTES WHERE RUT = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());

            return ps.executeUpdate() > 0;
        }
    }
}
