package com.ecatepec.cobros;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Teléfono o contraseña incorrectos");
    }
}
