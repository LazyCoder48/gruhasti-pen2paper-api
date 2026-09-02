package vip.gruhasti.pen2paper.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    private String name;

    private String brandId;

    @Indexed
    private String categoryId;

    private String subCategoryId;

    private String packageSize;

    private List<String> tagIds = new ArrayList<>();

    private int minimumOrderQuantity = 1;

    private String tagline;
    private String description;
    private String longDescription;

    private List<String> images = new ArrayList<>();

    private String variantLabel;
    private List<VariantOption> variants = new ArrayList<>();

    private Double originalPrice;
    private int stockCount;

    private List<ProductSpec> specs = new ArrayList<>();

    private double rating;
    private int reviewCount;
    private List<ProductReview> reviews = new ArrayList<>();

    @Indexed
    private ProductStatus status = ProductStatus.ACTIVE;

    @CreatedDate
    private Instant createdAt;
    private String createdBy;

    @LastModifiedDate
    private Instant updatedAt;
    private String updatedBy;
}
