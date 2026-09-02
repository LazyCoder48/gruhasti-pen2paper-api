package vip.gruhasti.pen2paper.dto;

import vip.gruhasti.pen2paper.model.ProductReview;
import vip.gruhasti.pen2paper.model.ProductSpec;

import java.util.List;

public record ProductDto(
        String id,
        String name,
        String category,
        String brand,
        String subCategory,
        String tagline,
        String description,
        String longDescription,
        String image,
        String variantLabel,
        List<VariantDto> variants,
        Double originalPrice,
        int stockCount,
        double rating,
        int reviewCount,
        List<ProductSpec> specs,
        List<ProductReview> reviews,
        String packageSize,
        int minimumOrderQuantity,
        List<String> tags
) {
}
