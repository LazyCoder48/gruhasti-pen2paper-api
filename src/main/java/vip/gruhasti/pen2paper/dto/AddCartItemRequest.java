package vip.gruhasti.pen2paper.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddCartItemRequest {
    @NotBlank
    private String productId;

    @NotBlank
    private String variant;

    @Min(1)
    private int qty = 1;
}
