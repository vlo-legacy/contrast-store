package vn.f19.contrast.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatisticsDto {
    private Long totalOrders;
    private Long totalProducts;
    private Long totalCompletedOrders;
    private Long totalCancelledOrders;
    private Long totalPendingOrders;
    private Long totalProcessingOrders;
    private UserStatisticsDto userStatistics;
} 