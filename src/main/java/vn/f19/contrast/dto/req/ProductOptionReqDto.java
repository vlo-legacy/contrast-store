package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu tạo hoặc cập nhật tùy chọn sản phẩm")
public class ProductOptionReqDto {
    
    @NotBlank(message = "Tên tùy chọn không được để trống")
    @Schema(description = "Tên tùy chọn", example = "Size M", required = true)
    private String name;
    
    @NotBlank(message = "Loại tùy chọn không được để trống")
    @Schema(description = "Loại tùy chọn", example = "SIZE", required = true, 
            allowableValues = {"SIZE", "SUGAR_LEVEL", "ICE_LEVEL", "TOPPING"})
    private String optionType;
    
    @Schema(description = "Giá phụ thu cho tùy chọn này (VNĐ)", example = "10000", defaultValue = "0")
    private BigDecimal additionalPrice = BigDecimal.ZERO;
    
    @NotNull(message = "ID sản phẩm không được để trống")
    @Schema(description = "ID của sản phẩm mà tùy chọn này thuộc về", example = "1", required = true)
    private Long productId;
} 