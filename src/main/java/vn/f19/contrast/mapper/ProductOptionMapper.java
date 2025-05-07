package vn.f19.contrast.mapper;

import org.mapstruct.*;
import vn.f19.contrast.dto.req.ProductOptionReqDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.entity.ProductOption;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductOptionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "name", source = "productOptionReqDto.name")
    @Mapping(target = "optionType", source = "productOptionReqDto.optionType")
    @Mapping(target = "additionalPrice", source = "productOptionReqDto.additionalPrice")
    ProductOption toEntity(ProductOptionReqDto productOptionReqDto, Product product);

    @Mapping(target = "productId", expression = "java(productOption.getProduct().getId())")
    @Mapping(target = "createdAt", source = "createdDate", qualifiedByName = "productOptionDateToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedDate", qualifiedByName = "productOptionDateToLocalDateTime")
    ProductOptionResDto toDto(ProductOption productOption);

    List<ProductOptionResDto> toDtoList(List<ProductOption> productOptions);

    @Mapping(target = "product", source = "product")
    @Mapping(target = "name", source = "productOptionReqDto.name")
    @Mapping(target = "optionType", source = "productOptionReqDto.optionType")
    @Mapping(target = "additionalPrice", source = "productOptionReqDto.additionalPrice")
    void updateEntityFromDto(ProductOptionReqDto productOptionReqDto, @MappingTarget ProductOption productOption, Product product);
    
    @Named("productOptionDateToLocalDateTime")
    default LocalDateTime dateToLocalDateTime(Date date) {
        return date != null ? date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
} 