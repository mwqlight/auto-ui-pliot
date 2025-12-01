package com.uipilot.dto.response;

import lombok.Data;

/**
 * 认证响应DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class AuthResponse {
    
    // 手动添加setter方法，因为Lombok可能未正确工作
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    
    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
    
    public void setUser(UserResponse user) {
        this.user = user;
    }

    private String accessToken;

    private String refreshToken;

    private String tokenType = "Bearer";

    private Long expiresIn;

    private UserResponse user;
}