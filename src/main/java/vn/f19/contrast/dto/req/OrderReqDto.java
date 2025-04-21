package vn.f19.contrast.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu đặt hàng")
public class OrderReqDto {

    @NotBlank(message = "Họ tên không được để trống")
    @Schema(description = "Họ tên khách hàng", example = "Nguyễn Văn A", required = true)
    private String customerName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$", message = "Số điện thoại không hợp lệ")
    @Schema(description = "Số điện thoại khách hàng", example = "0987654321", required = true)
    private String phoneNumber;

    @NotNull(message = "ID cửa hàng không được để trống")
    @Schema(description = "ID của cửa hàng", example = "1", required = true)
    private Long storeId;

    @Schema(description = "ID của voucher thành viên muốn sử dụng (nếu có)", example = "123")
    private Long memberVoucherId;
    
    @Schema(description = "ID của giỏ hàng (nếu đặt hàng từ giỏ hàng)", example = "456")
    private Long cartId;

    @NotNull(message = "Thời gian nhận hàng không được để trống")
    @Schema(description = "Thời gian nhận hàng", example = "2023-06-15T20:30:00", required = true)
    private LocalDateTime pickupTime;

    @Schema(description = "Ghi chú cho đơn hàng", example = "Giao hàng trong giờ hành chính")
    private String notes;

    @NotEmpty(message = "Giỏ hàng không được trống")
    @Valid
    @Schema(description = "Danh sách sản phẩm trong đơn hàng", required = true)
    private List<OrderItemReqDto> items;
} 