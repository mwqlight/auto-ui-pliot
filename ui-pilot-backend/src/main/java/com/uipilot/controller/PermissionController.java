package com.uipilot.controller;

import com.uipilot.common.Result;
import com.uipilot.dto.request.PermissionCreateRequest;
import com.uipilot.dto.request.PermissionUpdateRequest;
import com.uipilot.entity.Permission;
import com.uipilot.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 * 
 * @author UI Pilot Team
 */
@Slf4j
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限管理相关接口")
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @Operation(summary = "获取所有权限列表")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取权限")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<Permission> getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "根据权限代码获取权限")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<Permission> getPermissionByCode(@PathVariable String code) {
        Permission permission = permissionService.getPermissionByCode(code);
        return Result.success(permission);
    }

    @PostMapping
    @Operation(summary = "创建权限")
    @PreAuthorize("hasPermission('permission:create')")
    public Result<Permission> createPermission(@Validated @RequestBody PermissionCreateRequest request) {
        Permission permission = new Permission();
        permission.setCode(request.getCode());
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setType(request.getType());
        permission.setPath(request.getPath());
        permission.setMethod(request.getMethod());
        permission.setParentId(request.getParentId());
        permission.setSortOrder(request.getSortOrder());

        Permission createdPermission = permissionService.createPermission(permission);
        return Result.success(createdPermission);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新权限")
    @PreAuthorize("hasPermission('permission:update')")
    public Result<Permission> updatePermission(@PathVariable Long id, 
                                              @Validated @RequestBody PermissionUpdateRequest request) {
        Permission permission = new Permission();
        permission.setCode(request.getCode());
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setType(request.getType());
        permission.setPath(request.getPath());
        permission.setMethod(request.getMethod());
        permission.setParentId(request.getParentId());
        permission.setSortOrder(request.getSortOrder());
        permission.setStatus(request.getStatus());

        Permission updatedPermission = permissionService.updatePermission(id, permission);
        return Result.success(updatedPermission);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限")
    @PreAuthorize("hasPermission('permission:delete')")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户的权限列表")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<List<Permission>> getPermissionsByUserId(@PathVariable Long userId) {
        List<Permission> permissions = permissionService.getPermissionsByUserId(userId);
        return Result.success(permissions);
    }

    @GetMapping("/role/{roleId}")
    @Operation(summary = "获取角色的权限列表")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<List<Permission>> getPermissionsByRoleId(@PathVariable Long roleId) {
        List<Permission> permissions = permissionService.getPermissionsByRoleId(roleId);
        return Result.success(permissions);
    }

    @GetMapping("/check")
    @Operation(summary = "检查用户是否拥有指定权限")
    @PreAuthorize("hasPermission('permission:read')")
    public Result<Boolean> checkPermission(@RequestParam Long userId, 
                                          @RequestParam String permissionCode) {
        boolean hasPermission = permissionService.hasPermission(userId, permissionCode);
        return Result.success(hasPermission);
    }
}