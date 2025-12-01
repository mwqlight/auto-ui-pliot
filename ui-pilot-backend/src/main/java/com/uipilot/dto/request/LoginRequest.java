package com.uipilot.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class LoginRequest {
    
    // 手动添加getter方法，因为Lombok可能未正确工作
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}