package org.example.Modelo;

final class Validador {

    private Validador() {
    }

    static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + "no puede estar vacio.");
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw new IllegalArgumentException(campo + " no puede superar los " + maximo + " caracteres.");
        }
        return limpio;
    }


    static String codigoOrden(String codigo) {
        String c = texto(codigo, "El código de la solicitud", 8).toUpperCase();
        if (!c.matches("JAR-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código de la solicitud debe tener el formato JAR-0001 (JAR- y cuatro dígitos).");
        }
        return c;
    }


    static String codigoSolicitante(String codigo) {
        String c = texto(codigo, "El código del solicitante", 8).toUpperCase();
        if (!c.matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código del solicitante debe tener el formato ENT-0001 (ENT- y cuatro dígitos).");
        }
        return c;
    }


    static String correo(String correo) {
        String c = texto(correo, "El correo del solicitante", 80);
        if (!c.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            throw new IllegalArgumentException("El correo no tiene un formato valido");
        }
        return c;
    }

    static int entre(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }


    static String opcion(String valor, String campo, String opcionA, String opcionB) {
        if (valor != null) {
            String limpio = valor.trim().toLowerCase();
            if (limpio.equals(opcionA) || limpio.equals(opcionB)) {
                return limpio;
            }
        }
        throw new IllegalArgumentException(campo + " debe ser: " + opcionA + " o " + opcionB + ".");
    }
}
