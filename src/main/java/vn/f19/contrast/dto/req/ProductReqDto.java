package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu tạo hoặc cập nhật sản phẩm")
public class ProductReqDto {
    
    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Schema(description = "Tên sản phẩm", example = "Trà Nhãn Hoa Mộc Tê", required = true)
    private String name;
    
    @Schema(description = "Mô tả chi tiết về sản phẩm", example = "Trà nhãn kết hợp với hoa mộc tê tạo nên hương vị thơm ngon đặc trưng")
    private String description;
    
    @NotNull(message = "Giá sản phẩm không được để trống")
    @Positive(message = "Giá sản phẩm phải là số dương")
    @Schema(description = "Giá gốc của sản phẩm (VNĐ)", example = "59000", required = true)
    private BigDecimal price;
    
    @NotBlank(message = "URL hình ảnh không được để trống")
    @Schema(description = "URL hình ảnh của sản phẩm", example = "https://contrast.vn/images/products/tra-nhan.jpg", required = true)
    private String imageUrl;
    
    @NotBlank(message = "Danh mục sản phẩm không được để trống")
    @Schema(description = "Danh mục sản phẩm", example = "TEA", required = true)
    private String category;
    
    @Schema(description = "Danh sách ID của các cửa hàng mà sản phẩm thuộc về", example = "[1, 2, 3]")
    private Set<Long> storeIds;
    
    @Schema(description = "Đánh dấu sản phẩm có đang giảm giá không", example = "false", defaultValue = "false")
    private Boolean isDiscounted = false;
    
    @Schema(description = "Phần trăm giảm giá (1-100)", example = "20", defaultValue = "1")
    @Min(value = 1, message = "Phần trăm giảm giá phải nằm trong khoảng từ 1 đến 100")
    private Integer discountPercentage = null;
    
    @Schema(description = "Đánh dấu sản phẩm có sẵn để bán không", example = "true", defaultValue = "true")
    private Boolean isAvailable = true;
    
    @Schema(description = "Số lượng sản phẩm trong kho", example = "100")
    private Integer quantity;
} 