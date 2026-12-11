package org.example.DAO;

import org.example.Modelo.CodigoDuplicadoException;
import org.example.Modelo.EstadoInvalidoException;
import org.example.Modelo.EstadoSolicitud;
import org.example.Modelo.OrdenJardineria;
import org.example.Modelo.Solicitante;
import org.example.Modelo.ValidacionException;

import java.util.List;

public class RepositorioSolicitudes {

    private final OrdenDAO ordenDAO;
    private final SolicitanteDAO solicitanteDAO;


    public RepositorioSolicitudes(OrdenDAO ordenDAO, SolicitanteDAO solicitanteDAO) {
        this.ordenDAO = ordenDAO;
        this.solicitanteDAO = solicitanteDAO;
    }


    public RepositorioSolicitudes() {
        this(new OrdenDAOMySQL(), new SolicitanteDAOMySQL());
    }

    public List<OrdenJardineria> listar() {
        return ordenDAO.listar();
    }

    public List<Solicitante> listarSolicitantes() {
        return solicitanteDAO.listar();
    }


    public OrdenJardineria buscar(String codigo) {
        return ordenDAO.buscarPorCodigo(codigo);
    }

    public void registrar(OrdenJardineria nueva, boolean solicitanteNuevo) {
        if (nueva.getEstado() != EstadoSolicitud.PENDIENTE) {
            throw new EstadoInvalidoException("La solicitud tiene que iniciar en pendiente");
        }
        if (ordenDAO.buscarPorCodigo(nueva.getCodigo()) != null) {
            throw new CodigoDuplicadoException("Ya existe una solicitud con el código " + nueva.getCodigo() + ".");
        }
        if (solicitanteNuevo) {
            validarSolicitanteNuevo(nueva.getSolicitante());
        }
        ordenDAO.insertar(nueva);
    }

    public void actualizar(OrdenJardineria editada, boolean solicitanteNuevo) {
        OrdenJardineria guardada = obtenerGuardada(editada.getCodigo());
        exigirNoFinalizada(guardada, "editarse");

        if (!guardada.getTipo().equals(editada.getTipo())) {
            throw new ValidacionException("No se puede cambiar el tipo de una solicitud ya registrada.");
        }
        if (guardada.getEstado() != editada.getEstado()) {
            throw new EstadoInvalidoException("El estado solo cambia con el botón de avanzar estado.");
        }
        if (solicitanteNuevo) {
            validarSolicitanteNuevo(editada.getSolicitante());
        }
        ordenDAO.actualizar(editada);
    }

    public void avanzarEstado(String codigo) {
        OrdenJardineria guardada = obtenerGuardada(codigo);
        EstadoSolicitud siguiente = guardada.getEstado().siguiente();
        ordenDAO.actualizarEstado(codigo, siguiente);
    }

    public void eliminar(String codigo) {
        OrdenJardineria guardada = obtenerGuardada(codigo);
        exigirNoFinalizada(guardada, "eliminarse");
        ordenDAO.eliminar(codigo);
    }


    private OrdenJardineria obtenerGuardada(String codigo) {
        OrdenJardineria guardada = ordenDAO.buscarPorCodigo(codigo);
        if (guardada == null) {
            throw new ValidacionException("La solicitud" + codigo + " ya no existe.");
        }
        return guardada;
    }

    private void exigirNoFinalizada(OrdenJardineria orden, String accion) {
        if (orden.estaFinalizada()) {
            throw new EstadoInvalidoException(
                    "La solicitud " + orden.getCodigo() + " está Finalizada y no puede " + accion );
        }
    }

    private void validarSolicitanteNuevo(Solicitante s) {
        if (solicitanteDAO.existe(s.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe un solicitante con el código " + s.getCodigo()
                    + ". Selecciónalo en 'Solicitante existente'.");
        }
        if (solicitanteDAO.existeCorreo(s.getCorreo())) {
            throw new CodigoDuplicadoException("Ya existe un solicitante con el correo " + s.getCorreo() + ".");
        }
    }
}
