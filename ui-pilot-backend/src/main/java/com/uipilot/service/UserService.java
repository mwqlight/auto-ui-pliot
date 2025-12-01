package com.uipilot.service;

import com.uipilot.dto.request.UserCreateRequest;
import com.uipilot.dto.request.UserUpdateRequest;
import com.uipilot.dto.response.UserResponse;
import com.uipilot.entity.Permission;
import com.uipilot.entity.Role;
import com.uipilot.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

/**
 * 用户服务接口
 * 
 * @author UI Pilot Team
 */
public interface UserService extends UserDetailsService {

    /**
     * 创建用户
     */
    UserResponse createUser(UserCreateRequest request);

    /**
     * 更新用户
     */
    UserResponse updateUser(Long id, UserUpdateRequest request);

    /**
     * 根据ID获取用户
     */
    UserResponse getUserById(Long id);

    /**
     * 根据用户名获取用户
     */
    UserResponse getUserByUsername(String username);

    /**
     * 获取当前登录用户信息
     */
    UserResponse getCurrentUser();

    /**
     * 获取用户列表（分页）
     */
    Page<UserResponse> getUsers(Pageable pageable);

    /**
     * 搜索用户
     */
    Page<UserResponse> searchUsers(String keyword, Pageable pageable);

    /**
     * 删除用户（逻辑删除）
     */
    void deleteUser(Long id);

    /**
     * 重置用户密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 更新用户角色
     */
    void updateUserRole(Long id, String role);

    /**
     * 为用户分配角色
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色列表
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 获取用户的权限列表
     */
    List<Permission> getUserPermissions(Long userId);

    /**
     * 检查用户是否拥有指定角色
     */
    boolean hasRole(Long userId, String roleCode);

    /**
     * 检查用户是否拥有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);

    /**
     * 更新用户最后登录信息
     */
    void updateLastLoginInfo(Long id, String ip);

    /**
     * 检查用户名是否可用
     */
    boolean checkUsernameAvailable(String username);

    /**
     * 检查邮箱是否可用
     */
    boolean checkEmailAvailable(String email);

    /**
     * 检查手机号是否可用
     */
    boolean checkPhoneAvailable(String phone);

    /**
     * 获取用户统计信息
     */
    UserStatistics getStatistics();

    /**
     * 用户统计信息类
     */
    class UserStatistics {
        private Long totalUsers;
        private Long activeUsers;
        private Long adminUsers;
        private Long todayLoginUsers;

        public UserStatistics() {}

        public UserStatistics(Long totalUsers, Long activeUsers, Long adminUsers, Long todayLoginUsers) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
            this.adminUsers = adminUsers;
            this.todayLoginUsers = todayLoginUsers;
        }

        // getter and setter methods
        public Long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }
        
        public Long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(Long activeUsers) { this.activeUsers = activeUsers; }
        
        public Long getAdminUsers() { return adminUsers; }
        public void setAdminUsers(Long adminUsers) { this.adminUsers = adminUsers; }
        
        public Long getTodayLoginUsers() { return todayLoginUsers; }
        public void setTodayLoginUsers(Long todayLoginUsers) { this.todayLoginUsers = todayLoginUsers; }
    }
}