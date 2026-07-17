package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    @Indexed
    private String userId;

    /**
     * Email address of the customer who placed the order, captured from the JWT's
     * {@code email} claim at placement time (this app has no local User model to look it up
     * from later). Used to address the order-placed and order-status-update notifications.
     */
    private String customerEmail;

    private List<OrderItem> items = new ArrayList<>();

    private double subtotal;
    private double discountOffered;
    private String couponCode;
    private double deliveryFee;
    private double finalAmount;

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    private String paymentRef;

    private DeliveryAddress deliveryAddress;

    @Indexed
    private OrderStatus status = OrderStatus.PLACED;
    private List<OrderStatusEvent> statusHistory = new ArrayList<>();

    @CreatedDate
    private Instant createdAt;
    private String createdBy;

    @LastModifiedDate
    private Instant updatedAt;
}
