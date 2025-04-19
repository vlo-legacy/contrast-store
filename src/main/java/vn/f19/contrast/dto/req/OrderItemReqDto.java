package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin chi tiết sản phẩm trong đơn hàng")
public class OrderItemReqDto {
    
    @NotNull(message = "ID sản phẩm không được để trống")
    @Schema(description = "ID của sản phẩm", example = "1", required = true)
    private Long productId;
    
    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    @Schema(description = "Số lượng sản phẩm", example = "2", minimum = "1", required = true)
    private Integer quantity;
    
    @Schema(description = "Danh sách ID các tùy chọn đã chọn (size, đường, đá, topping)", example = "[1, 4, 7]")
    private List<Long> selectedOptions = new ArrayList<>();
    
    @Schema(description = "Yêu cầu đặc biệt cho sản phẩm", example = "Ít đá hơn một chút")
    private String specialInstructions;
} 