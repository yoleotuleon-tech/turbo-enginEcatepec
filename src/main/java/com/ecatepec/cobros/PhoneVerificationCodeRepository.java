package com.ecatepec.cobros;

import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PhoneVerificationCodeRepository
        extends JpaRepository<PhoneVerificationCode, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select code from PhoneVerificationCode code where code.user.id = :userId")
    Optional<PhoneVerificationCode> findByUserIdForUpdate(@Param("userId") UUID userId);

    void deleteByUser_Id(UUID userId);
}
