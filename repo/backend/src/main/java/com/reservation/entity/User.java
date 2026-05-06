package com.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String role;  // ADMIN, USER
    private Integer status;  // 1: 启用, 0: 禁用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
