package vn.f19.contrast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import vn.f19.contrast.constant.NotifyType;
import vn.f19.contrast.entity.Order;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotifyDto {
    private String title;
    private String message;
    private NotifyType type;
    private Long objectId;
    private String userId;

    public NotifyDto(Order order) {
        this.title = order.getStatus().name();
        this.message = StringUtils.defaultIfBlank(String.format("Mã đơn hàng: %s", order.getOrderNumber()), "");
        this.type = NotifyType.ORDER;
        this.objectId = order.getId();
        this.userId = order.getCreatedBy();
    }
}
