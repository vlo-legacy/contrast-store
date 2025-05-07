package vn.f19.contrast.mapper;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import vn.f19.contrast.dto.res.CartOptionItemResDto;
import vn.f19.contrast.entity.CartOptionItem;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductOptionMapper.class})
public abstract class CartOptionItemMapper {
    
    @Autowired
    protected ProductOptionMapper productOptionMapper;
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "productOption", source = "productOption")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "unitPrice", source = "unitPrice")
    @Mapping(target = "totalPrice", source = "totalPrice")
    @Mapping(target = "specialInstructions", source = "specialInstructions")
    public abstract CartOptionItemResDto toDto(CartOptionItem cartOptionItem);
    
    public abstract List<CartOptionItemResDto> toDtoList(List<CartOptionItem> cartOptionItems);
} 