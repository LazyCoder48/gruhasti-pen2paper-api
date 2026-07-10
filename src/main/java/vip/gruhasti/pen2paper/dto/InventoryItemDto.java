package vip.gruhasti.pen2paper.dto;

public record InventoryItemDto(
        String productId,
        String productName,
        String variant,
        double price,
        int stock,
        String sku
) {
}
