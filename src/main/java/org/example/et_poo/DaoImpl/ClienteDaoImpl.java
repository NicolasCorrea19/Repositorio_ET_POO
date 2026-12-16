package org.example.et_poo.DaoImpl;

import org.example.et_poo.Dao.ClienteDAO;
import org.example.et_poo.Model.Cliente;
import org.example.et_poo.Util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ClienteDaoImpl implements ClienteDAO {
    @Override
    public void guardar(Cliente cliente){
        String sql = "INSERT INTO CLIENTE (RUT, NOMBRE_COMPLETO, CORREO) VALUES (?, ?, ?)";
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
}
