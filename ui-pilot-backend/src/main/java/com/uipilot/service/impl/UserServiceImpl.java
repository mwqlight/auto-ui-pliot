package com.uipilot.service.impl;

import com.uipilot.common.Result;
import com.uipilot.dto.request.UserCreateRequest;
import com.uipilot.dto.request.UserUpdateRequest;
import com.uipilot.dto.response.UserResponse;
import com.uipilot.entity.Permission;
import com.uipilot.entity.Role;
import com.uipilot.entity.User;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.UserRepository;
import com.uipilot.service.RoleService;
import com.uipilot.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 用户服务实现类
 * 
 * @author UI Pilot Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw BusinessException.USER_EXISTS;
        }

        // 检查邮箱是否已存在
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw BusinessException.of(10014, "邮箱已存在");
        }

        // 检查手机号是否已存在
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw BusinessException.of(10015, "手机号已存在");
        }

        // 创建用户实体
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(request.getNickname());
        user.setAvatar(request.getAvatar());
        user.setRole(request.getRole() != null ? request.getRole() : "user");
        user.setDescription(request.getDescription());
        user.setSettings(request.getSettings());

        User savedUser = userRepository.save(user);
        log.info("创建用户成功: {}", savedUser.getUsername());

        return convertToResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);

        // 检查邮箱是否被其他用户使用
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw BusinessException.of(10014, "邮箱已被其他用户使用");
            }
            user.setEmail(request.getEmail());
        }

        // 检查手机号是否被其他用户使用
        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
            Optional<User> existingUser = userRepository.findByPhone(request.getPhone());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw BusinessException.of(10015, "手机号已被其他用户使用");
            }
            user.setPhone(request.getPhone());
        }

        // 更新用户信息
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getDescription() != null) {
            user.setDescription(request.getDescription());
        }
        if (request.getSettings() != null) {
            user.setSettings(request.getSettings());
        }

        User updatedUser = userRepository.save(user);
        log.info("更新用户成功: {}", updatedUser.getUsername());

        return convertToResponse(updatedUser);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        return convertToResponse(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        return convertToResponse(user);
    }

    @Override
    public UserResponse getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return getUserByUsername(username);
    }

    @Override
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    @Override
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        // 这里可以使用Specification进行复杂查询
        // 简化实现：按用户名、邮箱、手机号搜索
        return userRepository.findAll((root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            String likeKeyword = "%" + keyword + "%";
            return criteriaBuilder.or(
                criteriaBuilder.like(root.get("username"), likeKeyword),
                criteriaBuilder.like(root.get("email"), likeKeyword),
                criteriaBuilder.like(root.get("phone"), likeKeyword),
                criteriaBuilder.like(root.get("nickname"), likeKeyword)
            );
        }, pageable).map(this::convertToResponse);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        userRepository.softDelete(id);
        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("重置用户密码成功: {}", user.getUsername());
    }

    @Override
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        userRepository.updateStatus(id, status);
        log.info("更新用户状态成功: {}, 状态: {}", user.getUsername(), status);
    }

    @Override
    @Transactional
    public void updateUserRole(Long id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        user.setRole(role);
        userRepository.save(user);
        log.info("更新用户角色成功: {}, 角色: {}", user.getUsername(), role);
    }

    @Override
    @Transactional
    public void updateLastLoginInfo(Long id, String ip) {
        userRepository.updateLastLoginInfo(id, LocalDateTime.now(), ip);
        log.info("更新用户最后登录信息: {}, IP: {}", id, ip);
    }

    @Override
    public boolean checkUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
    public boolean checkEmailAvailable(String email) {
        return email == null || !userRepository.existsByEmail(email);
    }

    @Override
    public boolean checkPhoneAvailable(String phone) {
        return phone == null || !userRepository.existsByPhone(phone);
    }

    @Override
    public UserStatistics getStatistics() {
        Long totalUsers = userRepository.count();
        Long activeUsers = userRepository.countActiveUsers();
        Long adminUsers = userRepository.countByRole("admin");
        // 简化实现：统计今天登录的用户数
        Long todayLoginUsers = userRepository.findRecentLoginUsers().stream()
                .filter(user -> user.getLastLoginTime() != null && 
                        user.getLastLoginTime().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .count();

        return new UserStatistics(totalUsers, activeUsers, adminUsers, todayLoginUsers);
    }

    /**
     * 将User实体转换为UserResponse
     */
    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setStatus(user.getStatus());
        response.setRole(user.getRole());
        response.setLastLoginTime(user.getLastLoginTime());
        response.setLastLoginIp(user.getLastLoginIp());
        response.setCreateTime(user.getCreateTime());
        response.setUpdateTime(user.getUpdateTime());
        response.setDescription(user.getDescription());
        response.setSettings(user.getSettings());
        return response;
    }

    @Override
    @Transactional
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        
        // 调用角色服务分配角色
        roleService.assignRolesToUser(userId, roleIds);
        log.info("为用户分配角色成功: userId={}, roleIds={}", userId, roleIds);
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        
        return roleService.getRolesByUserId(userId);
    }

    @Override
    public List<Permission> getUserPermissions(Long userId) {
        // 检查用户是否存在
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.USER_NOT_FOUND);
        
        // 这里需要调用权限服务获取用户权限
        // 简化实现：直接返回空列表，实际应该调用权限服务
        return List.of();
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        try {
            return roleService.hasRole(userId, roleCode);
        } catch (Exception e) {
            log.error("检查用户角色失败: userId={}, roleCode={}", userId, roleCode, e);
            return false;
        }
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        try {
            // 这里需要调用权限服务检查权限
            // 简化实现：直接返回false，实际应该调用权限服务
            return false;
        } catch (Exception e) {
            log.error("检查用户权限失败: userId={}, permissionCode={}", userId, permissionCode, e);
            return false;
        }
    }

    @Override
    public org.springframework.security.core.userdetails.UserDetails loadUserByUsername(String username) throws org.springframework.security.core.userdetails.UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("用户不存在: " + username));

        // 获取用户角色和权限
        List<Role> roles = roleService.getRolesByUserId(user.getId());
        List<Permission> permissions = getUserPermissions(user.getId());

        // 构建权限列表
        List<org.springframework.security.core.GrantedAuthority> authorities = new ArrayList<>();
        
        // 添加角色权限
        for (Role role : roles) {
            authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role.getCode()));
        }
        
        // 添加具体权限
        for (Permission permission : permissions) {
            authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority(permission.getCode()));
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(user.getStatus() != 1)
                .build();
    }
}