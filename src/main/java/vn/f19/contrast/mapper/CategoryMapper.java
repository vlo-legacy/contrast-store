package vn.f19.contrast.mapper;

import org.mapstruct.*;
import vn.f19.contrast.dto.req.CategoryReqDto;
import vn.f19.contrast.dto.res.CategoryResDto;
import vn.f19.contrast.entity.Category;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "orderIndex", source = "orderIndex")
    @Mapping(target = "isActive", source = "isActive")
    CategoryResDto toDto(Category category);

    List<CategoryResDto> toDtoList(List<Category> categories);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "orderIndex", source = "orderIndex")
    @Mapping(target = "isActive", source = "isActive")
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryReqDto categoryReqDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "code")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "orderIndex", source = "orderIndex")
    @Mapping(target = "isActive", source = "isActive")
    @Mapping(target = "products", ignore = true)
    void updateEntityFromDto(CategoryReqDto categoryReqDto, @MappingTarget Category category);
} 