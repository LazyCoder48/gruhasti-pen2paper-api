package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.Brand;
import vip.gruhasti.pen2paper.repository.BrandRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(1)
public class BrandSeeder implements ApplicationRunner {

    private final BrandRepository brandRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (brandRepository.count() > 0) {
            return;
        }

        brandRepository.saveAll(List.of(
                brand("Gruhasti Basics"),
                brand("Classmate"),
                brand("Parker"),
                brand("Camlin")
        ));
    }

    private Brand brand(String name) {
        Brand brand = new Brand();
        brand.setName(name);
        brand.setActive(true);
        return brand;
    }
}
