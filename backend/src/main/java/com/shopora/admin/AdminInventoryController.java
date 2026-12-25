package com.shopora.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/inventory")
public class AdminInventoryController {
    private final AdminInventoryService inventoryService;

    public AdminInventoryController(AdminInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryItem> inventory(@AuthenticationPrincipal Jwt jwt) {
        return inventoryService.inventory(userId(jwt));
    }

    @GetMapping("/{variantId}/history")
    public List<InventoryMovement> history(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID variantId,
        @RequestParam(defaultValue = "30") @Min(1) @Max(100) int limit
    ) {
        return inventoryService.history(userId(jwt), variantId, limit);
    }

    @PostMapping("/{variantId}/adjustments")
    public InventoryItem adjust(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable UUID variantId,
        @Valid @RequestBody StockAdjustment request
    ) {
        return inventoryService.adjust(userId(jwt), variantId, request.quantityChange(), request.note());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("uid"));
    }

    public record StockAdjustment(@Min(-100000) @Max(100000) int quantityChange, @Size(max = 240) String note) {}
    public record InventoryItem(
        UUID variantId,
        UUID productId,
        String productName,
        String sku,
        String size,
        String color,
        String style,
        boolean productActive,
        boolean variantActive,
        int availableQuantity,
        int reservedQuantity
    ) {}
    public record InventoryMovement(UUID id, int quantityChange, String action, String note, String actor, Instant createdAt) {}
}
