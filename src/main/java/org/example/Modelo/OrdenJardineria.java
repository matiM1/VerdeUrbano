package org.example.Modelo;

public abstract class OrdenJardineria {
    private final String codigo;          // inmutable: se asigna una sola vez
    private String descripcion;
    private int cantidadVisitas;
    private EstadoSolicitud estado;
    private Solicitante solicitante;

    protected OrdenJardineria(String codigo, String descripcion, int cantidadVisitas,
                              EstadoSolicitud estado, Solicitante solicitante) {
        this.codigo = Validador.codigoOrden(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        if (estado == null) {
            throw new ValidacionException("El estado no puede estar vacio");
        }
        this.estado = estado;
        setSolicitante(solicitante);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public final void setDescripcion(String descripcion) {
        this.descripcion = Validador.texto(descripcion, "La descripción", 50);
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public final void setCantidadVisitas(int cantidadVisitas) {
        this.cantidadVisitas = Validador.entre(cantidadVisitas, 1, 100, "La cantidad de visitas");
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public final void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new ValidacionException("La solicitud debe tener un solicitante.");
        }
        this.solicitante = solicitante;
    }


    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    public boolean estaFinalizada() {
        return estado == EstadoSolicitud.FINALIZADA;
    }

    public boolean coincide(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String t = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(t)
                || solicitante.getCodigo().toLowerCase().contains(t)
                || solicitante.getNombre().toLowerCase().contains(t);
    }

    public boolean coincide(String texto, String tipo) {
        boolean tipoValido = tipo == null || "Todos".equalsIgnoreCase(tipo) || getTipo().equalsIgnoreCase(tipo);
        return tipoValido && coincide(texto);
    }

    public abstract int calcularValor();

    public abstract String getTipo();
}
