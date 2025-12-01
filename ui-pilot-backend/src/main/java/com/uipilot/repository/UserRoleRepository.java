package com.uipilot.repository;

import com.uipilot.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import java.util.List;

/**
 * 用户角色关联数据访问接口
 * 
 * @author UI Pilot Team
 */
@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    /**
     * 根据用户ID查找用户角色关联
     */
    List<UserRole> findByUserIdAndDeletedFalse(Long userId);

    /**
     * 根据用户ID和角色ID查找用户角色关联
     */
    Optional<UserRole> findByUserIdAndRoleIdAndDeletedFalse(Long userId, Long roleId);

    /**
     * 根据用户ID删除用户角色关联（逻辑删除）
     */
    @Modifying
    @Query("UPDATE UserRole ur SET ur.deleted = true WHERE ur.userId = :userId")
    void deleteByUserId(Long userId);

    /**
     * 根据用户ID和角色ID列表批量插入用户角色关联
     */
    @Modifying
    @Query(value = "INSERT INTO user_role (user_id, role_id, create_time, deleted) VALUES (:userId, :roleId, NOW(), false)", nativeQuery = true)
    void insertUserRole(Long userId, Long roleId);
}