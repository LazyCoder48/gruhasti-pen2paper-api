package vip.gruhasti.pen2paper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vip.gruhasti.pen2paper.dto.SubCategoryDto;
import vip.gruhasti.pen2paper.dto.SubCategoryRequest;
import vip.gruhasti.pen2paper.service.SubCategoryService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/subcategories")
@RequiredArgsConstructor
public class AdminSubCategoryController {

    private final SubCategoryService subCategoryService;

    @GetMapping
    public List<SubCategoryDto> list(@RequestParam(required = false) String categoryId) {
        return subCategoryService.list(categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubCategoryDto create(@Valid @RequestBody SubCategoryRequest req) {
        return subCategoryService.create(req);
    }

    @PutMapping("/{id}")
    public SubCategoryDto update(@PathVariable String id, @Valid @RequestBody SubCategoryRequest req) {
        return subCategoryService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        subCategoryService.delete(id);
    }
}
