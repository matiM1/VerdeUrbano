package org.example.Modelo;

public class Poda extends OrdenJardineria implements resumible {
    private static final int TARIFA_BAJA = 50;
    private static final int TARIFA_ALTA = 150;

    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas, EstadoSolicitud estado,
                Solicitante solicitante, int plantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setPlantas(plantas);
        setAltura(altura);
    }

    public int getPlantas() {
        return plantas;
    }

    public final void setPlantas(int plantas) {
        this.plantas = Validador.entre(plantas, 1, 500, "El número de plantas");
    }

    public String getAltura() {
        return altura;
    }

    public final void setAltura(String altura) {
        this.altura = Validador.opcion(altura, "La altura", "baja", "alta");
    }

    @Override
    public int calcularValor() {
        int tarifa = altura.equals("alta") ? TARIFA_ALTA : TARIFA_BAJA;
        return getCantidadVisitas() * plantas * tarifa;
    }

    @Override
    public String getTipo() {
        return "Poda";
    }

    @Override
    public String obtenerResumen() {
        return "Poda " + getCodigo() + ": " + getDescripcion() + " | " + plantas + " plantas, altura " + altura
                + " | " + getCantidadVisitas() + " visita(s)";
    }
}
