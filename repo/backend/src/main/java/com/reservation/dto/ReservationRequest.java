package com.reservation.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 创建预约请求DTO
 */
@Data
public class ReservationRequest {
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;
    
    @NotNull(message = "预约日期不能为空")
    private LocalDate reserveDate;
    
    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;
    
    private String purpose;
    private String remark;
}
