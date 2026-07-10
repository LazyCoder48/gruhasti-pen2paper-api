package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.InventoryItemDto;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.VariantOption;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;

    public List<InventoryItemDto> list() {
        return productRepository.findAll().stream()
                .flatMap(p -> p.getVariants().stream().map(v -> toDto(p, v)))
                .sorted(Comparator.comparingInt(InventoryItemDto::stock))
                .toList();
    }

    public InventoryItemDto adjustStock(String productId, String variantLabel, int newStock) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        VariantOption variant = product.getVariants().stream()
                .filter(v -> v.getLabel().equals(variantLabel))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Variant not found"));

        variant.setStock(Math.max(0, newStock));
        productRepository.save(product);
        return toDto(product, variant);
    }

    private InventoryItemDto toDto(Product product, VariantOption v) {
        return new InventoryItemDto(product.getId(), product.getName(), v.getLabel(), v.getPrice(), v.getStock(), v.getSku());
    }
}
