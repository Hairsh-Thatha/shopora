package com.shopora.account;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/profile")
    public CustomerProfile profile(@AuthenticationPrincipal Jwt jwt) {
        return accountService.profile(userId(jwt));
    }

    @PatchMapping("/profile")
    public CustomerProfile updateProfile(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody UpdateProfileRequest request
    ) {
        return accountService.updateProfile(userId(jwt), request.displayName());
    }

    @GetMapping("/orders")
    public List<OrderSummary> orders(@AuthenticationPrincipal Jwt jwt) {
        return accountService.orders(userId(jwt));
    }

    private static UUID userId(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("uid") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to view your account.");
        }
        return UUID.fromString(jwt.getClaimAsString("uid"));
    }

    public record UpdateProfileRequest(@NotBlank @Size(max = 160) String displayName) {}
    public record CustomerProfile(UUID id, String displayName, String email, boolean emailVerified, Instant createdAt, List<String> roles) {}
    public record OrderSummary(
        UUID id,
        String orderNumber,
        String orderStatus,
        String paymentStatus,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt,
        int itemCount
    ) {}
}
