package vip.gruhasti.pen2paper.dto;

import vip.gruhasti.pen2paper.model.ProductSpec;
import vip.gruhasti.pen2paper.model.ProductStatus;
import vip.gruhasti.pen2paper.model.VariantOption;

import java.util.List;

public record AdminProductDto(
        String id,
        String name,
        String brandId,
        String brandName,
        String categoryId,
        String categoryName,
        String subCategoryId,
        String subCategoryName,
        String tagline,
        String description,
        String longDescription,
        List<String> images,
        String variantLabel,
        List<VariantOption> variants,
        Double originalPrice,
        int stockCount,
        List<ProductSpec> specs,
        ProductStatus status,
        double rating,
        int reviewCount,
        String packageSize,
        int minimumOrderQuantity,
        List<String> tagIds,
        List<String> tagNames
) {
}
