package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.AdminProductDto;
import vip.gruhasti.pen2paper.dto.AdminProductRequest;
import vip.gruhasti.pen2paper.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    public List<AdminProductDto> list() {
        return productService.adminList();
    }

    @GetMapping("/{id}")
    public AdminProductDto getById(@PathVariable String id) {
        return productService.adminGetById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductDto create(Authentication authentication, @Valid @RequestBody AdminProductRequest req) {
        return productService.create(req, authentication.getName());
    }

    @PutMapping("/{id}")
    public AdminProductDto update(Authentication authentication, @PathVariable String id, @Valid @RequestBody AdminProductRequest req) {
        return productService.update(id, req, authentication.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        productService.delete(id);
    }
}
