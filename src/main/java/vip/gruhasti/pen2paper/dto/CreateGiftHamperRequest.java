package vip.gruhasti.pen2paper.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateGiftHamperRequest {
    @NotEmpty
    @Valid
    private List<GiftHamperSelection> items;

    @Min(1)
    private int quantity = 1;
}
