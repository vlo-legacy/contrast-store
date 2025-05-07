package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin tùy chọn sản phẩm trong đơn hàng")
public class OrderOptionItemResDto {
    
    @Schema(description = "ID của mục tùy chọn trong đơn hàng", example = "1")
    private Long id;
    
    @Schema(description = "Thông tin tùy chọn sản phẩm")
    private ProductOptionResDto productOption;
    
    @Schema(description = "Số lượng tùy chọn sản phẩm", example = "2")
    private Integer quantity;
    
    @Schema(description = "Giá đơn vị của tùy chọn sản phẩm", example = "15000")
    private BigDecimal unitPrice;
    
    @Schema(description = "Tổng giá của tùy chọn sản phẩm trong đơn hàng", example = "30000")
    private BigDecimal totalPrice;
    
    @Schema(description = "Yêu cầu đặc biệt", example = "Ít đá, ít đường")
    private String specialInstructions;
    
    @Schema(description = "Thời điểm tạo", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật gần nhất", example = "2023-06-15T10:30:00")
    private LocalDateTime updatedAt;
} 