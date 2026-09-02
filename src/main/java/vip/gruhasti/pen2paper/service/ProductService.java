package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.AdminProductDto;
import vip.gruhasti.pen2paper.dto.AdminProductRequest;
import vip.gruhasti.pen2paper.dto.ProductDto;
import vip.gruhasti.pen2paper.dto.VariantDto;
import vip.gruhasti.pen2paper.model.Brand;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.model.Product;
import vip.gruhasti.pen2paper.model.ProductStatus;
import vip.gruhasti.pen2paper.model.SubCategory;
import vip.gruhasti.pen2paper.model.Tag;
import vip.gruhasti.pen2paper.repository.BrandRepository;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;
import vip.gruhasti.pen2paper.repository.SubCategoryRepository;
import vip.gruhasti.pen2paper.repository.TagRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final TagRepository tagRepository;
    private final ProductNotificationService productNotificationService;

    public List<ProductDto> list(String category, String q) {
        List<Product> products;
        if (StringUtils.hasText(category)) {
            products = categoryRepository.findByName(category)
                    .map(c -> productRepository.findByCategoryId(c.getId()))
                    .orElseGet(List::of);
        } else {
            products = productRepository.findAll();
        }

        Map<String, String> brandNames = brandNames();
        Map<String, String> categoryNames = categoryNames();
        Map<String, String> subCategoryNames = subCategoryNames();
        Map<String, String> tagNames = tagNames();

        return products.stream()
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .filter(p -> !StringUtils.hasText(q) || p.getName().toLowerCase().contains(q.toLowerCase()))
                .map(p -> toDto(p, brandNames, categoryNames, subCategoryNames, tagNames))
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

    public List<AdminProductDto> adminList() {
        List<Product> products = productRepository.findAll();

        Map<String, String> brandNames = brandNames();
        Map<String, String> categoryNames = categoryNames();
        Map<String, String> subCategoryNames = subCategoryNames();
        Map<String, String> tagNames = tagNames();

        return products.stream()
                .map(p -> toAdminDto(p, brandNames, categoryNames, subCategoryNames, tagNames))
                .toList();
    }

    public AdminProductDto adminGetById(String id) {
        return toAdminDto(getEntityById(id));
    }

    public AdminProductDto create(AdminProductRequest req, String adminUserId) {
        Product product = new Product();
        applyRequest(product, req);
        product.setCreatedBy(adminUserId);
        product.setUpdatedBy(adminUserId);
        Product saved = productRepository.save(product);
        productNotificationService.notifyCustomersOfNewProduct(saved);
        return toAdminDto(saved);
    }

    public AdminProductDto update(String id, AdminProductRequest req, String adminUserId) {
        Product product = getEntityById(id);
        applyRequest(product, req);
        product.setUpdatedBy(adminUserId);
        Product saved = productRepository.save(product);
        return toAdminDto(saved);
    }

    public void delete(String id) {
        Product product = getEntityById(id);
        productRepository.delete(product);
    }

    private void applyRequest(Product product, AdminProductRequest req) {
        if (!brandRepository.existsById(req.getBrandId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found");
        }
        if (!categoryRepository.existsById(req.getCategoryId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found");
        }
        if (StringUtils.hasText(req.getSubCategoryId())) {
            SubCategory subCategory = subCategoryRepository.findById(req.getSubCategoryId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sub-category not found"));
            if (!subCategory.getCategoryId().equals(req.getCategoryId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sub-category does not belong to the selected category");
            }
        }
        if (req.getTagIds() != null && !req.getTagIds().isEmpty()) {
            for (String tagId : req.getTagIds()) {
                if (!tagRepository.existsById(tagId)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more tags not found");
                }
            }
        }

        product.setName(req.getName());
        product.setBrandId(req.getBrandId());
        product.setCategoryId(req.getCategoryId());
        product.setSubCategoryId(StringUtils.hasText(req.getSubCategoryId()) ? req.getSubCategoryId() : null);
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
        product.setPackageSize(req.getPackageSize());
        product.setMinimumOrderQuantity(req.getMinimumOrderQuantity());
        product.setTagIds(req.getTagIds() != null ? req.getTagIds() : new ArrayList<>());
    }

    private ProductDto toDto(Product p) {
        return toDto(p, brandNames(), categoryNames(), subCategoryNames(), tagNames());
    }

    private ProductDto toDto(Product p, Map<String, String> brandNames, Map<String, String> categoryNames,
                              Map<String, String> subCategoryNames, Map<String, String> tagNames) {
        List<VariantDto> variants = p.getVariants().stream()
                .map(v -> new VariantDto(v.getLabel(), v.getPrice()))
                .toList();
        String image = p.getImages().isEmpty() ? "" : p.getImages().get(0);
        List<String> tags = p.getTagIds() == null ? List.of() : p.getTagIds().stream()
                .map(tagNames::get)
                .filter(Objects::nonNull)
                .toList();

        return new ProductDto(
                p.getId(), p.getName(),
                p.getCategoryId() != null ? categoryNames.get(p.getCategoryId()) : null,
                p.getBrandId() != null ? brandNames.get(p.getBrandId()) : null,
                p.getSubCategoryId() != null ? subCategoryNames.get(p.getSubCategoryId()) : null,
                p.getTagline(), p.getDescription(), p.getLongDescription(), image,
                p.getVariantLabel(), variants, p.getOriginalPrice(), p.getStockCount(),
                p.getRating(), p.getReviewCount(), p.getSpecs(), p.getReviews(),
                p.getPackageSize(), p.getMinimumOrderQuantity(), tags
        );
    }

    private AdminProductDto toAdminDto(Product p) {
        return toAdminDto(p, brandNames(), categoryNames(), subCategoryNames(), tagNames());
    }

    private AdminProductDto toAdminDto(Product p, Map<String, String> brandNames, Map<String, String> categoryNames,
                                        Map<String, String> subCategoryNames, Map<String, String> tagNames) {
        List<String> tagIds = p.getTagIds() == null ? List.of() : p.getTagIds();
        List<String> tagNamesResolved = tagIds.stream()
                .map(tagNames::get)
                .filter(Objects::nonNull)
                .toList();

        return new AdminProductDto(
                p.getId(), p.getName(),
                p.getBrandId(), p.getBrandId() != null ? brandNames.get(p.getBrandId()) : null,
                p.getCategoryId(), p.getCategoryId() != null ? categoryNames.get(p.getCategoryId()) : null,
                p.getSubCategoryId(), p.getSubCategoryId() != null ? subCategoryNames.get(p.getSubCategoryId()) : null,
                p.getTagline(), p.getDescription(), p.getLongDescription(), p.getImages(),
                p.getVariantLabel(), p.getVariants(), p.getOriginalPrice(), p.getStockCount(),
                p.getSpecs(), p.getStatus(), p.getRating(), p.getReviewCount(),
                p.getPackageSize(), p.getMinimumOrderQuantity(), tagIds, tagNamesResolved
        );
    }

    private Map<String, String> brandNames() {
        return brandRepository.findAll().stream()
                .collect(Collectors.toMap(Brand::getId, Brand::getName));
    }

    private Map<String, String> categoryNames() {
        return categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private Map<String, String> subCategoryNames() {
        return subCategoryRepository.findAll().stream()
                .collect(Collectors.toMap(SubCategory::getId, SubCategory::getName));
    }

    private Map<String, String> tagNames() {
        return tagRepository.findAll().stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getName));
    }
}
