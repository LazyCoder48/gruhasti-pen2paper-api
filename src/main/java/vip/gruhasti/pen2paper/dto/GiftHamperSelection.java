package vip.gruhasti.pen2paper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GiftHamperSelection {
    @NotBlank
    private String productId;

    @NotBlank
    private String variant;
}
