package vip.gruhasti.pen2paper.seed;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vip.gruhasti.pen2paper.model.Tag;
import vip.gruhasti.pen2paper.repository.TagRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Order(1)
public class TagSeeder implements ApplicationRunner {

    private final TagRepository tagRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (tagRepository.count() > 0) {
            return;
        }

        tagRepository.saveAll(List.of(
                tag("Bestseller"),
                tag("New Arrival"),
                tag("Eco-Friendly"),
                tag("Premium"),
                tag("On Sale"),
                tag("Back to School")
        ));
    }

    private Tag tag(String name) {
        Tag tag = new Tag();
        tag.setName(name);
        tag.setActive(true);
        return tag;
    }
}
