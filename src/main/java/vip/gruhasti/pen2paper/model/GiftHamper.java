package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "gift_hampers")
public class GiftHamper {

    @Id
    private String id;

    @Indexed
    private String userId;

    private List<GiftHamperItem> items = new ArrayList<>();

    private int quantity;
    private double totalPrice;

    @CreatedDate
    private Instant createdAt;
    private String createdBy;
}
