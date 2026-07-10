package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VariantOption {
    private String label;
    private double price;
    private String sku;
    private int stock;
    private boolean giftHamperEligible;
}
