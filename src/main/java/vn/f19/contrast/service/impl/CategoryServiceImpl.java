package vn.f19.contrast.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.contrast.dto.filter.CategoryFilter;
import vn.f19.contrast.dto.req.CategoryReqDto;
import vn.f19.contrast.dto.res.CategoryResDto;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.exception.BadRequestException;
import vn.f19.contrast.exception.NotFoundException;
import vn.f19.contrast.mapper.CategoryMapper;
import vn.f19.contrast.repository.CategoryRepository;
import vn.f19.contrast.service.AuditService;
import vn.f19.contrast.service.CategoryService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final AuditService auditService;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public ResponseDto createCategory(CategoryReqDto categoryReqDto) {
        // Check if category code already exists
        if (categoryRepository.findByCode(categoryReqDto.getCode()).isPresent()) {
            throw new BadRequestException("Mã danh mục " + categoryReqDto.getCode() + " đã tồn tại");
        }

        Category category = categoryMapper.toEntity(categoryReqDto);

        // Set audit information
        auditService.setCreationAudit(category);

        Category savedCategory = categoryRepository.save(category);
        return new ResponseDto(categoryMapper.toDto(savedCategory));
    }

    @Override
    @Transactional
    public ResponseDto updateCategory(Long id, CategoryReqDto categoryReqDto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục với id: " + id));

        // Check if new code is different and already exists
        if (!category.getCode().equals(categoryReqDto.getCode()) &&
                categoryRepository.findByCode(categoryReqDto.getCode()).isPresent()) {
            throw new BadRequestException("Mã danh mục " + categoryReqDto.getCode() + " đã tồn tại");
        }

        categoryMapper.updateEntityFromDto(categoryReqDto, category);

        // Set audit information
        auditService.setUpdateAudit(category);

        Category updatedCategory = categoryRepository.save(category);
        return new ResponseDto(categoryMapper.toDto(updatedCategory));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục với id: " + id));
        return new ResponseDto(categoryMapper.toDto(category));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getAllCategories(CategoryFilter categoryFilter, Pageable pageable) {
        Page<Category> categories = categoryRepository.findAll(categorySpecification(categoryFilter), pageable);

        List<CategoryResDto> categoryResDtos = categories.getContent().stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());

        return new ResponseDto(new GridResDto(categories.getTotalElements(), categoryResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getActiveCategories() {
        List<Category> activeCategories = categoryRepository.findByIsActiveOrderByOrderIndexAsc(true);
        List<CategoryResDto> categoryResDtos = categoryMapper.toDtoList(activeCategories);

        return new ResponseDto(new GridResDto(categoryResDtos.size(), categoryResDtos));
    }

    @Override
    @Transactional
    public ResponseDto deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục với id: " + id));

        // Check if category has products
        if (!category.getProducts().isEmpty()) {
            throw new BadRequestException("Không thể xóa danh mục đã có sản phẩm");
        }

        categoryRepository.delete(category);
        return new ResponseDto("Xóa danh mục thành công");
    }

    @Override
    @Transactional
    public ResponseDto toggleCategoryStatus(Long id, boolean isActive) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục với id: " + id));

        category.setIsActive(isActive);

        // Set audit information
        auditService.setUpdateAudit(category);

        categoryRepository.save(category);
        return new ResponseDto("Cập nhật trạng thái danh mục thành công");
    }

    @Override
    @Transactional(readOnly = true)
    public Category findCategoryByCode(String code) {
        return categoryRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh mục với mã: " + code));
    }

    private Specification<Category> categorySpecification(CategoryFilter categoryFilter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoryFilter.getKeyword() != null && !categoryFilter.getKeyword().isEmpty()) {
                predicates.add(
                        criteriaBuilder.or(
                                criteriaBuilder.like(root.get("name"), "%" + categoryFilter.getKeyword() + "%"),
                                criteriaBuilder.like(root.get("code"), "%" + categoryFilter.getKeyword() + "%")
                        )
                );
            }

            if (categoryFilter.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), categoryFilter.getStatus()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
} 