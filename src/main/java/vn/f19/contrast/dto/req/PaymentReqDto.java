package vn.f19.contrast.dto.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentReqDto {
    private Long orderId;
    private String description;
    private String transactionId;
} 