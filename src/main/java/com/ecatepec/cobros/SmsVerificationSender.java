package com.ecatepec.cobros;

public interface SmsVerificationSender {

    boolean isConfigured();

    void sendVerificationCode(String phoneNumber, String code);
}
