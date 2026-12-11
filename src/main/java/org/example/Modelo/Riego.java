package org.example.Modelo;

public class Riego extends OrdenJardineria implements resumible {
    private static final int TARIFA_GOTEO = 2000;
    private static final int TARIFA_ASPERSION = 3500;
    private static final int RECARGO_EXTERIOR = 500;

    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas, EstadoSolicitud estado,
                 Solicitante solicitante, String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setSistema(sistema);
        setSector(sector);
    }

    public String getSistema() {
        return sistema;
    }

    public final void setSistema(String sistema) {
        this.sistema = Validador.opcion(sistema, "El sistema", "goteo", "aspersion");
    }

    public String getSector() {
        return sector;
    }

    public final void setSector(String sector) {
        this.sector = Validador.opcion(sector, "El sector", "interior", "exterior");
    }

    @Override
    public int calcularValor() {
        int tarifaSistema = sistema.equals("goteo") ? TARIFA_GOTEO : TARIFA_ASPERSION;
        int recargo = sector.equals("exterior") ? RECARGO_EXTERIOR : 0;
        return getCantidadVisitas() * (tarifaSistema + recargo);
    }

    @Override
    public String getTipo() {
        return "Riego";
    }

    @Override
    public String obtenerResumen() {
        return "Riego " + getCodigo() + ": " + getDescripcion() + " | sistema " + sistema + ", sector " + sector
                + " | " + getCantidadVisitas() + " visita(s)";
    }
}
