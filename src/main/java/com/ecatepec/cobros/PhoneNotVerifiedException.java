package com.ecatepec.cobros;

public class PhoneNotVerifiedException extends RuntimeException {

    public PhoneNotVerifiedException() {
        super("Verifica tu número de teléfono antes de iniciar sesión");
    }
}
