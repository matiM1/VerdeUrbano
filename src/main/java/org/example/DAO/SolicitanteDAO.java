package org.example.DAO;

import org.example.Modelo.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SolicitanteDAO {

    public List<Solicitante> listar(){
        String sql ="SELECT codigo, nombre, correo FROM Solicitante ORDER BY codigo";
        List<Solicitante> lista = new ArrayList<>();
        try (Connection cone = ConexionBD.getConexion()){
            PreparedStatement pstm = cone.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()){
                String codigo = rs.getString("Codigo");
                String nombre = rs.getString("nombre");
                String correo = rs.getString("correo");
                lista.add(new Solicitante(codigo,nombre,correo));
            }
        } catch (Exception e) {
            throw new RuntimeException("los datos no se pudieron leer.",e);
        }
        return lista;
    }
    public boolean existe(String codigo){
        try (Connection cone = ConexionBD.getConexion()){
            return existe(cone,codigo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    static boolean existe(Connection cone,String codigo){
        String sql = "SELECT 1 FROM Solicitante WHERE Codigo = ?";
        try (PreparedStatement pstm = cone.prepareStatement(sql)){
            pstm.setString(1,codigo);
            try (ResultSet rs = pstm.executeQuery()){
                return rs.next();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    static void insertar(Connection cone,Solicitante s){
        String sql = "INSERT INTO Solicitante (Codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement pstm = cone.prepareStatement(sql)){
            pstm.setString(1,s.getCodigo());
            pstm.setString(2,s.getNombre());
            pstm.setString(3,s.getCorreo());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
