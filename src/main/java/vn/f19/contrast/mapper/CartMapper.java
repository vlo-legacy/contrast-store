package vn.f19.contrast.mapper;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import vn.f19.contrast.dto.res.CartItemResDto;
import vn.f19.contrast.dto.res.CartResDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.entity.Cart;
import vn.f19.contrast.entity.CartItem;
import vn.f19.contrast.repository.ProductOptionRepository;
import vn.f19.contrast.util.FileUrlUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductOptionMapper.class, CartOptionItemMapper.class})
public abstract class CartMapper {
    
    @Autowired
    protected ProductOptionRepository productOptionRepository;
    
    @Autowired
    protected ProductOptionMapper productOptionMapper;
    
    @Autowired
    protected CartOptionItemMapper cartOptionItemMapper;
    
    @Autowired
    protected FileUrlUtils fileUrlUtils;
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "memberId", source = "member.id")
    @Mapping(target = "totalAmount", source = "totalAmount")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "optionItems", source = "optionItems")
    @Mapping(target = "createdAt", source = "createdDate", qualifiedByName = "cartMapperDateToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedDate", qualifiedByName = "cartMapperDateToLocalDateTime")
    public abstract CartResDto toDto(Cart cart);
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productImageUrl", expression = "java(fileUrlUtils.buildFileUrl(cartItem.getProduct().getImageUrl()))")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "unitPrice", source = "unitPrice")
    @Mapping(target = "totalPrice", source = "totalPrice")
    @Mapping(target = "specialInstructions", source = "specialInstructions")
    @Mapping(target = "selectedOptions", source = "selectedOptions", qualifiedByName = "mapSelectedOptions")
    public abstract CartItemResDto toItemDto(CartItem cartItem);
    
    public abstract List<CartItemResDto> toItemDtoList(List<CartItem> cartItems);
    
    @Named("mapSelectedOptions")
    protected List<ProductOptionResDto> mapSelectedOptions(List<Long> optionIds) {
        if (optionIds == null || optionIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<ProductOptionResDto> result = new ArrayList<>();
        
        for (Long optionId : optionIds) {
            productOptionRepository.findById(optionId).ifPresent(option -> {
                result.add(productOptionMapper.toDto(option));
            });
        }
        
        return result;
    }
    
    @Named("cartMapperDateToLocalDateTime")
    protected LocalDateTime dateToLocalDateTime(Date date) {
        return date != null ? date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
} 