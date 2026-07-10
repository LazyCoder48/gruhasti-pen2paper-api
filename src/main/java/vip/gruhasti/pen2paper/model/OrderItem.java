package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class OrderItem {
    private String productId;
    private String name;
    private String variant;
    private double price;
    private int quantity;
    private double total;

    /** Populated only for a gift-hamper line item: the products bundled into this hamper. */
    private List<GiftHamperItem> hamperItems = new ArrayList<>();
}
