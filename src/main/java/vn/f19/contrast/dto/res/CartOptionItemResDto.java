package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin tùy chọn sản phẩm trong giỏ hàng")
public class CartOptionItemResDto {
    
    @Schema(description = "ID của mục tùy chọn trong giỏ hàng", example = "1")
    private Long id;
    
    @Schema(description = "Thông tin tùy chọn sản phẩm")
    private ProductOptionResDto productOption;
    
    @Schema(description = "Số lượng tùy chọn sản phẩm", example = "2")
    private Integer quantity;
    
    @Schema(description = "Giá đơn vị của tùy chọn sản phẩm", example = "15000")
    private BigDecimal unitPrice;
    
    @Schema(description = "Tổng giá của tùy chọn sản phẩm trong giỏ hàng", example = "30000")
    private BigDecimal totalPrice;
    
    @Schema(description = "Yêu cầu đặc biệt", example = "Ít đá, ít đường")
    private String specialInstructions;
} 