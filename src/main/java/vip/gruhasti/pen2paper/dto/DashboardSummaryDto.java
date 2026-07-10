package vip.gruhasti.pen2paper.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummaryDto(
        long totalProducts,
        long activeProducts,
        long totalOrders,
        Map<String, Long> ordersByStatus,
        double totalRevenue,
        long lowStockCount,
        long totalGiftHampers,
        List<RecentOrderDto> recentOrders
) {
}
