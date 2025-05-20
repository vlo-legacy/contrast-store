package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết của tùy chọn sản phẩm")
public class ProductOptionResDto {
    
    @Schema(description = "ID của tùy chọn", example = "1")
    private Long id;
    
    @Schema(description = "Tên tùy chọn", example = "Size M")
    private String name;
    
    @Schema(description = "Loại tùy chọn", example = "SIZE", 
            allowableValues = {"SIZE", "SUGAR_LEVEL", "ICE_LEVEL", "TOPPING"})
    private String optionType;
    
    @Schema(description = "Giá phụ thu cho tùy chọn này (VNĐ)", example = "10000")
    private BigDecimal additionalPrice;
    
    @Schema(description = "ID của sản phẩm mà tùy chọn này thuộc về", example = "1")
    private Long productId;

    @Schema(description = "Tên của sản phẩm mà tùy chọn này thuộc về", example = "1")
    private String productName;
    
    @Schema(description = "Thời điểm tạo tùy chọn", example = "2023-06-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Thời điểm cập nhật tùy chọn gần nhất", example = "2023-06-16T15:45:00")
    private LocalDateTime updatedAt;

    public ProductOptionResDto(Long id, String name, String optionType, BigDecimal additionalPrice, Long productId, String productName) {
        this.id = id;
        this.name = name;
        this.optionType = optionType;
        this.additionalPrice = additionalPrice;
        this.productId = productId;
        this.productName = productName;
    }
}