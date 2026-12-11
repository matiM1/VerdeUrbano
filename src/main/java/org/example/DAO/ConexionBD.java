package org.example.DAO;

import org.example.Modelo.ErrorBaseDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/verdeurbano";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionBD() {
    }
    public static Connection getConexion() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("no se pudo conectar",e);
        }
    }
    public static void cerrar(Connection cone) {
        if (cone != null) {
            try {
                cone.close();
            } catch (SQLException e) {
            }
        }
    }

    public static void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
            }
        }
    }
}
