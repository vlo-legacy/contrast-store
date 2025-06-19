package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết của sản phẩm")
public class ProductResDto {
    
    @Schema(description = "ID của sản phẩm", example = "1")
    private Long id;
    
    @Schema(description = "Tên sản phẩm", example = "Trà Nhãn Hoa Mộc Tê")
    private String name;
    
    @Schema(description = "Mô tả chi tiết về sản phẩm", example = "Trà nhãn kết hợp với hoa mộc tê tạo nên hương vị thơm ngon đặc trưng")
    private String description;
    
    @Schema(description = "Giá gốc của sản phẩm (VNĐ)", example = "59000")
    private BigDecimal price;
    
    @Schema(description = "URL hình ảnh của sản phẩm", example = "https://contrast.vn/images/products/tra-nhan.jpg")
    private String imageUrl;
    
    @Schema(description = "Danh mục sản phẩm", example = "TEA", allowableValues = {"TEA", "COFFEE", "MILK_TEA", "FRUIT_TEA", "SMOOTHIE"})
    private String category;
    
    @Schema(description = "Danh sách thông tin cửa hàng")
    private Set<StoreInfo> stores;
    
    @Schema(description = "Đánh dấu sản phẩm có đang giảm giá không", example = "true")
    private Boolean isDiscounted;
    
    @Schema(description = "Phần trăm giảm giá (0-100)", example = "20")
    private Integer discountPercentage;
    
    @Schema(description = "Giá đã giảm của sản phẩm (VNĐ)", example = "47200")
    private BigDecimal discountedPrice;
    
    @Schema(description = "Đánh dấu sản phẩm có sẵn để bán không", example = "true")
    private Boolean isAvailable;
    
    @Schema(description = "Thời điểm tạo sản phẩm", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật sản phẩm gần nhất", example = "2023-06-16T15:45:00")
    private LocalDateTime updatedAt;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Thông tin cơ bản về cửa hàng")
    public static class StoreInfo {
        @Schema(description = "ID của cửa hàng", example = "1")
        private Long id;
        
        @Schema(description = "Tên cửa hàng", example = "Chi nhánh Nguyễn Huệ")
        private String name;
    }
} 