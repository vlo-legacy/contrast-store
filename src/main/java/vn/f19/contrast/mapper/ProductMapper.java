package vn.f19.contrast.mapper;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.entity.Store;
import vn.f19.contrast.util.FileUrlUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class ProductMapper {

    @Autowired
    protected FileUrlUtils fileUrlUtils;

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")  
    @Mapping(target = "description", source = "description")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "imageUrl", expression = "java(fileUrlUtils.buildFileUrl(product.getImageUrl()))")
    @Mapping(target = "category", source = "category.code")
    @Mapping(target = "stores", expression = "java(mapStores(product.getStores()))")
    @Mapping(target = "isDiscounted", source = "isDiscounted")
    @Mapping(target = "discountPercentage", source = "discountPercentage")
    @Mapping(target = "discountedPrice", source = "discountedPrice")
    @Mapping(target = "isAvailable", source = "isAvailable")
    @Mapping(target = "createdAt", expression = "java(convertToLocalDateTime(product.getCreatedDate()))")
    @Mapping(target = "updatedAt", expression = "java(convertToLocalDateTime(product.getUpdatedDate()))")
    public abstract ProductResDto toDto(Product product);

    public abstract List<ProductResDto> toDtoList(List<Product> products);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", expression = "java(generateProductCode(category, productReqDto.getName()))")
    @Mapping(target = "name", source = "productReqDto.name")
    @Mapping(target = "description", source = "productReqDto.description")
    @Mapping(target = "price", source = "productReqDto.price")
    @Mapping(target = "imageUrl", source = "productReqDto.imageUrl")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "stores", source = "stores")
    @Mapping(target = "isDiscounted", source = "productReqDto.isDiscounted")
    @Mapping(target = "discountPercentage", source = "productReqDto.discountPercentage")
    @Mapping(target = "isAvailable", source = "productReqDto.isAvailable")
    @Mapping(target = "quantity", expression = "java(productReqDto.getQuantity() != null ? productReqDto.getQuantity() : 0)")
    @Mapping(target = "discountedPrice", ignore = true)
    @Mapping(target = "options", ignore = true)
    public abstract Product createEntityFromDto(ProductReqDto productReqDto, Category category, Set<Store> stores);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "name", source = "productReqDto.name")
    @Mapping(target = "description", source = "productReqDto.description")
    @Mapping(target = "price", source = "productReqDto.price")
    @Mapping(target = "imageUrl", source = "productReqDto.imageUrl")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "stores", source = "stores")
    @Mapping(target = "isDiscounted", source = "productReqDto.isDiscounted")
    @Mapping(target = "discountPercentage", source = "productReqDto.discountPercentage")
    @Mapping(target = "isAvailable", source = "productReqDto.isAvailable")
    @Mapping(target = "quantity", expression = "java(productReqDto.getQuantity() != null ? productReqDto.getQuantity() : product.getQuantity())")
    @Mapping(target = "discountedPrice", ignore = true)
    @Mapping(target = "options", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    public abstract void updateEntityFromDto(ProductReqDto productReqDto, @MappingTarget Product product, Category category, Set<Store> stores);

    protected Set<ProductResDto.StoreInfo> mapStores(Set<Store> stores) {
        if (stores == null) {
            return null;
        }
        return stores.stream()
                .map(store -> new ProductResDto.StoreInfo(store.getId(), store.getName()))
                .collect(Collectors.toSet());
    }

    @AfterMapping
    public void calculateDiscountedPrice(@MappingTarget Product product) {
        if (Boolean.TRUE.equals(product.getIsDiscounted()) && product.getDiscountPercentage() > 0) {
            BigDecimal discountAmount = product.getPrice()
                    .multiply(BigDecimal.valueOf(product.getDiscountPercentage()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            product.setDiscountedPrice(product.getPrice().subtract(discountAmount));
        } else if (product.getIsDiscounted() == null || !product.getIsDiscounted()) {
            product.setDiscountedPrice(null);
        }
    }

    protected LocalDateTime convertToLocalDateTime(Date date) {
        return date != null ? date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }

    protected String generateProductCode(Category category, String productName) {
        String categoryPrefix = category != null && category.getCode() != null ? 
            category.getCode().toUpperCase().substring(0, Math.min(3, category.getCode().length())) : "PRD";
        String namePrefix = productName != null && productName.length() > 0 ? 
            productName.toUpperCase().substring(0, Math.min(3, productName.length())) : "XXX";
        return categoryPrefix + "_" + namePrefix + "_" + System.currentTimeMillis();
    }
}
   