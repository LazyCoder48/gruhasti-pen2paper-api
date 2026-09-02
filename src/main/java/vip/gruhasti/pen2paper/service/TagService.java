package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.TagRequest;
import vip.gruhasti.pen2paper.model.Tag;
import vip.gruhasti.pen2paper.repository.ProductRepository;
import vip.gruhasti.pen2paper.repository.TagRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;
    private final ProductRepository productRepository;

    public List<Tag> list() {
        return tagRepository.findAll().stream()
                .sorted(Comparator.comparing(Tag::getName))
                .toList();
    }

    public Tag create(TagRequest req) {
        if (tagRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag name already exists");
        }

        Tag tag = new Tag();
        tag.setName(req.getName());
        tag.setActive(req.isActive());
        return tagRepository.save(tag);
    }

    public Tag update(String id, TagRequest req) {
        Tag tag = getEntityById(id);

        if (!tag.getName().equalsIgnoreCase(req.getName()) && tagRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag name already exists");
        }

        tag.setName(req.getName());
        tag.setActive(req.isActive());
        return tagRepository.save(tag);
    }

    public void delete(String id) {
        Tag tag = getEntityById(id);

        if (productRepository.existsByTagIdsContaining(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag is in use by one or more products");
        }

        tagRepository.delete(tag);
    }

    private Tag getEntityById(String id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tag not found"));
    }
}
