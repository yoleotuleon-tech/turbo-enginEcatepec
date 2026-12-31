package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TariffService {

    private final UserAccountRepository users;

    public TariffService(UserAccountRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public TariffResponse get(UUID userId) {
        UserAccount user = requireUser(userId);
        return new TariffResponse(user.getBaseFare(), user.getPricePerKm());
    }

    @Transactional
    public TariffResponse update(UUID userId, BigDecimal baseFare, BigDecimal pricePerKm) {
        UserAccount user = requireUser(userId);
        user.updateTariff(baseFare, pricePerKm);
        return new TariffResponse(user.getBaseFare(), user.getPricePerKm());
    }

    private UserAccount requireUser(UUID userId) {
        return users.findById(userId).orElseThrow(InvalidCredentialsException::new);
    }

    public record TariffResponse(BigDecimal baseFare, BigDecimal pricePerKm) {
    }
}
