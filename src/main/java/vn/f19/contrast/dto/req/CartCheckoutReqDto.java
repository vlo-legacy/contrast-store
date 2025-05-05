package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu tính tổng đơn hàng từ giỏ hàng hiện tại")
public class CartCheckoutReqDto {
    
    @Schema(description = "ID của cửa hàng", example = "1")
    private Long storeId;
    
    @Schema(description = "ID của voucher thành viên muốn áp dụng (nếu có)", example = "123")
    private Long memberVoucherId;
} 