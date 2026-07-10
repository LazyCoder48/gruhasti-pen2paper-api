package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vip.gruhasti.pen2paper.dto.DashboardSummaryDto;
import vip.gruhasti.pen2paper.dto.RecentOrderDto;
import vip.gruhasti.pen2paper.model.Order;
import vip.gruhasti.pen2paper.model.OrderStatus;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.ProductStatus;
import vip.gruhasti.pen2paper.repository.GiftHamperRepository;
import vip.gruhasti.pen2paper.repository.OrderRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 5;
    private static final int RECENT_ORDERS_LIMIT = 5;

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final GiftHamperRepository giftHamperRepository;

    public DashboardSummaryDto summary() {
        List<Product> products = productRepository.findAll();
        List<Order> orders = orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        long activeProducts = products.stream().filter(p -> p.getStatus() == ProductStatus.ACTIVE).count();

        long lowStockCount = products.stream()
                .flatMap(p -> p.getVariants().stream())
                .filter(v -> v.getStock() <= LOW_STOCK_THRESHOLD)
                .count();

        Map<String, Long> ordersByStatus = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting()));

        double totalRevenue = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED && o.getStatus() != OrderStatus.REFUNDED)
                .mapToDouble(Order::getFinalAmount)
                .sum();

        List<RecentOrderDto> recentOrders = orders.stream()
                .limit(RECENT_ORDERS_LIMIT)
                .map(o -> new RecentOrderDto(o.getId(), o.getUserId(), o.getFinalAmount(), o.getStatus().name(), o.getCreatedAt()))
                .toList();

        return new DashboardSummaryDto(products.size(), activeProducts, orders.size(), ordersByStatus, totalRevenue,
                lowStockCount, giftHamperRepository.count(), recentOrders);
    }
}
