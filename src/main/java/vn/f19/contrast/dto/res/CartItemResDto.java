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
@Schema(description = "Thông tin chi tiết sản phẩm trong giỏ hàng")
public class CartItemResDto {
    
    @Schema(description = "ID của mục giỏ hàng", example = "1")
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
    
    @Schema(description = "Thời điểm thêm sản phẩm vào giỏ hàng", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật mục giỏ hàng gần nhất", example = "2023-06-15T10:35:00")
    private LocalDateTime updatedAt;
} 