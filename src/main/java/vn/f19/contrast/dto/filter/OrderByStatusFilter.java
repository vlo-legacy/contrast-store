package vn.f19.contrast.dto.filter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.f19.contrast.constant.OrderStatus;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderByStatusFilter {
    private List<OrderStatus> statuses;
    private String orderCode;
    private Long storeId;
}
