package com.shopora.auth;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates convenience admin accounts only for the explicitly enabled local Docker profile. */
@Component
@Profile("local")
@ConditionalOnProperty(prefix = "app.local-admin-bootstrap", name = "enabled", havingValue = "true")
public class LocalAdminBootstrap implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(LocalAdminBootstrap.class);
    private static final UUID SUPER_ADMIN_ID = UUID.fromString("7f04d5e0-4f86-4c1b-9b05-bc565f46a001");
    private static final UUID PRODUCT_MANAGER_ID = UUID.fromString("7f04d5e0-4f86-4c1b-9b05-bc565f46a002");

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final String superAdminEmail;
    private final String superAdminPassword;
    private final String productManagerEmail;
    private final String productManagerPassword;

    public LocalAdminBootstrap(
        JdbcTemplate jdbc,
        PasswordEncoder passwordEncoder,
        @Value("${app.local-admin-bootstrap.super-admin-email}") String superAdminEmail,
        @Value("${app.local-admin-bootstrap.super-admin-password}") String superAdminPassword,
        @Value("${app.local-admin-bootstrap.product-manager-email}") String productManagerEmail,
        @Value("${app.local-admin-bootstrap.product-manager-password}") String productManagerPassword
    ) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.superAdminEmail = superAdminEmail.trim().toLowerCase();
        this.superAdminPassword = superAdminPassword;
        this.productManagerEmail = productManagerEmail.trim().toLowerCase();
        this.productManagerPassword = productManagerPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createAccountIfMissing(SUPER_ADMIN_ID, superAdminEmail, "Shopora Super Admin", superAdminPassword, "SUPER_ADMIN");
        createAccountIfMissing(PRODUCT_MANAGER_ID, productManagerEmail, "Shopora Product Manager", productManagerPassword, "PRODUCT_MANAGER");
    }

    private void createAccountIfMissing(UUID userId, String email, String name, String password, String role) {
        Boolean exists = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM app_user WHERE email = ?)", Boolean.class, email);
        if (Boolean.TRUE.equals(exists)) {
            LOGGER.info("Local bootstrap account {} already exists; leaving its password and roles unchanged.", email);
            return;
        }
        jdbc.update(
            "INSERT INTO app_user (id, email, display_name, password_hash, email_verified, active) VALUES (?, ?, ?, ?, true, true)",
            userId,
            email,
            name,
            passwordEncoder.encode(password)
        );
        jdbc.update(
            "INSERT INTO user_role (user_id, role_id) SELECT ?, id FROM app_role WHERE code = ?",
            userId,
            role
        );
        LOGGER.info("Created local bootstrap account {} with role {}.", email, role);
    }
}
