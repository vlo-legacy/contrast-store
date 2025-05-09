package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết sản phẩm trong đơn hàng")
public class OrderItemResDto {
    
    @Schema(description = "ID của mục đơn hàng", example = "1")
    private Long id;
    
    @Schema(description = "ID của sản phẩm", example = "1")
    private Long productId;
    
    @Schema(description = "Tên sản phẩm", example = "Trà Nhãn Hoa Mộc Tê")
    private String productName;
    
    @Schema(description = "URL hình ảnh của sản phẩm", example = "https://contrast.vn/images/products/tra-nhan.jpg")
    private String productImageUrl;
    
    @Schema(description = "Số lượng sản phẩm", example = "2")
    private Integer quantity;
    
    @Schema(description = "Đơn giá của sản phẩm (VNĐ)", example = "59000")
    private BigDecimal unitPrice;
    
    @Schema(description = "Tổng giá trị của mục này (gồm tùy chọn và số lượng) (VNĐ)", example = "158000")
    private BigDecimal totalPrice;
    
    @Schema(description = "Danh sách các tùy chọn đã chọn cho sản phẩm này")
    private List<ProductOptionResDto> selectedOptions;
    
    @Schema(description = "Yêu cầu đặc biệt cho sản phẩm", example = "Ít đá hơn một chút")
    private String specialInstructions;
    
    @Schema(description = "Thời điểm tạo mục đơn hàng", example = "2023-06-15T10:30:00")
    private Date createdAt;
    
    @Schema(description = "Thời điểm cập nhật mục đơn hàng gần nhất", example = "2023-06-15T10:30:00")
    private Date updatedAt;
} 