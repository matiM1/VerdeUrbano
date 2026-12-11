package org.example.Modelo;

public class ErrorBaseDatosException extends RuntimeException {

    public ErrorBaseDatosException(String mensaje) {
        super(mensaje);
    }

    public ErrorBaseDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
