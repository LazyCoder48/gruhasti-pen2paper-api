package vip.gruhasti.pen2paper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubCategoryRequest {
    @NotBlank
    private String categoryId;

    @NotBlank
    private String name;

    private boolean active = true;
}
