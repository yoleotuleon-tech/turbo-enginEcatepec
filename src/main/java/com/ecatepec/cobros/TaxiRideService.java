package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxiRideService {

    private final UserAccountRepository users;
    private final TaxiRideRepository rides;

    public TaxiRideService(UserAccountRepository users, TaxiRideRepository rides) {
        this.users = users;
        this.rides = rides;
    }

    @Transactional(readOnly = true)
    public List<RideResponse> list(UUID ownerId) {
        return rides.findAllByOwner_IdOrderByCreatedAtDesc(ownerId).stream()
                .map(RideResponse::from)
                .toList();
    }

    @Transactional
    public RideResponse register(
            UUID ownerId,
            BigDecimal distanceKm,
            PaymentMethod paymentMethod) {
        UserAccount owner = users.findById(ownerId)
                .orElseThrow(InvalidCredentialsException::new);
        BigDecimal baseFare = owner.getBaseFare();
        BigDecimal pricePerKm = owner.getPricePerKm();
        if (baseFare.signum() <= 0 || pricePerKm.signum() <= 0) {
            throw new TariffNotConfiguredException();
        }

        BigDecimal fare = baseFare
                .add(distanceKm.multiply(pricePerKm))
                .setScale(2, RoundingMode.HALF_UP);
        TaxiRide ride = rides.save(new TaxiRide(
                owner,
                distanceKm,
                baseFare,
                pricePerKm,
                fare,
                paymentMethod,
                Instant.now()));
        return RideResponse.from(ride);
    }

    public record RideResponse(
            UUID id,
            BigDecimal distanceKm,
            BigDecimal baseFare,
            BigDecimal pricePerKm,
            BigDecimal fareAmount,
            PaymentMethod paymentMethod,
            Instant createdAt) {

        static RideResponse from(TaxiRide ride) {
            return new RideResponse(
                    ride.getId(),
                    ride.getDistanceKm(),
                    ride.getBaseFareSnapshot(),
                    ride.getPricePerKmSnapshot(),
                    ride.getFareAmount(),
                    ride.getPaymentMethod(),
                    ride.getCreatedAt());
        }
    }
}
