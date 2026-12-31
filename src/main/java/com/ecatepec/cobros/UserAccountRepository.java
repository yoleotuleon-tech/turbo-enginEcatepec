package com.ecatepec.cobros;

import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByPhoneNumber(String phoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from UserAccount user where user.phoneNumber = :phoneNumber")
    Optional<UserAccount> findByPhoneNumberForUpdate(@Param("phoneNumber") String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);
}
