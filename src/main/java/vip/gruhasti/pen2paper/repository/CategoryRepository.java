package vip.gruhasti.pen2paper.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vip.gruhasti.pen2paper.model.Category;

import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category> findByName(String name);

    boolean existsByNameIgnoreCase(String name);
}
