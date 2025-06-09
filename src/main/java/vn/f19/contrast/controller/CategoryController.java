package vn.f19.contrast.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.dto.filter.CategoryFilter;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CategoryService;


@RestController
@RequestMapping("/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Quản lý danh mục", description = "API quản lý danh mục sản phẩm")
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin danh mục", description = "Lấy thông tin chi tiết danh mục theo ID")
    public ResponseEntity<ResponseDto> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách danh mục", description = "Lấy danh sách tất cả danh mục có phân trang")
    public ResponseEntity<ResponseDto> getAllCategories(
           @ModelAttribute CategoryFilter categoryFilter,
           Pageable pageable) {
        return ResponseEntity.ok(categoryService.getAllCategories(categoryFilter, pageable));
    }

    @GetMapping("/active")
    @Operation(summary = "Lấy danh sách danh mục đang kích hoạt", description = "Lấy danh sách tất cả danh mục đang kích hoạt")
    public ResponseEntity<ResponseDto> getActiveCategories() {
        return ResponseEntity.ok(categoryService.getActiveCategories());
    }
}