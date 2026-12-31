package com.ecatepec.cobros;

public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException() {
        super("La contraseña no puede superar 72 bytes UTF-8");
    }
}
