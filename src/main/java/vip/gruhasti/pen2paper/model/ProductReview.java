package vip.gruhasti.pen2paper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductReview {
    private String initials;
    private String name;
    private int rating;
    private String comment;
}
