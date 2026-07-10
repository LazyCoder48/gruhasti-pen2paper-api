package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.PlaceOrderRequest;
import vip.gruhasti.pen2paper.model.Cart;
import vip.gruhasti.pen2paper.model.Order;
import vip.gruhasti.pen2paper.model.OrderItem;
import vip.gruhasti.pen2paper.model.OrderStatus;
import vip.gruhasti.pen2paper.model.OrderStatusEvent;
import vip.gruhasti.pen2paper.model.PaymentMethod;
import vip.gruhasti.pen2paper.model.PaymentStatus;
import vip.gruhasti.pen2paper.repository.CartRepository;
import vip.gruhasti.pen2paper.repository.OrderRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final double FREE_DELIVERY_THRESHOLD = 500;
    private static final double DELIVERY_FEE = 40;
    private static final double COUPON_DISCOUNT_PERCENT = 10;
    private static final String COUPON_CODE = "WELCOME10";

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.PLACED, Set.of(OrderStatus.PACKED, OrderStatus.CANCELLED),
            OrderStatus.PACKED, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.OUT_FOR_DELIVERY, OrderStatus.CANCELLED),
            OrderStatus.OUT_FOR_DELIVERY, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(OrderStatus.RETURN_REQUESTED),
            OrderStatus.RETURN_REQUESTED, Set.of(OrderStatus.RETURNED),
            OrderStatus.RETURNED, Set.of(OrderStatus.REFUNDED),
            OrderStatus.CANCELLED, Set.of(),
            OrderStatus.REFUNDED, Set.of()
    );

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public Order placeOrder(String userId, PlaceOrderRequest req) {
        Cart cart = cartRepository.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty"));

        List<OrderItem> items = cart.getItems().stream().map(ci -> {
            OrderItem item = new OrderItem();
            item.setProductId(ci.getProductId());
            item.setName(ci.getName());
            item.setVariant(ci.getVariant());
            item.setPrice(ci.getPrice());
            item.setQuantity(ci.getQty());
            item.setTotal(ci.getPrice() * ci.getQty());
            item.setHamperItems(ci.getHamperItems());
            return item;
        }).toList();

        double subtotal = items.stream().mapToDouble(OrderItem::getTotal).sum();
        boolean couponApplied = StringUtils.hasText(req.getCouponCode()) && COUPON_CODE.equalsIgnoreCase(req.getCouponCode().trim());
        double discount = couponApplied ? subtotal * COUPON_DISCOUNT_PERCENT / 100 : 0;
        double deliveryFee = subtotal >= FREE_DELIVERY_THRESHOLD ? 0 : DELIVERY_FEE;
        double finalAmount = subtotal - discount + deliveryFee;

        Order order = new Order();
        order.setUserId(userId);
        order.setItems(items);
        order.setSubtotal(subtotal);
        order.setDiscountOffered(discount);
        order.setCouponCode(couponApplied ? COUPON_CODE : null);
        order.setDeliveryFee(deliveryFee);
        order.setFinalAmount(finalAmount);
        order.setPaymentMethod(req.getPaymentMethod());
        order.setDeliveryAddress(req.getDeliveryAddress());
        order.setStatus(OrderStatus.PLACED);
        order.setStatusHistory(new ArrayList<>(List.of(new OrderStatusEvent(OrderStatus.PLACED, Instant.now(), "Order placed"))));
        order.setCreatedBy(userId);

        Order saved = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return saved;
    }

    public List<Order> listMine(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Order getMine(String userId, String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    public List<Order> adminList() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Order adminGet(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    public Order updateStatus(String id, OrderStatus newStatus, String note) {
        Order order = adminGet(id);
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(order.getStatus(), Set.of());
        if (!allowed.contains(newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot move an order from " + order.getStatus() + " to " + newStatus);
        }

        order.setStatus(newStatus);
        order.getStatusHistory().add(new OrderStatusEvent(newStatus, Instant.now(), note));

        if (newStatus == OrderStatus.DELIVERED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }
        if (newStatus == OrderStatus.REFUNDED) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        return orderRepository.save(order);
    }
}
