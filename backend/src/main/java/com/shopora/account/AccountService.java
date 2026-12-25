package com.shopora.account;

import com.shopora.account.AccountController.CustomerProfile;
import com.shopora.account.AccountController.OrderSummary;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final JdbcTemplate jdbc;

    public AccountService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public CustomerProfile profile(UUID userId) {
        try {
            CustomerProfile profile = jdbc.queryForObject(
                "SELECT id, display_name, email, email_verified, created_at FROM app_user WHERE id = ? AND active = true",
                (resultSet, rowNum) -> new CustomerProfile(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getString("display_name"),
                    resultSet.getString("email"),
                    resultSet.getBoolean("email_verified"),
                    resultSet.getTimestamp("created_at").toInstant(),
                    List.of()
                ),
                userId
            );
            List<String> roles = jdbc.query(
                "SELECT r.code FROM user_role ur JOIN app_role r ON r.id = ur.role_id WHERE ur.user_id = ? ORDER BY r.code",
                (rs, rowNum) -> rs.getString("code"),
                userId
            );
            return new CustomerProfile(profile.id(), profile.displayName(), profile.email(), profile.emailVerified(), profile.createdAt(), roles);
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile was not found.");
        }
    }

    @Transactional
    public CustomerProfile updateProfile(UUID userId, String displayName) {
        int updated = jdbc.update(
            "UPDATE app_user SET display_name = ?, updated_at = now() WHERE id = ? AND active = true",
            displayName.trim(),
            userId
        );
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile was not found.");
        }
        return profile(userId);
    }

    public List<OrderSummary> orders(UUID userId) {
        return jdbc.query(
            """
            SELECT o.id, o.order_number, o.order_status, o.payment_status, o.total_amount,
                   o.currency, o.created_at, COALESCE(SUM(i.quantity), 0) AS item_count
            FROM customer_order o
            LEFT JOIN customer_order_item i ON i.order_id = o.id
            WHERE o.user_id = ?
            GROUP BY o.id
            ORDER BY o.created_at DESC
            """,
            (resultSet, rowNum) -> new OrderSummary(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("order_number"),
                resultSet.getString("order_status"),
                resultSet.getString("payment_status"),
                resultSet.getBigDecimal("total_amount"),
                resultSet.getString("currency"),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getInt("item_count")
            ),
            userId
        );
    }
}
