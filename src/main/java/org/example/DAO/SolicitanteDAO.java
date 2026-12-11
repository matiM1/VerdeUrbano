package org.example.DAO;

import org.example.Modelo.Solicitante;

import java.util.List;
public interface SolicitanteDAO {

    List<Solicitante> listar();

    boolean existe(String codigo);

    boolean existeCorreo(String correo);
}
