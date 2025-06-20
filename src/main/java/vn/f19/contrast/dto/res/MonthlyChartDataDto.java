package vn.f19.contrast.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyChartDataDto {
    private Integer year;
    private Integer currentMonth;
    private List<MonthlyDataPoint> monthlyData;
    private BigDecimal totalYearToDate;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyDataPoint {
        private Integer month;
        private String monthName;
        private BigDecimal amount;
    }
} 