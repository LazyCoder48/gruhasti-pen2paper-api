package vip.gruhasti.pen2paper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private String id;
    private String productId;
    private String name;
    private String variant;
    private double price;
    private int qty;
    private String image;
    private String category;

    /** Populated only for a gift-hamper line item: the products bundled into this hamper. */
    private List<GiftHamperItem> hamperItems = new ArrayList<>();
}
