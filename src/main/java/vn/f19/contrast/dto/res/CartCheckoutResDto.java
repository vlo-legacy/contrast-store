package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin tổng đơn hàng từ giỏ hàng")
public class CartCheckoutResDto {
    
    @Schema(description = "Danh sách sản phẩm trong giỏ hàng")
    private List<CartItemResDto> items;
    
    @Schema(description = "Tổng số lượng sản phẩm", example = "4")
    private Integer totalItems;
    
    @Schema(description = "Tổng giá trị đơn hàng (VNĐ)", example = "158000")
    private BigDecimal totalAmount;
    
    @Schema(description = "Thông tin voucher áp dụng (nếu có)")
    private VoucherInfoDto voucher;
    
    @Schema(description = "Số tiền giảm giá từ voucher (VNĐ)", example = "100000")
    private BigDecimal discountAmount;
    
    @Schema(description = "Số tiền thanh toán sau khi áp dụng voucher (VNĐ)", example = "58000")
    private BigDecimal finalAmount;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoucherInfoDto {
        @Schema(description = "ID của voucher", example = "123")
        private Long id;
        
        @Schema(description = "Mã voucher", example = "WELCOME2023")
        private String code;
        
        @Schema(description = "Tên voucher", example = "Contrast tặng bạn")
        private String name;
        
        @Schema(description = "Số tiền giảm giá (VNĐ)", example = "100000")
        private Long discountAmount;
        
        @Schema(description = "Thời gian hết hạn", example = "2023-12-31T23:59:59")
        private LocalDateTime validTo;
    }
} 