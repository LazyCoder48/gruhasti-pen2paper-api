package vip.gruhasti.pen2paper.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BrandRequest {
    @NotBlank
    private String name;

    private boolean active = true;
}
