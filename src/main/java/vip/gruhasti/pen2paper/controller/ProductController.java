package vip.gruhasti.pen2paper.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.ProductDto;
import vip.gruhasti.pen2paper.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductDto> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q) {
        return productService.list(category, q);
    }

    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable String id) {
        return productService.getById(id);
    }
}
