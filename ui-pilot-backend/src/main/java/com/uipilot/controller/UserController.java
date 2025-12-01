package com.uipilot.controller;

import com.uipilot.common.Result;
import com.uipilot.dto.request.UserCreateRequest;
import com.uipilot.dto.request.UserUpdateRequest;
import com.uipilot.dto.response.UserResponse;
import com.uipilot.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 用户控制器
 * 
 * @author UI Pilot Team
 */
@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @Operation(summary = "创建用户", description = "创建新用户")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse user = userService.createUser(request);
        return Result.success(user);
    }

    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的信息")
    @GetMapping("/current")
    public Result<UserResponse> getCurrentUser() {
        UserResponse user = userService.getCurrentUser();
        return Result.success(user);
    }

    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurityService.isCurrentUser(#id)")
    public Result<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return Result.success(user);
    }

    @Operation(summary = "更新用户信息", description = "更新用户信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userSecurityService.isCurrentUser(#id)")
    public Result<UserResponse> updateUser(@PathVariable Long id, 
                                         @Valid @RequestBody UserUpdateRequest request) {
        UserResponse user = userService.updateUser(id, request);
        return Result.success(user);
    }

    @Operation(summary = "获取用户列表", description = "分页获取用户列表")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserResponse>> getUsers(
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段", example = "createTime") @RequestParam(defaultValue = "createTime") String sort,
            @Parameter(description = "排序方向", example = "desc") @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<UserResponse> users = userService.getUsers(pageable);
        return Result.success(users);
    }

    @Operation(summary = "搜索用户", description = "根据关键词搜索用户")
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserResponse>> searchUsers(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<UserResponse> users = userService.searchUsers(keyword, pageable);
        return Result.success(users);
    }

    @Operation(summary = "删除用户", description = "逻辑删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "重置用户密码", description = "重置用户密码")
    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, 
                                     @Parameter(description = "新密码") @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }

    @Operation(summary = "更新用户状态", description = "更新用户状态（启用/禁用）")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long id, 
                                        @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "更新用户角色", description = "更新用户角色")
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateUserRole(@PathVariable Long id, 
                                     @Parameter(description = "角色") @RequestParam String role) {
        userService.updateUserRole(id, role);
        return Result.success();
    }

    @Operation(summary = "检查用户名是否可用", description = "检查用户名是否已被使用")
    @GetMapping("/check-username")
    public Result<Boolean> checkUsernameAvailable(@RequestParam String username) {
        boolean available = userService.checkUsernameAvailable(username);
        return Result.success(available);
    }

    @Operation(summary = "检查邮箱是否可用", description = "检查邮箱是否已被使用")
    @GetMapping("/check-email")
    public Result<Boolean> checkEmailAvailable(@RequestParam String email) {
        boolean available = userService.checkEmailAvailable(email);
        return Result.success(available);
    }

    @Operation(summary = "检查手机号是否可用", description = "检查手机号是否已被使用")
    @GetMapping("/check-phone")
    public Result<Boolean> checkPhoneAvailable(@RequestParam String phone) {
        boolean available = userService.checkPhoneAvailable(phone);
        return Result.success(available);
    }

    @Operation(summary = "获取用户统计信息", description = "获取用户相关的统计信息")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserService.UserStatistics> getStatistics() {
        UserService.UserStatistics statistics = userService.getStatistics();
        return Result.success(statistics);
    }
}