package vn.f19.contrast.mapper;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.req.OrderItemReqDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.dto.res.OrderItemResDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.entity.*;
import vn.f19.contrast.repository.ProductOptionRepository;
import vn.f19.contrast.util.FileUrlUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, 
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductMapper.class, ProductOptionMapper.class, OrderOptionItemMapper.class})
public abstract class OrderMapper {

    @Autowired
    protected ProductOptionRepository productOptionRepository;
    
    @Autowired
    protected ProductOptionMapper productOptionMapper;
    
    @Autowired
    protected OrderOptionItemMapper orderOptionItemMapper;
    
    @Autowired
    protected FileUrlUtils fileUrlUtils;

    @Mapping(target = "id", source = "id")
    @Mapping(target = "orderNumber", source = "orderNumber")
    @Mapping(target = "memberId", source = "member.id")
    @Mapping(target = "storeId", source = "store.id")
    @Mapping(target = "memberVoucherId", source = "memberVoucher.id")
    @Mapping(target = "voucherCode", source = "memberVoucher.code")
    @Mapping(target = "discountAmount", source = "discountAmount")
    @Mapping(target = "pickupTime", source = "pickupTime")
    @Mapping(target = "totalAmount", source = "totalAmount")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "paymentStatus", source = "paymentStatus")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "optionItems", source = "optionItems")
    @Mapping(target = "createdAt", source = "createdDate", qualifiedByName = "orderMapperDateToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedDate", qualifiedByName = "orderMapperDateToLocalDateTime")
    public abstract OrderResDto toDto(Order order);

    public abstract List<OrderResDto> toDtoList(List<Order> orders);

    public Page<OrderResDto> toPageDto(Page<Order> orderPage) {
        List<OrderResDto> dtos = orderPage.getContent().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, orderPage.getPageable(), orderPage.getTotalElements());
    }

    @Mapping(target = "id", source = "id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productImageUrl", expression = "java(fileUrlUtils.buildFileUrl(orderItem.getProduct().getImageUrl()))")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "unitPrice", source = "unitPrice")
    @Mapping(target = "totalPrice", source = "totalPrice")
    @Mapping(target = "specialInstructions", source = "specialInstructions")
    @Mapping(target = "selectedOptions", source = "selectedOptions", qualifiedByName = "mapSelectedOptions")
    public abstract OrderItemResDto toOrderItemDto(OrderItem orderItem);

    public abstract List<OrderItemResDto> toOrderItemDtoList(List<OrderItem> orderItems);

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
    
    @Named("orderMapperDateToLocalDateTime")
    protected LocalDateTime dateToLocalDateTime(Date date) {
        return date != null ? date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
    }
} 