package org.example.Modelo;

public class Poda extends  OrdenJardineria implements resumible{
    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas,String estado, Solicitante solicitante,int plantas, String altura) {
        super(codigo, descripcion, cantidadVisitas,estado, solicitante);
        setPlantas(plantas);
        setAltura(altura);
    }

    public Poda() {
    }

    public int getPlantas() {
        return plantas;
    }

    public void setPlantas(int plantas) {
        if (plantas>=1 && plantas<=500){this.plantas = plantas;}else {throw new IllegalArgumentException("el numero de plantas debe de estar entre 1 y 500");}

    }

    public String getAltura() {
        return altura;
    }

    public void setAltura(String altura) {
        if (altura != null && (altura.equals("baja") || altura.equals("alta"))){this.altura = altura;} else {throw new IllegalArgumentException("la altura debe ser baja o alta");}

    }

    @Override
    public int calcularValor() {
        if (getAltura().equals("baja")){
            return getCantidadVisitas()*getPlantas()*50;
        } else {
            return getCantidadVisitas()*getPlantas()*150;
        }
    }

    @Override
    public String obtenerResumen() {
        return "descripcion: "+getDescripcion()+" Plantas: "+getPlantas()+" Altura: "+getAltura()+" Cantidad de visitas: "+getCantidadVisitas();
    }
}
