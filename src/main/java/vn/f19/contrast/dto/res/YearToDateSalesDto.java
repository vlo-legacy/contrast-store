package vn.f19.contrast.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class YearToDateSalesDto {
    private Integer year;
    private Integer currentMonth;
    private BigDecimal totalAmountYearToDate;
    private String description;
} 