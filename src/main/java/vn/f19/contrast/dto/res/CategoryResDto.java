package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết danh mục sản phẩm")
public class CategoryResDto {
    
    @Schema(description = "ID của danh mục", example = "1")
    private Long id;
    
    @Schema(description = "Mã danh mục sản phẩm", example = "TEA")
    private String code;
    
    @Schema(description = "Tên danh mục sản phẩm", example = "Trà")
    private String name;
    
    @Schema(description = "Mô tả chi tiết về danh mục", example = "Bộ sưu tập các loại trà đặc biệt")
    private String description;
    
    @Schema(description = "Thứ tự hiển thị danh mục", example = "1")
    private Integer orderIndex;
    
    @Schema(description = "Đánh dấu danh mục có hiển thị không", example = "true")
    private Boolean isActive;
    
    @Schema(description = "Thời điểm tạo danh mục", example = "2023-06-15T10:30:00")
    private Date createdDate;
    
    @Schema(description = "Người tạo danh mục", example = "admin")
    private String createdBy;
    
    @Schema(description = "Thời điểm cập nhật danh mục gần nhất", example = "2023-06-16T15:45:00")
    private Date updatedDate;
    
    @Schema(description = "Người cập nhật danh mục gần nhất", example = "admin")
    private String updatedBy;
} 