package org.example.et_poo.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String url = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String user = "SYSTEM";
    private static final String pass = "2108";
    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(url, user, pass);
    }
}
