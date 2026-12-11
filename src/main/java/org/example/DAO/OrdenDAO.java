package org.example.DAO;

import org.example.Modelo.EstadoSolicitud;
import org.example.Modelo.OrdenJardineria;

import java.util.List;

public interface OrdenDAO {

    List<OrdenJardineria> listar();

    OrdenJardineria buscarPorCodigo(String codigo);

    void insertar(OrdenJardineria orden);

    void actualizar(OrdenJardineria orden);

    void actualizarEstado(String codigo, EstadoSolicitud nuevoEstado);

    void eliminar(String codigo);
}
