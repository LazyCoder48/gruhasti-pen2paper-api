package vip.gruhasti.pen2paper.dto;

public record GiftHamperEligibleItemDto(
        String productId,
        String productName,
        String variant,
        double price,
        String image,
        int availableStock
) {
}
