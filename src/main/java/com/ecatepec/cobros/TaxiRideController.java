package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cobros")
public class TaxiRideController {

    private final TaxiRideService rideService;

    public TaxiRideController(TaxiRideService rideService) {
        this.rideService = rideService;
    }

    @GetMapping
    public List<TaxiRideService.RideResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return rideService.list(userId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaxiRideService.RideResponse register(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RegisterRideRequest request) {
        return rideService.register(userId(jwt), request.distanceKm(), request.paymentMethod());
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public record RegisterRideRequest(
            @NotNull
            @DecimalMin("0.01")
            @DecimalMax("1000.00")
            @Digits(integer = 4, fraction = 2)
            BigDecimal distanceKm,
            @NotNull PaymentMethod paymentMethod) {
    }
}
