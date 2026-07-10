package vip.gruhasti.pen2paper.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import vip.gruhasti.pen2paper.model.ProductSpec;
import vip.gruhasti.pen2paper.model.ProductStatus;
import vip.gruhasti.pen2paper.model.VariantOption;

import java.util.List;

@Data
public class AdminProductRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String category;

    private String tagline;
    private String description;
    private String longDescription;

    @NotEmpty
    private List<String> images;

    private String variantLabel;

    @NotEmpty
    @Valid
    private List<VariantOption> variants;

    private Double originalPrice;
    private int stockCount;

    private List<ProductSpec> specs;

    private ProductStatus status = ProductStatus.ACTIVE;
}
