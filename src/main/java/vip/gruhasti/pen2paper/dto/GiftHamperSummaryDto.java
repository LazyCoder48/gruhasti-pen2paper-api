package vip.gruhasti.pen2paper.dto;

import vip.gruhasti.pen2paper.model.GiftHamperItem;

import java.time.Instant;
import java.util.List;

public record GiftHamperSummaryDto(
        String id,
        List<GiftHamperItem> items,
        int quantity,
        int inCartQuantity,
        double totalPrice,
        Instant createdAt
) {
}
