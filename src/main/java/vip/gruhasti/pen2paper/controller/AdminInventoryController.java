package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.AdjustStockRequest;
import vip.gruhasti.pen2paper.dto.InventoryItemDto;
import vip.gruhasti.pen2paper.service.InventoryService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public List<InventoryItemDto> list() {
        return inventoryService.list();
    }

    @PutMapping("/{productId}")
    public InventoryItemDto adjustStock(@PathVariable String productId, @Valid @RequestBody AdjustStockRequest req) {
        return inventoryService.adjustStock(productId, req.getVariant(), req.getStock());
    }
}
