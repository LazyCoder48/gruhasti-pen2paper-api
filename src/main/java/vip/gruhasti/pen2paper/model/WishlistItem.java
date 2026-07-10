package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
public class WishlistItem {
    private String productId;
    private Instant addedAt;
}
