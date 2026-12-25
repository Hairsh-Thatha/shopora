package com.shopora.admin;

import com.shopora.admin.AdminInventoryController.InventoryItem;
import com.shopora.admin.AdminInventoryController.InventoryMovement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminInventoryService {
    private static final Set<String> INVENTORY_ROLES = Set.of("SUPER_ADMIN", "PRODUCT_MANAGER");
    private final JdbcTemplate jdbc;

    public AdminInventoryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<InventoryItem> inventory(UUID actorId) {
        requireInventoryRole(actorId);
        return jdbc.query(
            """
            SELECT v.id AS variant_id, p.id AS product_id, p.name, v.sku, v.size, v.color, v.style,
                   p.active AS product_active, v.active AS variant_active,
                   COALESCE(i.available_quantity, 0) AS available_quantity,
                   COALESCE(i.reserved_quantity, 0) AS reserved_quantity
            FROM product_variant v
            JOIN product p ON p.id = v.product_id
            LEFT JOIN inventory i ON i.variant_id = v.id
            ORDER BY p.name, v.sku
            """,
            (rs, row) -> new InventoryItem(
                rs.getObject("variant_id", UUID.class), rs.getObject("product_id", UUID.class),
                rs.getString("name"), rs.getString("sku"), rs.getString("size"), rs.getString("color"),
                rs.getString("style"), rs.getBoolean("product_active"), rs.getBoolean("variant_active"),
                rs.getInt("available_quantity"), rs.getInt("reserved_quantity")
            )
        );
    }

    public List<InventoryMovement> history(UUID actorId, UUID variantId, int limit) {
        requireInventoryRole(actorId);
        ensureVariantExists(variantId);
        return jdbc.query(
            """
            SELECT m.id, m.quantity_delta, m.reason, m.admin_note, u.display_name, m.created_at
            FROM inventory_movement m
            LEFT JOIN app_user u ON u.id = m.actor_user_id
            WHERE m.variant_id = ?
            ORDER BY m.created_at DESC
            LIMIT ?
            """,
            (rs, row) -> new InventoryMovement(
                rs.getObject("id", UUID.class), rs.getInt("quantity_delta"), rs.getString("reason"),
                rs.getString("admin_note"), rs.getString("display_name"), rs.getTimestamp("created_at").toInstant()
            ),
            variantId,
            limit
        );
    }

    @Transactional
    public InventoryItem adjust(UUID actorId, UUID variantId, int quantityChange, String note) {
        requireInventoryRole(actorId);
        if (quantityChange == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a quantity greater than zero to add or remove stock.");
        }
        ensureVariantExists(variantId);
        jdbc.update(
            "INSERT INTO inventory (variant_id, available_quantity, reserved_quantity) VALUES (?, 0, 0) ON CONFLICT (variant_id) DO NOTHING",
            variantId
        );
        int available;
        try {
            available = jdbc.queryForObject(
                "SELECT available_quantity FROM inventory WHERE variant_id = ? FOR UPDATE",
                Integer.class,
                variantId
            );
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory row was not found.");
        }
        if ((long) available + quantityChange < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only " + available + " units are available to remove.");
        }
        jdbc.update(
            "UPDATE inventory SET available_quantity = available_quantity + ?, updated_at = now() WHERE variant_id = ?",
            quantityChange,
            variantId
        );
        jdbc.update(
            "INSERT INTO inventory_movement (variant_id, quantity_delta, reason, admin_note, actor_user_id) VALUES (?, ?, ?, ?, ?)",
            variantId,
            quantityChange,
            quantityChange > 0 ? "ADMIN_STOCK_ADD" : "ADMIN_STOCK_REMOVE",
            note == null || note.isBlank() ? null : note.trim(),
            actorId
        );
        return inventory(actorId).stream().filter(item -> item.variantId().equals(variantId)).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product variant was not found."));
    }

    private void ensureVariantExists(UUID variantId) {
        Boolean exists = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM product_variant WHERE id = ?)", Boolean.class, variantId);
        if (!Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product variant was not found.");
        }
    }

    private void requireInventoryRole(UUID userId) {
        List<String> roles = jdbc.query(
            "SELECT r.code FROM user_role ur JOIN app_role r ON r.id = ur.role_id WHERE ur.user_id = ?",
            (rs, row) -> rs.getString("code"),
            userId
        );
        if (roles.stream().noneMatch(INVENTORY_ROLES::contains)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inventory access requires the Product Manager or Super Admin role.");
        }
    }
}
