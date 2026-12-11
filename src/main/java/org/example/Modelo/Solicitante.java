package org.example.Modelo;

public class Solicitante {
    private final String codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        this.codigo = Validador.codigoSolicitante(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        this.nombre = Validador.texto(nombre, "El nombre del solicitante", 30);
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) {
        this.correo = Validador.correo(correo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
