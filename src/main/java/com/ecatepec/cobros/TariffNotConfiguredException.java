package com.ecatepec.cobros;

public class TariffNotConfiguredException extends RuntimeException {
    public TariffNotConfiguredException() {
        super("Configura la tarifa base y el precio por kilómetro antes de registrar viajes");
    }
}
