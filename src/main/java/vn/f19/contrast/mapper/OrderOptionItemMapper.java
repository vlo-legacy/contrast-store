package vn.f19.contrast.mapper;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import vn.f19.contrast.dto.res.OrderOptionItemResDto;
import vn.f19.contrast.entity.OrderOptionItem;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductOptionMapper.class})
public abstract class OrderOptionItemMapper {
    
    @Autowired
    protected ProductOptionMapper productOptionMapper;
    
    @Mapping(target = "id", source = "id")
    @Mapping(target = "productOption", source = "productOption")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "unitPrice", source = "unitPrice")
    @Mapping(target = "totalPrice", source = "totalPrice")
    @Mapping(target = "specialInstructions", source = "specialInstructions")
    @Mapping(target = "createdAt", source = "createdDate", qualifiedByName = "orderOptionItemDateToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedDate", qualifiedByName = "orderOptionItemDateToLocalDateTime")
    public abstract OrderOptionItemResDto toDto(OrderOptionItem orderOptionItem);
    
    public abstract List<OrderOptionItemResDto> toDtoList(List<OrderOptionItem> orderOptionItems);
    
    @Named("orderOptionItemDateToLocalDateTime")
    protected LocalDateTime dateToLocalDateTime(Date date) {
        return date != null ? date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
} 