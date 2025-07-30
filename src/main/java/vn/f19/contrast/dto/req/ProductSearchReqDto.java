package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu tìm kiếm sản phẩm")
public class ProductSearchReqDto {
    
    @Schema(description = "Danh sách mã danh mục sản phẩm", example = "[\"coffee\", \"tea\"]")
    private List<String> categoryCodes;
    
    @Schema(description = "ID của cửa hàng", example = "1")
    private Long storeId;
    
    @Schema(description = "Từ khóa tìm kiếm", example = "Arabica")
    private String keyword;
    
    @Schema(description = "Số trang (bắt đầu từ 0)", example = "0", defaultValue = "0")
    private Integer page = 0;
    
    @Schema(description = "Số lượng sản phẩm mỗi trang", example = "10", defaultValue = "10")
    private Integer size = 10;
    
    @Schema(description = "Cờ đánh dấu nhóm theo danh mục", example = "true", defaultValue = "false")
    private Boolean groupByCategory = false;
    
    @Schema(description = "Số lượng sản phẩm tối đa cho mỗi danh mục khi nhóm", example = "5", defaultValue = "5")
    private Integer productsPerCategory = 5;
    
    @Schema(description = "Lọc theo trạng thái có sẵn", example = "true", defaultValue = "false")
    private Boolean isAvailable = false;
} 