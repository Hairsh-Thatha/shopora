package com.shopora.auth;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int VERIFICATION_EXPIRY_HOURS = 24;

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final JwtEncoder jwtEncoder;
    private final String frontendUrl;
    private final String mailFrom;
    private final String jwtIssuer;
    private final long accessTokenMinutes;

    public AuthService(
        JdbcTemplate jdbc,
        PasswordEncoder passwordEncoder,
        JavaMailSender mailSender,
        JwtEncoder jwtEncoder,
        @Value("${app.frontend-url}") String frontendUrl,
        @Value("${app.mail-from}") String mailFrom,
        @Value("${app.security.jwt-issuer}") String jwtIssuer,
        @Value("${app.security.access-token-minutes}") long accessTokenMinutes
    ) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.jwtEncoder = jwtEncoder;
        this.frontendUrl = frontendUrl;
        this.mailFrom = mailFrom;
        this.jwtIssuer = jwtIssuer;
        this.accessTokenMinutes = accessTokenMinutes;
    }

    @Transactional
    public void register(String displayName, String email, String password) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Boolean exists = jdbc.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM app_user WHERE email = ?)",
            Boolean.class,
            normalizedEmail
        );
        if (Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        UUID userId = UUID.randomUUID();
        jdbc.update(
            "INSERT INTO app_user (id, email, display_name, password_hash, email_verified) VALUES (?, ?, ?, ?, false)",
            userId,
            normalizedEmail,
            displayName.trim(),
            passwordEncoder.encode(password)
        );
        jdbc.update(
            "INSERT INTO user_role (user_id, role_id) SELECT ?, id FROM app_role WHERE code = 'CUSTOMER'",
            userId
        );

        String rawToken = newVerificationToken();
        jdbc.update(
            "INSERT INTO email_verification_token (token_hash, user_id, expires_at) VALUES (?, ?, ?)",
            sha256(rawToken),
            userId,
            Timestamp.from(Instant.now().plus(VERIFICATION_EXPIRY_HOURS, ChronoUnit.HOURS))
        );
        sendVerificationEmail(normalizedEmail, displayName.trim(), rawToken);
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Verification token is required.");
        }
        UUID userId;
        try {
            userId = jdbc.queryForObject(
                "SELECT user_id FROM email_verification_token WHERE token_hash = ? AND used_at IS NULL AND expires_at > now()",
                UUID.class,
                sha256(rawToken)
            );
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This verification link is invalid or expired.");
        }
        jdbc.update("UPDATE app_user SET email_verified = true, updated_at = now() WHERE id = ?", userId);
        jdbc.update(
            "UPDATE email_verification_token SET used_at = now() WHERE token_hash = ?",
            sha256(rawToken)
        );
    }

    public LoginResult login(String email, String password) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        UserRecord user;
        try {
            user = jdbc.queryForObject(
                "SELECT id, email, display_name, password_hash, email_verified, active FROM app_user WHERE email = ?",
                (resultSet, rowNum) -> new UserRecord(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getString("email"),
                    resultSet.getString("display_name"),
                    resultSet.getString("password_hash"),
                    resultSet.getBoolean("email_verified"),
                    resultSet.getBoolean("active")
                ),
                normalizedEmail
            );
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }

        if (!user.active() || !passwordEncoder.matches(password, user.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }
        if (!user.emailVerified()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verify your email before signing in.");
        }

        Instant now = Instant.now();
        Instant expiresAt = now.plus(accessTokenMinutes, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(jwtIssuer)
            .subject(user.email())
            .issuedAt(now)
            .expiresAt(expiresAt)
            .claim("uid", user.id().toString())
            .claim("name", user.displayName())
            .build();
        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)
        ).getTokenValue();
        return new LoginResult(token, user.email(), user.displayName(), accessTokenMinutes * 60);
    }

    private void sendVerificationEmail(String email, String displayName, String token) {
        String verificationUrl = frontendUrl + "/verify-email?token=" + token;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(email);
        message.setSubject("Verify your Shopora email");
        message.setText(
            "Hi " + displayName + ",\n\n"
                + "Verify your Shopora email by opening this link within 24 hours:\n"
                + verificationUrl + "\n\n"
                + "If you did not create this account, you can ignore this message."
        );
        mailSender.send(message);
    }

    private static String newVerificationToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(hash.length * 2);
            for (byte item : hash) {
                result.append(String.format("%02x", item));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    private record UserRecord(UUID id, String email, String displayName, String passwordHash, boolean emailVerified, boolean active) {}
    public record LoginResult(String accessToken, String email, String displayName, long expiresInSeconds) {}
}
