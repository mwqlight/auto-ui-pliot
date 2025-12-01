package com.uipilot.repository;

import com.uipilot.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色权限关联数据访问层
 * 
 * @author UI Pilot Team
 */
@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {

    /**
     * 根据角色ID查找权限ID列表
     */
    @Query("SELECT rp.permissionId FROM RolePermission rp WHERE rp.roleId = :roleId AND rp.deleted = false")
    List<Long> findPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据角色ID列表查找权限ID列表
     */
    @Query("SELECT rp.permissionId FROM RolePermission rp WHERE rp.roleId IN :roleIds AND rp.deleted = false")
    List<Long> findPermissionIdsByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 检查角色是否拥有指定权限
     */
    @Query("SELECT COUNT(rp) > 0 FROM RolePermission rp WHERE rp.roleId = :roleId AND rp.permissionId = :permissionId AND rp.deleted = false")
    boolean existsByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 根据角色ID和权限ID查找关联
     */
    @Query("SELECT rp FROM RolePermission rp WHERE rp.roleId = :roleId AND rp.permissionId = :permissionId AND rp.deleted = false")
    RolePermission findByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

    /**
     * 根据角色ID删除所有权限关联（软删除）
     */
    @Query("UPDATE RolePermission rp SET rp.deleted = true WHERE rp.roleId = :roleId")
    void deleteByRoleId(@Param("roleId") Long roleId);
}