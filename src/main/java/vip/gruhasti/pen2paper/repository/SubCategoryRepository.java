package vip.gruhasti.pen2paper.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vip.gruhasti.pen2paper.model.SubCategory;

import java.util.List;

public interface SubCategoryRepository extends MongoRepository<SubCategory, String> {
    List<SubCategory> findByCategoryId(String categoryId);

    boolean existsByCategoryIdAndNameIgnoreCase(String categoryId, String name);

    boolean existsByCategoryId(String categoryId);
}
