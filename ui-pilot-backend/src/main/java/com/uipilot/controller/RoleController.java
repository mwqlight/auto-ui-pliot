package com.uipilot.controller;

import com.uipilot.common.Result;
import com.uipilot.dto.request.RoleCreateRequest;
import com.uipilot.dto.request.RoleUpdateRequest;
import com.uipilot.entity.Role;
import com.uipilot.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 
 * @author UI Pilot Team
 */
@Slf4j
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色管理相关接口")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @Operation(summary = "获取所有角色列表")
    @PreAuthorize("hasPermission('role:read')")
    public Result<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取角色")
    @PreAuthorize("hasPermission('role:read')")
    public Result<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return Result.success(role);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "根据角色代码获取角色")
    @PreAuthorize("hasPermission('role:read')")
    public Result<Role> getRoleByCode(@PathVariable String code) {
        Role role = roleService.getRoleByCode(code);
        return Result.success(role);
    }

    @PostMapping
    @Operation(summary = "创建角色")
    @PreAuthorize("hasPermission('role:create')")
    public Result<Role> createRole(@Validated @RequestBody RoleCreateRequest request) {
        Role role = new Role();
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setStatus(request.getStatus());

        Role createdRole = roleService.createRole(role);
        
        // 如果提供了权限ID列表，为角色分配权限
        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
            roleService.assignPermissionsToRole(createdRole.getId(), request.getPermissionIds());
        }
        
        return Result.success(createdRole);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新角色")
    @PreAuthorize("hasPermission('role:update')")
    public Result<Role> updateRole(@PathVariable Long id, 
                                  @Validated @RequestBody RoleUpdateRequest request) {
        Role role = new Role();
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setStatus(request.getStatus());

        Role updatedRole = roleService.updateRole(id, role);
        return Result.success(updatedRole);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    @PreAuthorize("hasPermission('role:delete')")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户的角色列表")
    @PreAuthorize("hasPermission('role:read')")
    public Result<List<Role>> getRolesByUserId(@PathVariable Long userId) {
        List<Role> roles = roleService.getRolesByUserId(userId);
        return Result.success(roles);
    }

    @PostMapping("/{userId}/assign")
    @Operation(summary = "为用户分配角色")
    @PreAuthorize("hasPermission('role:assign')")
    public Result<Void> assignRolesToUser(@PathVariable Long userId, 
                                         @RequestBody List<Long> roleIds) {
        roleService.assignRolesToUser(userId, roleIds);
        return Result.success();
    }

    @PostMapping("/{roleId}/permissions")
    @Operation(summary = "为角色分配权限")
    @PreAuthorize("hasPermission('role:assign')")
    public Result<Void> assignPermissionsToRole(@PathVariable Long roleId, 
                                               @RequestBody List<Long> permissionIds) {
        roleService.assignPermissionsToRole(roleId, permissionIds);
        return Result.success();
    }

    @GetMapping("/check")
    @Operation(summary = "检查用户是否拥有指定角色")
    @PreAuthorize("hasPermission('role:read')")
    public Result<Boolean> checkRole(@RequestParam Long userId, 
                                    @RequestParam String roleCode) {
        boolean hasRole = roleService.hasRole(userId, roleCode);
        return Result.success(hasRole);
    }
}