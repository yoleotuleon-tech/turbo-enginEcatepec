package com.ecatepec.cobros;

public class SmsServiceUnavailableException extends RuntimeException {

    public SmsServiceUnavailableException() {
        super("El servicio de SMS no está disponible en este momento");
    }

    public SmsServiceUnavailableException(Throwable cause) {
        super("El servicio de SMS no está disponible en este momento", cause);
    }
}
