package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.AdminProductRequest;
import vip.gruhasti.pen2paper.dto.ProductDto;
import vip.gruhasti.pen2paper.dto.VariantDto;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.ProductStatus;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<ProductDto> list(String category, String q) {
        List<Product> products = StringUtils.hasText(category)
                ? productRepository.findByCategory(category)
                : productRepository.findAll();

        return products.stream()
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .filter(p -> !StringUtils.hasText(q) || p.getName().toLowerCase().contains(q.toLowerCase()))
                .map(this::toDto)
                .toList();
    }

    public ProductDto getById(String id) {
        return productRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    public Product getEntityById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    public List<Product> adminList() {
        return productRepository.findAll();
    }

    public Product create(AdminProductRequest req, String adminUserId) {
        Product product = new Product();
        applyRequest(product, req);
        product.setCreatedBy(adminUserId);
        product.setUpdatedBy(adminUserId);
        return productRepository.save(product);
    }

    public Product update(String id, AdminProductRequest req, String adminUserId) {
        Product product = getEntityById(id);
        applyRequest(product, req);
        product.setUpdatedBy(adminUserId);
        return productRepository.save(product);
    }

    public void delete(String id) {
        Product product = getEntityById(id);
        productRepository.delete(product);
    }

    private void applyRequest(Product product, AdminProductRequest req) {
        product.setName(req.getName());
        product.setCategory(req.getCategory());
        product.setTagline(req.getTagline());
        product.setDescription(req.getDescription());
        product.setLongDescription(req.getLongDescription());
        product.setImages(req.getImages());
        product.setVariantLabel(req.getVariantLabel());
        product.setVariants(req.getVariants());
        product.setOriginalPrice(req.getOriginalPrice());
        product.setStockCount(req.getStockCount());
        product.setSpecs(req.getSpecs());
        product.setStatus(req.getStatus());
    }

    private ProductDto toDto(Product p) {
        List<VariantDto> variants = p.getVariants().stream()
                .map(v -> new VariantDto(v.getLabel(), v.getPrice()))
                .toList();
        String image = p.getImages().isEmpty() ? "" : p.getImages().get(0);

        return new ProductDto(
                p.getId(), p.getName(), p.getCategory(), p.getTagline(),
                p.getDescription(), p.getLongDescription(), image,
                p.getVariantLabel(), variants, p.getOriginalPrice(), p.getStockCount(),
                p.getRating(), p.getReviewCount(), p.getSpecs(), p.getReviews()
        );
    }
}
