package com.reservation.dto;

import com.reservation.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private Long id;
    private String username;
    private String realName;
    private String role;
    
    public static LoginResponse of(String token, User user) {
        return new LoginResponse(
            token,
            user.getId(),
            user.getUsername(),
            user.getRealName(),
            user.getRole()
        );
    }
}
