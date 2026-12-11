package org.example.DAO;

import org.example.Modelo.ErrorBaseDatosException;
import org.example.Modelo.EstadoSolicitud;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Poda;
import org.example.Modelo.Riego;
import org.example.Modelo.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAOMySQL implements OrdenDAO {


    @Override
    public List<OrdenJardineria> listar() {
        List<OrdenJardineria> lista = new ArrayList<>();
        String sql = "SELECT o.codigo AS codigoorden, o.descripcion, o.cantidadVisitas, o.estado, s.Codigo AS codigosolicitante, s.nombre, s.correo, "
                        + "p.codigoOrden AS codigopoda, p.plantas, p.altura, r.codigoOrden AS codigoriego, r.sistema, r.sector "
                        + "FROM OrdenJardineria o "
                        + "INNER JOIN Solicitante s ON o.codigoSolicitante = s.Codigo "
                        + "LEFT JOIN Poda p ON p.codigoOrden = o.codigo "
                        + "LEFT JOIN Riego r ON r.codigoOrden = o.codigo ORDER BY o.codigo";

        try (Connection cone = ConexionBD.getConexion();
             PreparedStatement pstm = cone.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                String codigo = rs.getString("codigoorden");
                String descripcion = rs.getString("descripcion");
                int visitas = rs.getInt("cantidadVisitas");
                EstadoSolicitud estado = EstadoSolicitud.desdeBd(rs.getString("estado"));
                Solicitante solicitante = new Solicitante(
                        rs.getString("codigosolicitante"), rs.getString("nombre"), rs.getString("correo"));

                if (rs.getString("codigopoda") != null) {
                    lista.add( new Poda(codigo, descripcion, visitas, estado, solicitante,
                            rs.getInt("plantas"), rs.getString("altura")));
                }
                if (rs.getString("codigoriego") != null) {
                    lista.add(new Riego(codigo, descripcion, visitas, estado, solicitante,
                            rs.getString("sistema"), rs.getString("sector")));
                }

            }
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("No se pudieron leer las solicitudes de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public OrdenJardineria buscarPorCodigo(String codigo) {
        String sql = "SELECT o.codigo AS codigoorden, o.descripcion, o.cantidadVisitas, o.estado,  s.Codigo AS codigosolicitante, s.nombre, s.correo, "
                        + "p.codigoOrden AS codigopoda, p.plantas, p.altura, r.codigoOrden AS codigoriego, r.sistema, r.sector "
                        + "FROM OrdenJardineria o "
                        + "INNER JOIN Solicitante s ON o.codigoSolicitante = s.Codigo "
                        + "LEFT JOIN Poda p ON p.codigoOrden = o.codigo "
                        + "LEFT JOIN Riego r ON r.codigoOrden = o.codigo WHERE o.codigo = ?";

        try (Connection cone = ConexionBD.getConexion();
             PreparedStatement pstm = cone.prepareStatement(sql)) {
            pstm.setString(1, codigo);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    String codigos = rs.getString("codigoorden");
                    String descripcion = rs.getString("descripcion");
                    int visitas = rs.getInt("cantidadVisitas");
                    EstadoSolicitud estado = EstadoSolicitud.desdeBd(rs.getString("estado"));
                    Solicitante solicitante = new Solicitante(
                            rs.getString("codigosolicitante"), rs.getString("nombre"), rs.getString("correo"));

                    if (rs.getString("codigopoda") != null) {
                        return new Poda(codigos, descripcion, visitas, estado, solicitante,
                                rs.getInt("plantas"), rs.getString("altura"));

                    }
                    if (rs.getString("codigoriego") != null) {
                        return new Riego(codigos, descripcion, visitas, estado, solicitante,
                                rs.getString("sistema"), rs.getString("sector"));
                    }
                    throw new ErrorBaseDatosException("no se logro");}
                return null;
            }
        } catch (SQLException e) {
            throw new ErrorBaseDatosException("No se pudo consultar la solicitud" + codigo+ e);
        }
    }

    @Override
    public void insertar(OrdenJardineria orden) {
        Connection cone = null;
        try {
            cone = ConexionBD.getConexion();
            cone.setAutoCommit(false);

            if (!SolicitanteDAOMySQL.existe(cone, orden.getSolicitante().getCodigo())) {
                SolicitanteDAOMySQL.insertar(cone, orden.getSolicitante() );
            }
            String sql = "INSERT INTO OrdenJardineria (codigo, descripcion, cantidadVisitas, estado, codigoSolicitante) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstm = cone.prepareStatement(sql)) {
                pstm.setString(1, orden.getCodigo());
                pstm.setString(2, orden.getDescripcion());
                pstm.setInt(3, orden.getCantidadVisitas());
                pstm.setString(4, orden.getEstado().getValorBd());
                pstm.setString(5, orden.getSolicitante().getCodigo());
                pstm.executeUpdate();
            }
            if (orden instanceof Poda) {
                Poda poda = (Poda) orden;
                String sqlP = "INSERT INTO Poda (codigoOrden, plantas, altura) VALUES (?, ?, ?)";
                try (PreparedStatement pstm = cone.prepareStatement(sqlP)) {
                    pstm.setString(1, poda.getCodigo());
                    pstm.setInt(2, poda.getPlantas());
                    pstm.setString(3, poda.getAltura());
                    pstm.executeUpdate();
                }
            } else if (orden instanceof Riego) {
                Riego riego = (Riego) orden;
                String sqlR = "INSERT INTO Riego (codigoOrden, sistema, sector) VALUES (?, ?, ?)";
                try (PreparedStatement pstm = cone.prepareStatement(sqlR)) {
                    pstm.setString(1, riego.getCodigo());
                    pstm.setString(2, riego.getSistema());
                    pstm.setString(3, riego.getSector());
                    pstm.executeUpdate();
                }
            }

            cone.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(cone);
            throw errorDeEscritura("No se pudo guardar la solicitud " + orden.getCodigo() , e);
        } catch (RuntimeException e) {
            ConexionBD.deshacer(cone);
            throw e;
        } finally {
            ConexionBD.cerrar(cone);
        }
    }


    @Override
    public void actualizar(OrdenJardineria orden) {
        Connection cone = null;
        try {
            cone = ConexionBD.getConexion();
            cone.setAutoCommit(false);

            if (!SolicitanteDAOMySQL.existe(cone, orden.getSolicitante().getCodigo())) {
                SolicitanteDAOMySQL.insertar(cone, orden.getSolicitante());
            }
            String sql = "UPDATE OrdenJardineria SET descripcion = ?, cantidadVisitas = ?, codigoSolicitante = ? "
                    + "WHERE codigo = ?";
            try (PreparedStatement pstm = cone.prepareStatement(sql)) {
                pstm.setString(1, orden.getDescripcion());
                pstm.setInt(2, orden.getCantidadVisitas());
                pstm.setString(3, orden.getSolicitante().getCodigo());
                pstm.setString(4, orden.getCodigo());
                exigirFilas(pstm.executeUpdate(), orden.getCodigo());
            }
            if (orden instanceof Poda) {
                Poda poda = (Poda) orden;
                String sqlP = "UPDATE Poda SET plantas = ?, altura = ? WHERE codigoOrden = ?";
                try (PreparedStatement pstm = cone.prepareStatement(sqlP)) {
                    pstm.setInt(1, poda.getPlantas());
                    pstm.setString(2, poda.getAltura());
                    pstm.setString(3, poda.getCodigo());
                    exigirFilas(pstm.executeUpdate(), poda.getCodigo());
                }
            } else if (orden instanceof Riego) {
                Riego riego = (Riego) orden;
                String sqlR = "UPDATE Riego SET sistema = ?, sector = ? WHERE codigoOrden = ?";
                try (PreparedStatement pstm = cone.prepareStatement(sqlR)) {
                    pstm.setString(1, riego.getSistema());
                    pstm.setString(2, riego.getSector());
                    pstm.setString(3, riego.getCodigo());
                    exigirFilas(pstm.executeUpdate(), riego.getCodigo());
                }
            }

            cone.commit();
        } catch (SQLException e) {
            ConexionBD.deshacer(cone);
            throw errorDeEscritura("No se pudo actualizar la solicitud " + orden.getCodigo() + ".", e);
        } catch (RuntimeException e) {
            ConexionBD.deshacer(cone);
            throw e;
        } finally {
            ConexionBD.cerrar(cone);
        }
    }

    @Override
    public void actualizarEstado(String codigo, EstadoSolicitud nuevoEstado) {
        String sql = "UPDATE OrdenJardineria SET estado = ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement pstm = con.prepareStatement(sql)) {
            pstm.setString(1, nuevoEstado.getValorBd());
            pstm.setString(2, codigo);
            exigirFilas(pstm.executeUpdate(), codigo);
        } catch (SQLException e) {
            throw errorDeEscritura("No se logro actualizar el estado " + codigo, e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM OrdenJardineria WHERE codigo = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement pstm = con.prepareStatement(sql)) {
            pstm.setString(1, codigo);
            exigirFilas(pstm.executeUpdate(), codigo);
        } catch (SQLException e) {
            throw errorDeEscritura("no se pudo eliminar" + codigo + ".", e);
        }
    }


    private void exigirFilas(int filasAfectadas, String codigo) {
        if (filasAfectadas == 0) {
            throw new ErrorBaseDatosException(
                    "No se encontró la solicitud " + codigo + " en la base de datos (¿fue eliminada?).");
        }
    }

    private ErrorBaseDatosException errorDeEscritura(String accion, SQLException e) {
        String estadoSql = e.getSQLState();
        if (estadoSql != null && estadoSql.startsWith("23")) {
            return new ErrorBaseDatosException(accion
                    + " Algún dato ya existe (código o correo repetido) o incumple una restricción de la base.", e);
        }
        return new ErrorBaseDatosException(accion + " Revisa la conexión con la base de datos.", e);
    }
}
