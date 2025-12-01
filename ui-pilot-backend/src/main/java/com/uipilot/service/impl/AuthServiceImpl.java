package com.uipilot.service.impl;

import com.uipilot.dto.request.LoginRequest;
import com.uipilot.dto.request.RegisterRequest;
import com.uipilot.dto.response.AuthResponse;
import com.uipilot.dto.response.UserResponse;
import com.uipilot.entity.User;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.UserRepository;
import com.uipilot.service.AuthService;
import com.uipilot.service.UserService;
import com.uipilot.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 * 
 * @author UI Pilot Team
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("用户登录: {}", request.getUsername());

        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 获取用户信息
            User user = userRepository.findByUsernameAndDeletedFalse(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户不存在"));

            // 检查用户状态
            if (!"ACTIVE".equals(user.getStatus())) {
                throw new BusinessException("用户状态异常，无法登录");
            }

            // 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userRepository.save(user);

            // 生成令牌
            String accessToken = jwtUtil.generateAccessToken(request.getUsername());
            String refreshToken = jwtUtil.generateRefreshToken(request.getUsername());

            // 获取用户信息
            UserResponse userResponse = userService.getUserById(user.getId());

            // 构建响应
            AuthResponse response = new AuthResponse();
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setExpiresIn(jwtUtil.getExpiration());
            response.setUser(userResponse);

            log.info("用户登录成功: {}", request.getUsername());
            return response;

        } catch (Exception e) {
            log.error("用户登录失败: {}", request.getUsername(), e);
            throw new BusinessException("用户名或密码错误");
        }
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("用户注册: {}", request.getUsername());

        // 检查用户名是否已存在
        if (userRepository.existsByUsernameAndDeletedFalse(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }

        // 检查手机号是否已存在
        if (request.getPhone() != null && 
            userRepository.existsByPhoneAndDeletedFalse(request.getPhone())) {
            throw new BusinessException("手机号已被注册");
        }

        // 创建用户
        com.uipilot.dto.request.UserCreateRequest createRequest = new com.uipilot.dto.request.UserCreateRequest();
        createRequest.setUsername(request.getUsername());
        createRequest.setPassword(request.getPassword());
        createRequest.setEmail(request.getEmail());
        createRequest.setPhone(request.getPhone());
        createRequest.setNickname(request.getNickname());

        UserResponse userResponse = userService.createUser(createRequest);

        // 生成令牌
        String accessToken = jwtUtil.generateAccessToken(request.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(request.getUsername());

        // 构建响应
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(jwtUtil.getExpiration());
        response.setUser(userResponse);

        log.info("用户注册成功: {}", request.getUsername());
        return response;
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        log.info("刷新令牌");

        try {
            // 验证刷新令牌
            if (!jwtUtil.validateToken(refreshToken)) {
                throw new BusinessException("刷新令牌无效或已过期");
            }

            // 提取用户名
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            
            // 检查用户是否存在
            User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));

            // 检查用户状态
            if (!"ACTIVE".equals(user.getStatus())) {
                throw new BusinessException("用户状态异常");
            }

            // 生成新的访问令牌
            String newAccessToken = jwtUtil.generateAccessToken(username);

            // 构建响应
            AuthResponse response = new AuthResponse();
            response.setAccessToken(newAccessToken);
            response.setRefreshToken(refreshToken); // 返回原刷新令牌
            response.setExpiresIn(jwtUtil.getExpiration());

            log.info("令牌刷新成功: {}", username);
            return response;

        } catch (Exception e) {
            log.error("刷新令牌失败", e);
            throw new BusinessException("刷新令牌失败");
        }
    }

    @Override
    public void logout() {
        log.info("用户登出");
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            SecurityContextHolder.clearContext();
            log.info("用户登出成功: {}", authentication.getName());
        }
    }
}