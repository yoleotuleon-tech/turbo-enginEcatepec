package com.ecatepec.cobros;

public class InvalidVerificationCodeException extends RuntimeException {

    public InvalidVerificationCodeException() {
        super("El código no es válido o venció. Solicita uno nuevo.");
    }
}
