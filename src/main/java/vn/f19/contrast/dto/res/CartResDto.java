package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết của giỏ hàng")
public class CartResDto {
    
    @Schema(description = "ID của giỏ hàng", example = "1")
    private Long id;
    
    @Schema(description = "ID của thành viên sở hữu giỏ hàng", example = "123")
    private Long memberId;
    
    @Schema(description = "Danh sách các sản phẩm trong giỏ hàng")
    private List<CartItemResDto> items;
    
    @Schema(description = "Danh sách các tùy chọn sản phẩm trong giỏ hàng")
    private List<CartOptionItemResDto> optionItems;
    
    @Schema(description = "Tổng giá trị của giỏ hàng (VNĐ)", example = "158000")
    private BigDecimal totalAmount;
    
    @Schema(description = "Thời điểm tạo giỏ hàng", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật giỏ hàng gần nhất", example = "2023-06-15T14:45:00")
    private LocalDateTime updatedAt;
} 