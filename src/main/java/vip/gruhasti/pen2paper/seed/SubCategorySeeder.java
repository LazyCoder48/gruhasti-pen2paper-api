package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.model.SubCategory;
import vip.gruhasti.pen2paper.repository.CategoryRepository;
import vip.gruhasti.pen2paper.repository.SubCategoryRepository;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Order(2)
public class SubCategorySeeder implements ApplicationRunner {

    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;

    private static final Map<String, List<String>> SUB_CATEGORIES_BY_CATEGORY = Map.of(
            "Notebooks", List.of("Ruled Notebooks", "Dot Grid Notebooks"),
            "Pens & ink", List.of("Fountain Pens", "Gel Pens"),
            "Art supplies", List.of("Sketch Pads", "Paint Sets"),
            "Planners", List.of("Daily Planners", "Yearly Diaries"),
            "Office", List.of("Desk Organisers", "Stationery Sets")
    );

    @Override
    public void run(ApplicationArguments args) {
        if (subCategoryRepository.count() > 0) {
            return;
        }

        SUB_CATEGORIES_BY_CATEGORY.forEach((categoryName, subCategoryNames) -> {
            Category category = categoryRepository.findByName(categoryName).orElse(null);
            if (category == null) {
                log.warn("Skipping sub-category seed for '{}': category not found", categoryName);
                return;
            }

            subCategoryNames.forEach(name -> {
                SubCategory subCategory = new SubCategory();
                subCategory.setCategoryId(category.getId());
                subCategory.setName(name);
                subCategory.setActive(true);
                subCategoryRepository.save(subCategory);
            });
        });
    }
}
