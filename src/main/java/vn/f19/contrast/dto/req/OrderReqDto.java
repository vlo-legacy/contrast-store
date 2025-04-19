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

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin yêu cầu đặt hàng")
public class OrderReqDto {

    @NotNull(message = "ID thành viên không được để trống")
    @Schema(description = "ID của thành viên đặt hàng", example = "1", required = true)
    private Long memberId;

    @NotBlank(message = "Họ tên không được để trống")
    @Schema(description = "Họ tên khách hàng", example = "Nguyễn Văn A", required = true)
    private String customerName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$", message = "Số điện thoại không hợp lệ")
    @Schema(description = "Số điện thoại khách hàng", example = "0987654321", required = true)
    private String phoneNumber;

    @NotBlank(message = "Địa chỉ không được để trống")
    @Schema(description = "Địa chỉ giao hàng", example = "123 Đường ABC, Quận XYZ, TP. Hà Nội", required = true)
    private String address;

    @Schema(description = "Ghi chú cho đơn hàng", example = "Giao hàng trong giờ hành chính")
    private String notes;

    @NotNull(message = "Phương thức thanh toán không được để trống")
    @Schema(description = "Phương thức thanh toán", example = "CASH", required = true, allowableValues = {"CASH", "CREDIT_CARD", "MOMO", "ZALOPAY"})
    private String paymentMethod;

    @NotEmpty(message = "Giỏ hàng không được trống")
    @Valid
    @Schema(description = "Danh sách sản phẩm trong đơn hàng", required = true)
    private List<OrderItemReqDto> items;
} 