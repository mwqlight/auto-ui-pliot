package com.uipilot.repository;

import com.uipilot.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 权限数据访问接口
 * 
 * @author UI Pilot Team
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    /**
     * 根据权限代码查找权限
     */
    Optional<Permission> findByCode(String code);

    /**
     * 根据权限代码查找权限（忽略删除状态）
     */
    Optional<Permission> findByCodeAndDeletedFalse(String code);

    /**
     * 查找所有启用的权限
     */
    List<Permission> findByStatusAndDeletedFalse(Integer status);

    /**
     * 根据类型查找权限
     */
    List<Permission> findByTypeAndStatusAndDeletedFalse(String type, Integer status);

    /**
     * 根据角色ID查找权限列表
     */
    @Query(value = "SELECT p.* FROM permission p WHERE p.id IN (SELECT rp.permission_id FROM role_permission rp WHERE rp.role_id = :roleId) AND p.status = 1 AND p.deleted = false", nativeQuery = true)
    List<Permission> findByRoleId(Long roleId);

    /**
     * 根据用户ID查找权限列表
     */
    @Query(value = "SELECT DISTINCT p.* FROM permission p WHERE p.id IN (SELECT rp.permission_id FROM role_permission rp WHERE rp.role_id IN (SELECT ur.role_id FROM user_role ur WHERE ur.user_id = :userId)) AND p.status = 1 AND p.deleted = false", nativeQuery = true)
    List<Permission> findByUserId(Long userId);
}