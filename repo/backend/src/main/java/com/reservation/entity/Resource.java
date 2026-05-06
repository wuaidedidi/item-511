package com.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 资源实体类
 */
@Data
public class Resource {
    private Long id;
    private String name;
    private String type;
    private String location;
    private String description;
    private Integer status;  // 1: 可用, 0: 不可用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
