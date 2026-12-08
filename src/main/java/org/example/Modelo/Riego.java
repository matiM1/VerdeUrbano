package org.example.Modelo;

public class Riego extends OrdenJardineria implements resumible{
    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas,String estado, Solicitante solicitante, String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas,estado, solicitante);
        setSistema(sistema);
        setSector(sector);


    }

    public Riego() {
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        if (sistema != null && (sistema.equals("goteo")||sistema.equals("aspersion"))){this.sistema = sistema;}else {throw new IllegalArgumentException("solo puede ingresar goteo o aspersion");}

    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        if (sector != null && (sector.equals("interior")||sector.equals("exterior"))){this.sector = sector;}else {throw new IllegalArgumentException("el sector puede ser solo interior o exterior");}
    }


    @Override
    public int calcularValor(){
        int Valor_si;
        int Valor_se = 0;
        if(getSistema().equals("goteo")){Valor_si=2000;} else {Valor_si=3500;}
        if (getSector().equals("exterior")){Valor_se=500;}
        return getCantidadVisitas()*(Valor_se+Valor_si);
    }

    @Override
    public String obtenerResumen() {
        return "descripcion: "+getDescripcion()+" Sistema: "+getSistema()+" Sector: "+getSector()+" Cantidad de visitas: "+getCantidadVisitas();
    }
}
