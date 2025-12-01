package com.uipilot.controller;

import com.uipilot.common.Result;
import com.uipilot.dto.request.LoginRequest;
import com.uipilot.dto.request.RegisterRequest;
import com.uipilot.dto.response.AuthResponse;
import com.uipilot.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 
 * @author UI Pilot Team
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "认证管理", description = "用户认证相关的API接口")
@RequiredArgsConstructor
public class AuthController {
    
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码登录")
    public Result<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求, 用户名: {}", request.getUsername());
        AuthResponse response = authService.login(request);
        return Result.success(response);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户")
    public Result<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求, 用户名: {}", request.getUsername());
        AuthResponse response = authService.register(request);
        return Result.success(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌", description = "使用刷新令牌获取新的访问令牌")
    public Result<AuthResponse> refreshToken(@RequestParam String refreshToken) {
        log.info("刷新令牌请求");
        AuthResponse response = authService.refreshToken(refreshToken);
        return Result.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出系统")
    public Result<Void> logout() {
        log.info("用户登出请求");
        authService.logout();
        return Result.success();
    }
}