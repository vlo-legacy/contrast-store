package vn.f19.contrast.service;

import org.springframework.data.domain.Pageable;
import vn.f19.contrast.dto.filter.CategoryFilter;
import vn.f19.contrast.dto.req.CategoryReqDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;

public interface CategoryService {
    ResponseDto createCategory(CategoryReqDto categoryReqDto);
    ResponseDto updateCategory(Long id, CategoryReqDto categoryReqDto);
    ResponseDto getCategoryById(Long id);
    ResponseDto getAllCategories(CategoryFilter categoryFilter, Pageable pageable);
    ResponseDto getActiveCategories();
    ResponseDto deleteCategory(Long id);
    ResponseDto toggleCategoryStatus(Long id, boolean isActive);
    Category findCategoryByCode(String code);
} 