package com.ecatepec.cobros;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Duration CODE_LIFETIME = Duration.ofMinutes(10);
    private static final int BCRYPT_MAX_BYTES = 72;
    private static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserAccountRepository users;
    private final PhoneVerificationCodeRepository verificationCodes;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final SmsVerificationSender smsSender;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserAccountRepository users,
            PhoneVerificationCodeRepository verificationCodes,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            SmsVerificationSender smsSender) {
        this.users = users;
        this.verificationCodes = verificationCodes;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.smsSender = smsSender;
    }

    @Transactional
    public Map<String, String> register(String phoneNumber, String password) {
        requireSmsConfiguration();
        String normalizedPhone = normalizePhone(phoneNumber);
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new InvalidPasswordException();
        }

        UserAccount user = users.findByPhoneNumberForUpdate(normalizedPhone).orElse(null);
        if (user == null) {
            user = users.save(new UserAccount(
                    normalizedPhone,
                    passwordEncoder.encode(password),
                    Instant.now()));
            sendVerificationCode(user, Instant.now());
        } else if (user.getVerifiedAt() == null) {
            sendVerificationCode(user, Instant.now());
        }

        return registrationMessage();
    }

    @Transactional
    public Map<String, String> resendVerificationCode(String phoneNumber) {
        requireSmsConfiguration();
        users.findByPhoneNumberForUpdate(normalizePhone(phoneNumber))
                .filter(user -> user.getVerifiedAt() == null)
                .ifPresent(user -> sendVerificationCode(user, Instant.now()));
        return registrationMessage();
    }

    @Transactional(noRollbackFor = InvalidVerificationCodeException.class)
    public Map<String, String> verifyPhoneNumber(String phoneNumber, String code) {
        String normalizedPhone = normalizePhone(phoneNumber);
        UserAccount user = users.findByPhoneNumber(normalizedPhone)
                .orElseThrow(InvalidVerificationCodeException::new);
        if (user.getVerifiedAt() != null) {
            return Map.of("message", "Tu número ya está verificado. Ya puedes iniciar sesión.");
        }

        PhoneVerificationCode verificationCode = verificationCodes
                .findByUserIdForUpdate(user.getId())
                .filter(candidate -> candidate.getExpiresAt().isAfter(Instant.now()))
                .filter(candidate -> candidate.getFailedAttempts() < MAX_FAILED_ATTEMPTS)
                .orElseThrow(InvalidVerificationCodeException::new);

        if (!passwordEncoder.matches(code, verificationCode.getCodeHash())) {
            verificationCode.recordFailedAttempt();
            verificationCodes.save(verificationCode);
            throw new InvalidVerificationCodeException();
        }

        user.verify(Instant.now());
        verificationCodes.delete(verificationCode);
        return Map.of("message", "Número verificado. Ya puedes iniciar sesión.");
    }

    @Transactional(readOnly = true)
    public JwtTokenService.Token login(String phoneNumber, String password) {
        UserAccount user = users.findByPhoneNumber(normalizePhone(phoneNumber))
                .filter(account -> passwordEncoder.matches(password, account.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        if (user.getVerifiedAt() == null) {
            throw new PhoneNotVerifiedException();
        }

        return jwtTokenService.createToken(user);
    }

    private void sendVerificationCode(UserAccount user, Instant now) {
        PhoneVerificationCode verificationCode = verificationCodes
                .findByUserIdForUpdate(user.getId())
                .orElse(null);
        if (verificationCode != null && !verificationCode.canResend(now)) {
            return;
        }

        String rawCode = createVerificationCode();

        if (verificationCode == null) {
            verificationCode = new PhoneVerificationCode(
                    user,
                    passwordEncoder.encode(rawCode),
                    now.plus(CODE_LIFETIME),
                    now);
        } else {
            verificationCode.resend(
                    passwordEncoder.encode(rawCode),
                    now.plus(CODE_LIFETIME),
                    now);
        }

        verificationCodes.save(verificationCode);
        smsSender.sendVerificationCode(user.getPhoneNumber(), rawCode);
    }

    private String createVerificationCode() {
        return String.format(Locale.ROOT, "%06d", secureRandom.nextInt(1_000_000));
    }

    private String normalizePhone(String phoneNumber) {
        return phoneNumber.trim();
    }

    private void requireSmsConfiguration() {
        if (!smsSender.isConfigured()) {
            throw new SmsServiceUnavailableException();
        }
    }

    private Map<String, String> registrationMessage() {
        return Map.of(
                "message",
                "Si el número puede registrarse, enviaremos un código por SMS para activarlo.");
    }
}
