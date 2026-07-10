package vip.gruhasti.pen2paper.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vip.gruhasti.pen2paper.model.Product;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategory(String category);
}
