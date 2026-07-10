package vip.gruhasti.pen2paper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEvent {
    private OrderStatus status;
    private Instant at;
    private String note;
}
