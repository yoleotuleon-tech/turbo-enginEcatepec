package com.ecatepec.cobros;

import com.azure.communication.sms.SmsClient;
import com.azure.communication.sms.SmsClientBuilder;
import com.azure.communication.sms.models.SmsSendResult;
import com.azure.core.exception.HttpResponseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AzureCommunicationSmsSender implements SmsVerificationSender {

    private final SmsClient smsClient;
    private final String fromPhoneNumber;

    public AzureCommunicationSmsSender(
            @Value("${app.sms.connection-string:}") String connectionString,
            @Value("${app.sms.from-phone-number:}") String fromPhoneNumber) {
        this.smsClient = connectionString.isBlank()
                ? null
                : new SmsClientBuilder().connectionString(connectionString).buildClient();
        this.fromPhoneNumber = fromPhoneNumber;
    }

    @Override
    public boolean isConfigured() {
        return smsClient != null && !fromPhoneNumber.isBlank();
    }

    @Override
    public void sendVerificationCode(String phoneNumber, String code) {
        if (!isConfigured()) {
            throw new SmsServiceUnavailableException();
        }

        try {
            SmsSendResult result = smsClient.send(
                    fromPhoneNumber,
                    phoneNumber,
                    "Tu código de Turbo Taxi es " + code
                            + ". Vence en 10 minutos. No lo compartas.");
            if (!result.isSuccessful()) {
                throw new SmsServiceUnavailableException();
            }
        } catch (HttpResponseException exception) {
            throw new SmsServiceUnavailableException(exception);
        }
    }
}
