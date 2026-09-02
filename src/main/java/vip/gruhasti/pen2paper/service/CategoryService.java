package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.CategoryRequest;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;
import vip.gruhasti.pen2paper.repository.SubCategoryRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final SubCategoryRepository subCategoryRepository;

    public List<Category> list() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getName))
                .toList();
    }

    public Category create(CategoryRequest req) {
        if (categoryRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists");
        }
        Category category = new Category();
        applyRequest(category, req);
        return categoryRepository.save(category);
    }

    public Category update(String id, CategoryRequest req) {
        Category category = getEntityById(id);
        if (!category.getName().equalsIgnoreCase(req.getName()) && categoryRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists");
        }
        applyRequest(category, req);
        return categoryRepository.save(category);
    }

    public void delete(String id) {
        Category category = getEntityById(id);
        if (productRepository.existsByCategoryId(id) || subCategoryRepository.existsByCategoryId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category is in use by one or more products or sub-categories");
        }
        categoryRepository.delete(category);
    }

    private Category getEntityById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private void applyRequest(Category category, CategoryRequest req) {
        category.setName(req.getName());
        category.setActive(req.isActive());
    }
}
