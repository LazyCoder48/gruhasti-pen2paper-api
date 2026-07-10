package vip.gruhasti.pen2paper.dto;

import java.time.Instant;

public record RecentOrderDto(
        String id,
        String userId,
        double finalAmount,
        String status,
        Instant createdAt
) {
}
