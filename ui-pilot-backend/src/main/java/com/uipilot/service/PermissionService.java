package com.uipilot.service;

import com.uipilot.entity.Permission;

import java.util.List;

/**
 * 权限服务接口
 * 
 * @author UI Pilot Team
 */
public interface PermissionService {

    /**
     * 获取所有权限列表
     */
    List<Permission> getAllPermissions();

    /**
     * 根据ID获取权限
     */
    Permission getPermissionById(Long id);

    /**
     * 根据权限代码获取权限
     */
    Permission getPermissionByCode(String code);

    /**
     * 创建权限
     */
    Permission createPermission(Permission permission);

    /**
     * 更新权限
     */
    Permission updatePermission(Long id, Permission permission);

    /**
     * 删除权限（逻辑删除）
     */
    void deletePermission(Long id);

    /**
     * 根据用户ID获取权限列表
     */
    List<Permission> getPermissionsByUserId(Long userId);

    /**
     * 根据角色ID获取权限列表
     */
    List<Permission> getPermissionsByRoleId(Long roleId);

    /**
     * 检查用户是否拥有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);
}