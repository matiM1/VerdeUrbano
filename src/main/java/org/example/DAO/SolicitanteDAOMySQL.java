package org.example.DAO;

import org.example.Modelo.ErrorBaseDatosException;
import org.example.Modelo.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteDAOMySQL implements SolicitanteDAO {

    @Override
    public List<Solicitante> listar() {
        String sql = "SELECT Codigo, nombre, correo FROM Solicitante ORDER BY Codigo";
        List<Solicitante> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement pstm = con.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                lista.add(new Solicitante(rs.getString("Codigo"), rs.getString("nombre"), rs.getString("correo")));
            }
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("No se pudieron leer los solicitantes de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public boolean existe(String codigo) {
        try (Connection con = ConexionBD.getConexion()) {
            return existe(con, codigo);
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("No se logro consultar el solicitante " + codigo + ".", e);
        }
    }

    @Override
    public boolean existeCorreo(String correo) {
        String sql = "SELECT 1 FROM Solicitante WHERE correo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement pstm = con.prepareStatement(sql)) {
            pstm.setString(1, correo);
            try (ResultSet rs = pstm.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("No se pudo consultar el correo del solicitante", e);
        }
    }
    static boolean existe(Connection con, String codigo) throws SQLException {
        try (PreparedStatement pstm = con.prepareStatement("SELECT 1 FROM Solicitante WHERE Codigo = ?")) {
            pstm.setString(1, codigo);
            try (ResultSet rs = pstm.executeQuery()) {
                return rs.next();
            }
        }
    }

    static void insertar(Connection con, Solicitante s) throws SQLException {
        String sql = "INSERT INTO Solicitante (Codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement pstm = con.prepareStatement(sql)) {
            pstm.setString(1, s.getCodigo());
            pstm.setString(2, s.getNombre());
            pstm.setString(3, s.getCorreo());
            pstm.executeUpdate();
        }
    }
}
