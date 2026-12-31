package com.ecatepec.cobros;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "taxi_rides")
public class TaxiRide {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserAccount owner;

    @Column(name = "distance_km", nullable = false, precision = 9, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "base_fare_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseFareSnapshot;

    @Column(name = "price_per_km_snapshot", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerKmSnapshot;

    @Column(name = "fare_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal fareAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TaxiRide() {
    }

    public TaxiRide(
            UserAccount owner,
            BigDecimal distanceKm,
            BigDecimal baseFareSnapshot,
            BigDecimal pricePerKmSnapshot,
            BigDecimal fareAmount,
            PaymentMethod paymentMethod,
            Instant createdAt) {
        this.id = UUID.randomUUID();
        this.owner = owner;
        this.distanceKm = distanceKm;
        this.baseFareSnapshot = baseFareSnapshot;
        this.pricePerKmSnapshot = pricePerKmSnapshot;
        this.fareAmount = fareAmount;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UserAccount getOwner() {
        return owner;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public BigDecimal getBaseFareSnapshot() {
        return baseFareSnapshot;
    }

    public BigDecimal getPricePerKmSnapshot() {
        return pricePerKmSnapshot;
    }

    public BigDecimal getFareAmount() {
        return fareAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
