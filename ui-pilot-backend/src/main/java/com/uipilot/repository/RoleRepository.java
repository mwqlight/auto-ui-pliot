package com.uipilot.repository;

import com.uipilot.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 角色数据访问接口
 * 
 * @author UI Pilot Team
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * 根据角色代码查找角色
     */
    Optional<Role> findByCode(String code);

    /**
     * 根据角色代码查找角色（忽略删除状态）
     */
    Optional<Role> findByCodeAndDeletedFalse(String code);

    /**
     * 查找所有启用的角色
     */
    List<Role> findByStatusAndDeletedFalse(Integer status);

    /**
     * 根据用户ID查找角色列表
     */
    @Query(value = "SELECT DISTINCT r.* FROM role r JOIN user_role ur ON r.id = ur.role_id WHERE ur.user_id = :userId AND r.status = 1 AND r.deleted = false", nativeQuery = true)
    List<Role> findByUserId(Long userId);
}