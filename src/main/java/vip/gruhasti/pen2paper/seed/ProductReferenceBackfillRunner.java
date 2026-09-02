package vip.gruhasti.pen2paper.seed;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import vip.gruhasti.pen2paper.model.Brand;
import vip.gruhasti.pen2paper.model.Category;
import vip.gruhasti.pen2paper.repository.BrandRepository;
import vip.gruhasti.pen2paper.repository.CategoryRepository;

import java.util.List;

/**
 * Backfills product documents that predate the brand/category/sub-category/tag lookup rework.
 * Their Java model no longer exposes a "category" field, but pre-existing Mongo documents may
 * still carry it as a leftover string — this reads that raw value directly off the collection
 * and derives categoryId/brandId/minimumOrderQuantity/tagIds from it.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Order(3)
public class ProductReferenceBackfillRunner implements ApplicationRunner {

    private static final String DEFAULT_BRAND = "Gruhasti Basics";

    private final MongoTemplate mongoTemplate;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    public void run(ApplicationArguments args) {
        String defaultBrandId = brandRepository.findByName(DEFAULT_BRAND).map(Brand::getId).orElse(null);
        if (defaultBrandId == null) {
            log.warn("Product reference backfill: default brand '{}' not found, skipping backfill", DEFAULT_BRAND);
            return;
        }

        MongoCollection<Document> col = mongoTemplate.getCollection("products");
        Bson missingCategoryId = Filters.or(Filters.exists("categoryId", false), Filters.eq("categoryId", null));

        int patched = 0;
        for (Document doc : col.find(missingCategoryId)) {
            String legacyCategory = doc.getString("category");
            String resolvedCategoryId = StringUtils.hasText(legacyCategory)
                    ? categoryRepository.findByName(legacyCategory).map(Category::getId).orElse(null)
                    : null;

            if (resolvedCategoryId == null) {
                log.warn("Product reference backfill: could not resolve category '{}' for product {}",
                        legacyCategory, doc.getObjectId("_id"));
                continue;
            }

            Bson update = Updates.combine(
                    Updates.set("categoryId", resolvedCategoryId),
                    Updates.set("brandId", defaultBrandId),
                    Updates.set("minimumOrderQuantity", 1),
                    Updates.set("tagIds", List.of())
            );
            col.updateOne(Filters.eq("_id", doc.getObjectId("_id")), update);
            patched++;
        }

        if (patched > 0) {
            log.info("Product reference backfill: patched {} legacy product(s)", patched);
        }
    }
}
