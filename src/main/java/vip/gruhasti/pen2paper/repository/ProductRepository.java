package vip.gruhasti.pen2paper.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vip.gruhasti.pen2paper.model.Product;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategoryId(String categoryId);

    boolean existsByTagIdsContaining(String tagId);

    boolean existsBySubCategoryId(String subCategoryId);

    boolean existsByBrandId(String brandId);

    boolean existsByCategoryId(String categoryId);
}
