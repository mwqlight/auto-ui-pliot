package com.uipilot.service;

import com.uipilot.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 * 
 * @author UI Pilot Team
 */
public interface RoleService {

    /**
     * 获取所有角色列表
     */
    List<Role> getAllRoles();

    /**
     * 根据ID获取角色
     */
    Role getRoleById(Long id);

    /**
     * 根据角色代码获取角色
     */
    Role getRoleByCode(String code);

    /**
     * 创建角色
     */
    Role createRole(Role role);

    /**
     * 更新角色
     */
    Role updateRole(Long id, Role role);

    /**
     * 删除角色（逻辑删除）
     */
    void deleteRole(Long id);

    /**
     * 根据用户ID获取角色列表
     */
    List<Role> getRolesByUserId(Long userId);

    /**
     * 为用户分配角色
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);

    /**
     * 为角色分配权限
     */
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);

    /**
     * 检查用户是否拥有指定角色
     */
    boolean hasRole(Long userId, String roleCode);
}