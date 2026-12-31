package com.ecatepec.cobros;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxiRideRepository extends JpaRepository<TaxiRide, UUID> {
    List<TaxiRide> findAllByOwner_IdOrderByCreatedAtDesc(UUID ownerId);
}
