package vip.gruhasti.pen2paper.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import vip.gruhasti.pen2paper.model.OrderStatus;

@Data
public class UpdateOrderStatusRequest {
    @NotNull
    private OrderStatus status;

    private String note;
}
