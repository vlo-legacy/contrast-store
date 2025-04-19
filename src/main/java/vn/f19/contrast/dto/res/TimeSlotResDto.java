package vn.f19.contrast.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin khung giờ nhận hàng")
public class TimeSlotResDto {
    
    @Schema(description = "Thời gian bắt đầu của khung giờ", example = "20:15")
    private LocalTime startTime;
    
    @Schema(description = "Thời gian kết thúc của khung giờ", example = "20:30")
    private LocalTime endTime;
    
    @Schema(description = "Trạng thái khung giờ", example = "true")
    private Boolean available;
} 