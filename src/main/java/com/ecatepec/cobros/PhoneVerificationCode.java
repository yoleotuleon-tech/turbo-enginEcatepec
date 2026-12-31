package com.ecatepec.cobros;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "phone_verification_codes")
public class PhoneVerificationCode {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserAccount user;

    @Column(name = "code_hash", nullable = false, length = 100)
    private String codeHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "sends_in_window", nullable = false)
    private int sendsInWindow;

    @Column(name = "send_window_started_at", nullable = false)
    private Instant sendWindowStartedAt;

    @Column(name = "sends_in_day", nullable = false)
    private int sendsInDay;

    @Column(name = "send_day_started_at", nullable = false)
    private Instant sendDayStartedAt;

    @Column(name = "last_sent_at", nullable = false)
    private Instant lastSentAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PhoneVerificationCode() {
    }

    public PhoneVerificationCode(
            UserAccount user,
            String codeHash,
            Instant expiresAt,
            Instant createdAt) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.sendWindowStartedAt = createdAt;
        this.sendDayStartedAt = createdAt;
        this.lastSentAt = createdAt;
        this.createdAt = createdAt;
        this.sendsInWindow = 1;
        this.sendsInDay = 1;
    }

    public boolean canResend(Instant now) {
        if (!sendWindowStartedAt.plus(Duration.ofHours(1)).isAfter(now)) {
            sendWindowStartedAt = now;
            sendsInWindow = 0;
        }
        if (!sendDayStartedAt.plus(Duration.ofDays(1)).isAfter(now)) {
            sendDayStartedAt = now;
            sendsInDay = 0;
        }
        return sendsInWindow < 5
                && sendsInDay < 10
                && !lastSentAt.plus(Duration.ofMinutes(1)).isAfter(now);
    }

    public void resend(String codeHash, Instant expiresAt, Instant sentAt) {
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.failedAttempts = 0;
        this.lastSentAt = sentAt;
        this.sendsInWindow++;
        this.sendsInDay++;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void recordFailedAttempt() {
        failedAttempts++;
    }
}
