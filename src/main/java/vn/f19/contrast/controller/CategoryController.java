package vn.f19.contrast.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.dto.req.CategoryReqDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CategoryService;

@RestController
@RequestMapping("/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Quản lý danh mục", description = "API quản lý danh mục sản phẩm")
public class CategoryController {

    private final CategoryService categoryService;
    
    @PostMapping
    @Operation(summary = "Tạo danh mục mới", description = "Tạo một danh mục sản phẩm mới")
    public ResponseEntity<ResponseDto> createCategory(@Valid @RequestBody CategoryReqDto categoryReqDto) {
        return ResponseEntity.ok(categoryService.createCategory(categoryReqDto));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật danh mục", description = "Cập nhật thông tin danh mục hiện có theo ID")
    public ResponseEntity<ResponseDto> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryReqDto categoryReqDto) {
        return ResponseEntity.ok(categoryService.updateCategory(id, categoryReqDto));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin danh mục", description = "Lấy thông tin chi tiết danh mục theo ID")
    public ResponseEntity<ResponseDto> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }
    
    @GetMapping
    @Operation(summary = "Lấy danh sách danh mục", description = "Lấy danh sách tất cả danh mục có phân trang")
    public ResponseEntity<ResponseDto> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(categoryService.getAllCategories(page, size));
    }
    
    @GetMapping("/active")
    @Operation(summary = "Lấy danh sách danh mục đang kích hoạt", description = "Lấy danh sách tất cả danh mục đang kích hoạt")
    public ResponseEntity<ResponseDto> getActiveCategories() {
        return ResponseEntity.ok(categoryService.getActiveCategories());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa danh mục", description = "Xóa danh mục theo ID")
    public ResponseEntity<ResponseDto> deleteCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.deleteCategory(id));
    }
    
    @PatchMapping("/{id}/status")
    @Operation(summary = "Thay đổi trạng thái danh mục", description = "Kích hoạt hoặc vô hiệu hóa danh mục theo ID")
    public ResponseEntity<ResponseDto> toggleCategoryStatus(
            @PathVariable Long id,
            @RequestParam boolean isActive) {
        return ResponseEntity.ok(categoryService.toggleCategoryStatus(id, isActive));
    }
} 