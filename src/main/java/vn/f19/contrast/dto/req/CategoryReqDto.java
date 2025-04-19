package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu tạo hoặc cập nhật danh mục sản phẩm")
public class CategoryReqDto {
    
    @NotBlank(message = "Mã danh mục không được để trống")
    @Schema(description = "Mã danh mục sản phẩm", example = "TEA", required = true)
    private String code;
    
    @NotBlank(message = "Tên danh mục không được để trống")
    @Schema(description = "Tên danh mục sản phẩm", example = "Trà", required = true)
    private String name;
    
    @Schema(description = "Mô tả chi tiết về danh mục", example = "Bộ sưu tập các loại trà đặc biệt")
    private String description;
    
    @Schema(description = "Thứ tự hiển thị danh mục", example = "1", defaultValue = "0")
    private Integer orderIndex = 0;
    
    @Schema(description = "Đánh dấu danh mục có hiển thị không", example = "true", defaultValue = "true")
    private Boolean isActive = true;
} 