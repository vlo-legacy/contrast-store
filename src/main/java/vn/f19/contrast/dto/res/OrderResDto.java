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
@Schema(description = "Thông tin chi tiết của đơn hàng")
public class OrderResDto {
    
    @Schema(description = "ID của đơn hàng", example = "1")
    private Long id;
    
    @Schema(description = "Mã đơn hàng", example = "2023-A1B2C3D4")
    private String orderNumber;
    
    @Schema(description = "ID của thành viên đặt hàng", example = "123")
    private Long memberId;
    
    @Schema(description = "ID của cửa hàng", example = "1")
    private Long storeId;
    
    @Schema(description = "ID của voucher thành viên đã sử dụng (nếu có)", example = "123")
    private Long memberVoucherId;
    
    @Schema(description = "Mã voucher đã sử dụng (nếu có)", example = "WELCOME2023")
    private String voucherCode;
    
    @Schema(description = "Số tiền giảm giá từ voucher (VNĐ)", example = "100000")
    private BigDecimal discountAmount;
    
    @Schema(description = "Thời gian nhận hàng", example = "2023-06-15T20:30:00")
    private LocalDateTime pickupTime;
    
    @Schema(description = "Danh sách các sản phẩm trong đơn hàng")
    private List<OrderItemResDto> items;
    
    @Schema(description = "Danh sách các tùy chọn sản phẩm trong đơn hàng")
    private List<OrderOptionItemResDto> optionItems;
    
    @Schema(description = "Tổng giá trị đơn hàng (VNĐ)", example = "158000")
    private BigDecimal totalAmount;
    
    @Schema(description = "Trạng thái xử lý đơn hàng", example = "PENDING", 
            allowableValues = {"PENDING", "PROCESSING", "COMPLETED", "CANCELLED"})
    private String status;
    
    @Schema(description = "Trạng thái thanh toán đơn hàng", example = "PENDING", 
            allowableValues = {"PENDING", "PAID", "FAILED"})
    private String paymentStatus;
    
    @Schema(description = "Thời điểm tạo đơn hàng", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật đơn hàng gần nhất", example = "2023-06-15T10:35:00")
    private LocalDateTime updatedAt;
} 