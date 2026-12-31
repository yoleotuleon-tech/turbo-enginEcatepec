package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tarifa")
public class TariffController {

    private final TariffService tariffService;

    public TariffController(TariffService tariffService) {
        this.tariffService = tariffService;
    }

    @GetMapping
    public TariffService.TariffResponse get(@AuthenticationPrincipal Jwt jwt) {
        return tariffService.get(userId(jwt));
    }

    @PutMapping
    public TariffService.TariffResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdateTariffRequest request) {
        return tariffService.update(userId(jwt), request.baseFare(), request.pricePerKm());
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public record UpdateTariffRequest(
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal baseFare,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal pricePerKm) {
    }
}
