package vip.gruhasti.pen2paper.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vip.gruhasti.pen2paper.dto.BrandRequest;
import vip.gruhasti.pen2paper.model.Brand;
import vip.gruhasti.pen2paper.repository.BrandRepository;
import vip.gruhasti.pen2paper.repository.ProductRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    public List<Brand> list() {
        return brandRepository.findAll().stream()
                .sorted(Comparator.comparing(Brand::getName))
                .toList();
    }

    public Brand create(BrandRequest req) {
        if (brandRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand name already exists");
        }
        Brand brand = new Brand();
        applyRequest(brand, req);
        return brandRepository.save(brand);
    }

    public Brand update(String id, BrandRequest req) {
        Brand brand = getEntityById(id);
        if (!brand.getName().equalsIgnoreCase(req.getName()) && brandRepository.existsByNameIgnoreCase(req.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand name already exists");
        }
        applyRequest(brand, req);
        return brandRepository.save(brand);
    }

    public void delete(String id) {
        Brand brand = getEntityById(id);
        if (productRepository.existsByBrandId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand is in use by one or more products");
        }
        brandRepository.delete(brand);
    }

    private Brand getEntityById(String id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
    }

    private void applyRequest(Brand brand, BrandRequest req) {
        brand.setName(req.getName());
        brand.setActive(req.isActive());
    }
}
