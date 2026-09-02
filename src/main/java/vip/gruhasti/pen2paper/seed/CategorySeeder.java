package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.repository.CategoryRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(1)
public class CategorySeeder implements ApplicationRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        categoryRepository.saveAll(List.of(
                category("Notebooks"),
                category("Pens & ink"),
                category("Art supplies"),
                category("Planners"),
                category("Office")
        ));
    }

    private Category category(String name) {
        Category category = new Category();
        category.setName(name);
        category.setActive(true);
        return category;
    }
}
