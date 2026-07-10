package vip.gruhasti.pen2paper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GiftHamperItem {
    private String productId;
    private String name;
    private String variant;
    private double price;
}
