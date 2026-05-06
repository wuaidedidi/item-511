package com.reservation.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 预约实体类
 */
@Data
public class Reservation {
    private Long id;
    private Long userId;
    private Long resourceId;
    private LocalDate reserveDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String purpose;
    private String status;  // PENDING, APPROVED, REJECTED, CANCELLED
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 关联字段（非数据库字段）
    private String username;
    private String userRealName;
    private String resourceName;
    private String resourceType;
}
