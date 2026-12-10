package org.example.DAO;

import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;
import org.example.DAO.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenJardineriaDAO {



    public List<OrdenJardineria> Listar(){
            List<OrdenJardineria> lista= new ArrayList<>();
             String sql="SELECT o.codigo AS codigoorden, o.descripcion, o.cantidadVisitas, o.estado," +
                     "s.codigo AS codigosolicitante, s.nombre,s.correo," +
                     "p.codigoOrden AS codigopoda,p.plantas, p.altura," +
                     "r.codigoOrden AS codigoriego,r.sistema,r.sector " +
                     "FROM OrdenJardineria o " +
                     "INNER JOIN solicitante  s ON o.codigoSolicitante = s.codigo " +
                     "LEFT JOIN poda p ON p.codigoorden = o.codigo " +
                     "LEFT JOIN riego r on r.codigoorden = o.codigo";
            try (Connection cone = ConexionBD.getConexion()) {
                PreparedStatement pstm = cone.prepareStatement(sql);
                ResultSet rs = pstm.executeQuery();
                while (rs.next()) {
                    String codigo = rs.getString("codigoorden");
                    String descripcion = rs.getString("descripcion");
                    int cantidadVisitas = rs.getInt("cantidadVisitas");
                    String estado = rs.getString("estado");

                    String codigos = rs.getString("codigosolicitante");
                    String nombre = rs.getString("nombre");
                    String correo = rs.getString("correo");
                    Solicitante soli = new Solicitante(codigos, nombre, correo);
                    if (rs.getString("codigopoda") != null) {
                        int plantas = rs.getInt("plantas");
                        String altura = rs.getString("altura");
                        Poda podaO = new Poda(codigo, descripcion, cantidadVisitas, estado, soli, plantas, altura);
                        lista.add(podaO);
                    } else if (rs.getString("codigoriego") != null) {
                        String sistema = rs.getString("sistema");
                        String sector = rs.getString("sector");
                        Riego riego = new Riego(codigo, descripcion, cantidadVisitas, estado, soli, sistema, sector);
                        lista.add(riego);
                    } else {
                        throw new IllegalArgumentException("error de clases");
                    }

                }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
            return lista;
    }
    public void Insertar(OrdenJardineria orden) {
        String sqlOrden = "INSERT INTO OrdenJardineria (codigo, descripcion, cantidadVisitas, estado, codigoSolicitante) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlPoda = "INSERT INTO Poda (codigoOrden, plantas, altura) VALUES (?, ?, ?)";
        String sqlRiego = "INSERT INTO Riego (codigoOrden, sistema, sector) VALUES (?, ?, ?)";

        try (Connection cone = ConexionBD.getConexion()) {
            try {
                cone.setAutoCommit(false);

                asegurarSolicitante(cone, orden.getSolicitante());

                try (PreparedStatement pstm = cone.prepareStatement(sqlOrden)) {
                    pstm.setString(1, orden.getCodigo());
                    pstm.setString(2, orden.getDescripcion());
                    pstm.setInt(3, orden.getCantidadVisitas());
                    pstm.setString(4, orden.getEstado());
                    pstm.setString(5, orden.getSolicitante().getCodigo());
                    pstm.executeUpdate();
                }

                if (orden instanceof Poda poda) {
                    try (PreparedStatement pstm = cone.prepareStatement(sqlPoda)) {
                        pstm.setString(1, poda.getCodigo());
                        pstm.setInt(2, poda.getPlantas());
                        pstm.setString(3, poda.getAltura());
                        pstm.executeUpdate();
                    }
                } else if (orden instanceof Riego riego) {
                    try (PreparedStatement pstm = cone.prepareStatement(sqlRiego)) {
                        pstm.setString(1, riego.getCodigo());
                        pstm.setString(2, riego.getSistema());
                        pstm.setString(3, riego.getSector());
                        pstm.executeUpdate();
                    }
                } else {
                    throw new IllegalArgumentException("Tipo de orden no valido.,");
                }

                cone.commit();
            } catch (SQLException | RuntimeException e) {
                cone.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw errorDeEscritura("no se pudo guardar la solicitud " + orden.getCodigo() + ".", e);
        }
    }
    public void eliminar(String codigo){
        String sql ="DELETE FROM OrdenJardineria WHERE codigo=?";
        try (Connection cone = ConexionBD.getConexion()){
            PreparedStatement pstm = cone.prepareStatement(sql);
            pstm.setString(1,codigo);
            pstm.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public  void actualizar(OrdenJardineria orden){

        if (orden.getEstado().equals("finalizada")){throw new IllegalArgumentException("una orden finalizada no se puede actualizar");}
        String sqlOrden = "UPDATE OrdenJardineria SET  descripcion=?, cantidadVisitas=?, estado=?, codigoSolicitante=? " +
                " WHERE codigo=?";

        String sqlPoda = "UPDATE Poda SET  plantas=?, altura=? WHERE codigoOrden=?";

        String sqlRiego = "UPDATE Riego SET  sistema=?, sector=? WHERE codigoOrden=?";

        try (Connection cone = ConexionBD.getConexion()){
            try {


            cone.setAutoCommit(false);

            try (PreparedStatement pstm = cone.prepareStatement(sqlOrden)) {
                pstm.setString(1, orden.getDescripcion());
                pstm.setInt(2, orden.getCantidadVisitas());
                pstm.setString(3, orden.getEstado());
                pstm.setString(4, orden.getSolicitante().getCodigo());
                pstm.setString(5,orden.getCodigo());

                pstm.executeUpdate();
            }

            if (orden instanceof Poda) {
                Poda poda = (Poda) orden;

                try (PreparedStatement pstm = cone.prepareStatement(sqlPoda)) {
                    pstm.setInt(1, poda.getPlantas());
                    pstm.setString(2, poda.getAltura());
                    pstm.setString(3,poda.getCodigo());
                    pstm.executeUpdate();
                }

            } else if (orden instanceof Riego) {
                Riego riego = (Riego) orden;

                try (PreparedStatement pstm = cone.prepareStatement(sqlRiego)) {
                    pstm.setString(1, riego.getSistema());
                    pstm.setString(2, riego.getSector());
                    pstm.setString(3, riego.getCodigo());
                    pstm.executeUpdate();
                }

            } else {
                throw new IllegalArgumentException("Tipo de orden no válido");
            }

            cone.commit();

        } catch (Exception e) {
                cone.rollback();
                throw (e);


            }
        } catch (SQLException e){
            throw errorDeEscritura("no se hizo la actualizacion"+ orden.getCodigo(),e);
            }



    }
    private void asegurarSolicitante(Connection con, Solicitante solicitante) throws SQLException {
        if (!SolicitanteDAO.existe(con, solicitante.getCodigo())) {
            SolicitanteDAO.insertar(con, solicitante);
        }
    }
    private RuntimeException errorDeEscritura(String accion, SQLException e) {
        String estadoSql = e.getSQLState();
        if (estadoSql != null && estadoSql.startsWith("23")) {
            return new RuntimeException(accion
                    + " Alguun dato ya exist o hay una restriccion de la base", e);
        }
        return new RuntimeException(accion + "Revisa la conexion con la base de datos.", e);
    }
}

