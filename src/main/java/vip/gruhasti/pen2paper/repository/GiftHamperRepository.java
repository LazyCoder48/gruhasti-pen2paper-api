package vip.gruhasti.pen2paper.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import vip.gruhasti.pen2paper.model.GiftHamper;

import java.util.List;

public interface GiftHamperRepository extends MongoRepository<GiftHamper, String> {
    List<GiftHamper> findByUserIdOrderByCreatedAtDesc(String userId);
}
