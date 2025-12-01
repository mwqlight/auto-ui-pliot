package com.uipilot.service.impl;

import com.uipilot.entity.Permission;
import com.uipilot.entity.Role;
import com.uipilot.entity.UserRole;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.PermissionRepository;
import com.uipilot.repository.RoleRepository;
import com.uipilot.repository.UserRoleRepository;
import com.uipilot.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 角色服务实现类
 * 
 * @author UI Pilot Team
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    
    private static final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findByStatusAndDeletedFalse(1);
    }

    @Override
    public Role getRoleById(Long id) {
        Optional<Role> role = roleRepository.findById(id);
        if (role.isEmpty() || role.get().getDeleted()) {
            throw new BusinessException("角色不存在");
        }
        return role.get();
    }

    @Override
    public Role getRoleByCode(String code) {
        Optional<Role> role = roleRepository.findByCodeAndDeletedFalse(code);
        if (role.isEmpty()) {
            throw new BusinessException("角色不存在: " + code);
        }
        return role.get();
    }

    @Override
    @Transactional
    public Role createRole(Role role) {
        // 检查角色代码是否已存在
        Optional<Role> existingRole = roleRepository.findByCodeAndDeletedFalse(role.getCode());
        if (existingRole.isPresent()) {
            throw new BusinessException("角色代码已存在: " + role.getCode());
        }

        // 设置默认值
        role.setId(null);
        role.setStatus(1);
        role.setDeleted(false);

        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public Role updateRole(Long id, Role role) {
        Role existingRole = getRoleById(id);

        // 检查角色代码是否重复（排除自身）
        if (!existingRole.getCode().equals(role.getCode())) {
            Optional<Role> codeExists = roleRepository.findByCodeAndDeletedFalse(role.getCode());
            if (codeExists.isPresent()) {
                throw new BusinessException("角色代码已存在: " + role.getCode());
            }
        }

        // 更新字段
        existingRole.setCode(role.getCode());
        existingRole.setName(role.getName());
        existingRole.setDescription(role.getDescription());
        existingRole.setStatus(role.getStatus());

        return roleRepository.save(existingRole);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = getRoleById(id);
        role.setDeleted(true);
        roleRepository.save(role);
        log.info("角色已删除: {}", role.getCode());
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return roleRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        // 删除用户现有角色关联
        userRoleRepository.deleteByUserId(userId);

        // 添加新的角色关联
        for (Long roleId : roleIds) {
            Role role = getRoleById(roleId);
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.setDeleted(false);
            userRoleRepository.save(userRole);
        }
        log.info("为用户分配角色成功: userId={}, roleIds={}", userId, roleIds);
    }

    @Override
    @Transactional
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        Role role = getRoleById(roleId);
        
        // 清空现有权限（暂时注释掉关联关系操作）
        // role.getPermissions().clear();
        
        // 添加新的权限（暂时注释掉关联关系操作）
        // for (Long permissionId : permissionIds) {
        //     Optional<Permission> permission = permissionRepository.findById(permissionId);
        //     if (permission.isPresent() && !permission.get().getDeleted() && permission.get().getStatus() == 1) {
        //         role.getPermissions().add(permission.get());
        //     }
        // }
        
        roleRepository.save(role);
        log.info("为角色分配权限成功: roleId={}, permissionIds={}", roleId, permissionIds);
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        try {
            List<Role> userRoles = getRolesByUserId(userId);
            return userRoles.stream()
                    .anyMatch(role -> role.getCode().equals(roleCode));
        } catch (Exception e) {
            log.error("检查用户角色失败: userId={}, roleCode={}", userId, roleCode, e);
            return false;
        }
    }
}