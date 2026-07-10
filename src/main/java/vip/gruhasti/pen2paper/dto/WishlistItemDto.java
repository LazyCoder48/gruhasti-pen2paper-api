package vip.gruhasti.pen2paper.dto;

import java.time.Instant;

public record WishlistItemDto(
        String productId,
        String name,
        String variant,
        String category,
        String image,
        double price,
        int stockCount,
        Instant addedAt
) {
}
