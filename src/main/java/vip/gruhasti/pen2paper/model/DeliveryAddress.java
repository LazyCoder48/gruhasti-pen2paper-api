package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DeliveryAddress {
    private String label;
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String pincode;
}
