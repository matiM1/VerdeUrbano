package org.example.DAO;

import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class OrdenJardineriaDAO {
    Connection cone;

    public OrdenJardineriaDAO() {
        try {
            cone = ConexionBD.getConexion();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<OrdenJardineria> Listar(){
        try {
            List<OrdenJardineria> lista= new ArrayList<>();
             String sql="SELECT o.codigo AS codigoorden, o.descripcion, o.cantidadVisitas, o.estado," +
                     "s.codigo AS codigosolicitante, s.nombre,s.correo," +
                     "p.codigoOrden AS codigopoda,p.plantas, p.altura," +
                     "r.codigoOrden AS codigoriego,r.sistema,r.sector " +
                     "FROM OrdenJardineria o " +
                     "INNER JOIN solicitante  s ON o.codigoSolicitante = s.codigo " +
                     "LEFT JOIN poda p ON p.codigoorden = o.codigo " +
                     "LEFT JOIN riego r on r.codigoorden = o.codigo";
            PreparedStatement pstm = cone.prepareStatement(sql);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()){
                String codigo = rs.getString("codigoorden");
                String descripcion = rs.getString("descripcion");
                Integer cantidadVisitas= rs.getInt("cantidadVisitas");
                String estado = rs.getString("estado");

                String codigos = rs.getString("codigosolicitante");
                String nombre = rs.getString("nombre");
                String correo = rs.getString("correo");
                Solicitante soli = new Solicitante(codigos,nombre,correo);
                if (rs.getString("codigopoda")!=null){
                    Integer plantas = rs.getInt("plantas");
                    String altura = rs.getString("altura");
                    Poda podaO = new Poda(codigo,descripcion,cantidadVisitas,estado,soli,plantas,altura);
                    lista.add(podaO);
                } else if (rs.getString("codigoriego")!=null) {
                    String sistema = rs.getString("sistema");
                    String sector = rs.getString("sector");
                    Riego riego = new Riego(codigo,descripcion,cantidadVisitas,estado,soli,sistema,sector);
                    lista.add(riego);
                }else {throw new IllegalArgumentException("error de clases");}

            }
            return lista;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
