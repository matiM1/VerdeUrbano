package org.example.Modelo;

public class Solicitante {
    private String Codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre,String correo) {
        Codigo = codigo;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigo() {
        return Codigo;
    }

    public void setCodigo(String codigo) {
        Codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return "Solicitante{" +
                "Codigo='" + Codigo + '\'' +
                ", nombre='" + nombre + '\'' ;
    }
}

