package com.uipilot.service;

import com.uipilot.dto.request.LoginRequest;
import com.uipilot.dto.request.RegisterRequest;
import com.uipilot.dto.response.AuthResponse;

/**
 * 认证服务接口
 * 
 * @author UI Pilot Team
 */
public interface AuthService {

    /**
     * 用户登录
     */
    AuthResponse login(LoginRequest request);

    /**
     * 用户注册
     */
    AuthResponse register(RegisterRequest request);

    /**
     * 刷新令牌
     */
    AuthResponse refreshToken(String refreshToken);

    /**
     * 用户登出
     */
    void logout();
}