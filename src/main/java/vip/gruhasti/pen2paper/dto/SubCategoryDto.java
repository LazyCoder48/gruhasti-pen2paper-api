package vip.gruhasti.pen2paper.dto;

public record SubCategoryDto(
        String id,
        String categoryId,
        String categoryName,
        String name,
        boolean active
) {
}
