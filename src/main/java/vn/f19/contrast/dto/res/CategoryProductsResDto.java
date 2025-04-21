package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin sản phẩm được nhóm theo danh mục")
public class CategoryProductsResDto {
    
    @Schema(description = "Mã danh mục", example = "coffee")
    private String categoryCode;
    
    @Schema(description = "Tên danh mục", example = "Cà phê")
    private String categoryName;
    
    @Schema(description = "Danh sách sản phẩm trong danh mục")
    private List<ProductResDto> products;
    
    @Schema(description = "Tổng số sản phẩm thực tế trong danh mục", example = "25")
    private Long totalProducts;
} 