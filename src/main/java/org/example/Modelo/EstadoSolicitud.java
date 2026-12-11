package org.example.Modelo;


public enum EstadoSolicitud {
    PENDIENTE("pendiente", "Pendiente"), EN_PROCESO("enProceso", "En proceso"),
    FINALIZADA("finalizada", "Finalizada");

    private final String valorBd;
    private final String etiqueta;

    EstadoSolicitud(String valorBd, String etiqueta) {
        this.valorBd = valorBd;
        this.etiqueta = etiqueta;
    }

    public String getValorBd() {
        return valorBd;
    }

    public String getEtiqueta() {
        return etiqueta;
    }


    public EstadoSolicitud siguiente() {
        if (this == PENDIENTE) {
            return EN_PROCESO;
        }
        if (this == EN_PROCESO) {
            return FINALIZADA;
        }
        throw new IllegalArgumentException("La solicitud ya está Finalizada y no puede avanzar de estado");
    }

    public static EstadoSolicitud desdeBd(String valor) {
        for (EstadoSolicitud e : values()) {
            if (e.valorBd.equals(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException(valor);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
