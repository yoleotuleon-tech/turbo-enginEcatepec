package com.ecatepec.cobros;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(authService.register(request.phoneNumber(), request.password()));
    }

    @PostMapping("/verify")
    public Map<String, String> verify(@Valid @RequestBody VerificationRequest request) {
        return authService.verifyPhoneNumber(request.phoneNumber(), request.code());
    }

    @PostMapping("/resend-code")
    public Map<String, String> resendCode(@Valid @RequestBody ResendCodeRequest request) {
        return authService.resendVerificationCode(request.phoneNumber());
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.phoneNumber(), request.password()).asResponse();
    }

    public record RegisterRequest(
            @NotBlank
            @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
            @Size(max = 16) String phoneNumber,
            @NotBlank @Size(min = 12, max = 72) String password) {
    }

    public record LoginRequest(
            @NotBlank
            @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
            @Size(max = 16) String phoneNumber,
            @NotBlank @Size(max = 72) String password) {
    }

    public record VerificationRequest(
            @NotBlank
            @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
            @Size(max = 16) String phoneNumber,
            @NotBlank @Pattern(regexp = "[0-9]{6}") String code) {
    }

    public record ResendCodeRequest(
            @NotBlank
            @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
            @Size(max = 16) String phoneNumber) {
    }
}
