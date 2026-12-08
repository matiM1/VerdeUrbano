package org.example.Modelo;

public abstract class OrdenJardineria {
    private String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;


    public OrdenJardineria(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        this.estado = "pendiente";
        setSolicitante(solicitante);

    }

    public OrdenJardineria() {

    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion != null && !descripcion.isBlank()  ){this.descripcion = descripcion;}else {throw new IllegalArgumentException("La descripcion no debe estar vacia.");}

    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int cantidadVisitas) {
        if (cantidadVisitas>=1 && 100>=cantidadVisitas){this.cantidadVisitas = cantidadVisitas;}else {throw new IllegalArgumentException("la cantidad de visitas debe estar entre 1 y 100:");}

    }

    public String getEstado() {
        return estado;
    }

    private  void setEstado(String estado) {
        if (estado.equals("enProceso")||estado.equals("finalizada")){this.estado = estado;}else {throw new IllegalArgumentException("estado esta mal ingresado");}

    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        if (solicitante!=null){this.solicitante = solicitante;}else {throw new IllegalArgumentException("el solicitante no puede estar vacio");}
    }

    public void AvanzarEstado(){
        if(getEstado().equals("pendiente")){setEstado("enProceso");} else if (getEstado().equals("enProceso")) {setEstado("finalizada");}else {throw new IllegalArgumentException("La orden ya esta finalizada");}
    }

    public abstract int calcularValor();
}
