package vip.gruhasti.pen2paper.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import vip.gruhasti.pen2paper.model.DeliveryAddress;
import vip.gruhasti.pen2paper.model.PaymentMethod;

@Data
public class PlaceOrderRequest {
    @NotNull
    private PaymentMethod paymentMethod;

    @NotNull
    @Valid
    private DeliveryAddress deliveryAddress;

    private String couponCode;
}
