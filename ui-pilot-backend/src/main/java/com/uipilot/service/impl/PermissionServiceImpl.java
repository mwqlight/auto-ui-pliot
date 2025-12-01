package com.uipilot.service.impl;

import com.uipilot.entity.Permission;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.PermissionRepository;
import com.uipilot.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 权限服务实现类
 * 
 * @author UI Pilot Team
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    
    private static final Logger log = LoggerFactory.getLogger(PermissionServiceImpl.class);

    private final PermissionRepository permissionRepository;

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findByStatusAndDeletedFalse(1);
    }

    @Override
    public Permission getPermissionById(Long id) {
        Optional<Permission> permission = permissionRepository.findById(id);
        if (permission.isEmpty() || permission.get().getDeleted()) {
            throw new BusinessException("权限不存在");
        }
        return permission.get();
    }

    @Override
    public Permission getPermissionByCode(String code) {
        Optional<Permission> permission = permissionRepository.findByCodeAndDeletedFalse(code);
        if (permission.isEmpty()) {
            throw new BusinessException("权限不存在: " + code);
        }
        return permission.get();
    }

    @Override
    @Transactional
    public Permission createPermission(Permission permission) {
        // 检查权限代码是否已存在
        Optional<Permission> existingPermission = permissionRepository.findByCodeAndDeletedFalse(permission.getCode());
        if (existingPermission.isPresent()) {
            throw new BusinessException("权限代码已存在: " + permission.getCode());
        }

        // 设置默认值
        permission.setId(null);
        permission.setStatus(1);
        permission.setDeleted(false);

        return permissionRepository.save(permission);
    }

    @Override
    @Transactional
    public Permission updatePermission(Long id, Permission permission) {
        Permission existingPermission = getPermissionById(id);

        // 检查权限代码是否重复（排除自身）
        if (!existingPermission.getCode().equals(permission.getCode())) {
            Optional<Permission> codeExists = permissionRepository.findByCodeAndDeletedFalse(permission.getCode());
            if (codeExists.isPresent()) {
                throw new BusinessException("权限代码已存在: " + permission.getCode());
            }
        }

        // 更新字段
        existingPermission.setCode(permission.getCode());
        existingPermission.setName(permission.getName());
        existingPermission.setDescription(permission.getDescription());
        existingPermission.setType(permission.getType());
        existingPermission.setPath(permission.getPath());
        existingPermission.setMethod(permission.getMethod());
        existingPermission.setParentId(permission.getParentId());
        existingPermission.setSortOrder(permission.getSortOrder());
        existingPermission.setStatus(permission.getStatus());

        return permissionRepository.save(existingPermission);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        Permission permission = getPermissionById(id);
        permission.setDeleted(true);
        permissionRepository.save(permission);
        log.info("权限已删除: {}", permission.getCode());
    }

    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        // 这里需要实现根据用户ID获取权限的逻辑
        // 简化实现：返回空列表，实际应该通过用户角色关联查询权限
        return List.of();
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        // 这里需要实现根据角色ID获取权限的逻辑
        // 简化实现：返回空列表，实际应该通过角色权限关联查询权限
        return List.of();
    }

    @Override
    public boolean hasPermission(Long userId, String permissionCode) {
        try {
            List<Permission> userPermissions = getPermissionsByUserId(userId);
            return userPermissions.stream()
                    .anyMatch(permission -> permission.getCode().equals(permissionCode));
        } catch (Exception e) {
            log.error("检查用户权限失败: userId={}, permissionCode={}", userId, permissionCode, e);
            return false;
        }
    }
}