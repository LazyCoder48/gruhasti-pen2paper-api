package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.SubCategoryDto;
import vip.gruhasti.pen2paper.dto.SubCategoryRequest;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.model.SubCategory;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;
import vip.gruhasti.pen2paper.repository.SubCategoryRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubCategoryService {

    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public List<SubCategoryDto> list(String categoryIdFilter) {
        List<SubCategory> subCategories = StringUtils.hasText(categoryIdFilter)
                ? subCategoryRepository.findByCategoryId(categoryIdFilter)
                : subCategoryRepository.findAll();

        Map<String, String> categoryNamesById = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        return subCategories.stream()
                .map(sub -> toDto(sub, categoryNamesById))
                .toList();
    }

    public SubCategoryDto create(SubCategoryRequest req) {
        validateCategoryExists(req.getCategoryId());
        validateNameUnique(req.getCategoryId(), req.getName(), null);

        SubCategory subCategory = new SubCategory();
        applyRequest(subCategory, req);
        SubCategory saved = subCategoryRepository.save(subCategory);
        return toDto(saved, categoryNameLookup(saved.getCategoryId()));
    }

    public SubCategoryDto update(String id, SubCategoryRequest req) {
        SubCategory subCategory = getEntityById(id);
        validateCategoryExists(req.getCategoryId());
        validateNameUnique(req.getCategoryId(), req.getName(), id);

        applyRequest(subCategory, req);
        SubCategory saved = subCategoryRepository.save(subCategory);
        return toDto(saved, categoryNameLookup(saved.getCategoryId()));
    }

    public void delete(String id) {
        SubCategory subCategory = getEntityById(id);
        if (productRepository.existsBySubCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sub-category is in use by one or more products");
        }
        subCategoryRepository.delete(subCategory);
    }

    private SubCategory getEntityById(String id) {
        return subCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sub-category not found"));
    }

    private void validateCategoryExists(String categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found");
        }
    }

    private void validateNameUnique(String categoryId, String name, String excludingId) {
        boolean exists = excludingId == null
                ? subCategoryRepository.existsByCategoryIdAndNameIgnoreCase(categoryId, name)
                : subCategoryRepository.findByCategoryId(categoryId).stream()
                        .anyMatch(sub -> !sub.getId().equals(excludingId) && sub.getName().equalsIgnoreCase(name));

        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sub-category name already exists in this category");
        }
    }

    private void applyRequest(SubCategory subCategory, SubCategoryRequest req) {
        subCategory.setCategoryId(req.getCategoryId());
        subCategory.setName(req.getName());
        subCategory.setActive(req.isActive());
    }

    private Map<String, String> categoryNameLookup(String categoryId) {
        return categoryRepository.findById(categoryId)
                .map(category -> Map.of(categoryId, category.getName()))
                .orElseGet(Map::of);
    }

    private SubCategoryDto toDto(SubCategory sub, Map<String, String> categoryNamesById) {
        return new SubCategoryDto(
                sub.getId(),
                sub.getCategoryId(),
                categoryNamesById.get(sub.getCategoryId()),
                sub.getName(),
                sub.isActive()
        );
    }
}
