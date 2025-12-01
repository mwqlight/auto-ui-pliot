package com.uipilot.repository;

import com.uipilot.entity.Collaboration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 协作关系数据访问层
 */
@Repository
public interface CollaborationRepository extends JpaRepository<Collaboration, Long> {
    
    /**
     * 根据项目ID查找协作关系
     */
    List<Collaboration> findByProjectIdAndDeletedFalse(Long projectId);
    
    /**
     * 根据用户ID查找协作关系
     */
    List<Collaboration> findByUserIdAndDeletedFalse(Long userId);
    
    /**
     * 根据项目和用户查找协作关系
     */
    Optional<Collaboration> findByProjectIdAndUserIdAndDeletedFalse(Long projectId, Long userId);
    
    /**
     * 检查用户是否有项目访问权限
     */
    @Query("SELECT COUNT(c) > 0 FROM Collaboration c WHERE c.projectId = :projectId AND c.userId = :userId AND c.deleted = false AND c.status = 'accepted'")
    boolean hasAccessToProject(@Param("projectId") Long projectId, @Param("userId") Long userId);
    
    /**
     * 检查用户是否有项目编辑权限
     */
    @Query("SELECT COUNT(c) > 0 FROM Collaboration c WHERE c.projectId = :projectId AND c.userId = :userId AND c.deleted = false AND c.status = 'accepted' AND c.role IN ('owner', 'editor')")
    boolean hasEditPermission(@Param("projectId") Long projectId, @Param("userId") Long userId);
    
    /**
     * 查找待处理的协作邀请
     */
    List<Collaboration> findByUserIdAndStatusAndDeletedFalse(String userId, String status);
}