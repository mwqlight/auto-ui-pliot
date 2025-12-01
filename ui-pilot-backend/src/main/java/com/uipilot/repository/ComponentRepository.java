package com.uipilot.repository;

import com.uipilot.entity.Component;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 组件数据访问层
 * 
 * @author UI Pilot Team
 */
@Repository
public interface ComponentRepository extends JpaRepository<Component, Long>, JpaSpecificationExecutor<Component> {

    /**
     * 根据创建人查找组件列表
     */
    List<Component> findByCreateBy(Long createBy);

    /**
     * 根据组件类型查找组件列表
     */
    List<Component> findByType(String type);

    /**
     * 根据组件分类查找组件列表
     */
    List<Component> findByCategory(String category);

    /**
     * 根据组件状态查找组件列表
     */
    List<Component> findByStatus(String status);

    /**
     * 根据是否公开查找组件列表
     */
    List<Component> findByIsPublic(Boolean isPublic);

    /**
     * 根据创建人和状态查找组件列表
     */
    List<Component> findByCreateByAndStatus(Long createBy, String status);

    /**
     * 根据组件名称和创建人查找组件
     */
    Optional<Component> findByNameAndCreateBy(String name, Long createBy);

    /**
     * 检查组件名称是否存在（同一用户下）
     */
    boolean existsByNameAndCreateBy(String name, Long createBy);
    
    /**
     * 检查组件名称是否存在（同一用户下，未删除）
     */
    boolean existsByNameAndCreateByAndDeletedFalse(String name, Long createBy);

    /**
     * 更新组件状态
     */
    @Modifying
    @Query("UPDATE Component c SET c.status = :status WHERE c.id = :id")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新组件公开状态
     */
    @Modifying
    @Query("UPDATE Component c SET c.isPublic = :isPublic WHERE c.id = :id")
    void updatePublicStatus(@Param("id") Long id, @Param("isPublic") Boolean isPublic);

    /**
     * 增加组件下载次数
     */
    @Modifying
    @Query("UPDATE Component c SET c.downloadCount = c.downloadCount + 1 WHERE c.id = :id")
    void incrementDownloadCount(@Param("id") Long id);

    /**
     * 增加组件收藏次数
     */
    @Modifying
    @Query("UPDATE Component c SET c.favoriteCount = c.favoriteCount + 1 WHERE c.id = :id")
    void incrementFavoriteCount(@Param("id") Long id);

    /**
     * 逻辑删除组件
     */
    @Modifying
    @Query("UPDATE Component c SET c.deleted = true WHERE c.id = :id")
    void softDelete(@Param("id") Long id);

    /**
     * 统计用户组件数量
     */
    @Query("SELECT COUNT(c) FROM Component c WHERE c.createBy = :createBy AND c.deleted = false")
    long countByCreateBy(@Param("createBy") Long createBy);

    /**
     * 查找热门组件（按下载次数排序）
     */
    @Query("SELECT c FROM Component c WHERE c.deleted = false AND c.isPublic = true AND c.status = 'published' ORDER BY c.downloadCount DESC")
    Page<Component> findPopularComponents(Pageable pageable);

    /**
     * 查找最新组件
     */
    @Query("SELECT c FROM Component c WHERE c.deleted = false AND c.isPublic = true AND c.status = 'published' ORDER BY c.createTime DESC")
    Page<Component> findLatestComponents(Pageable pageable);

    /**
     * 根据标签查找组件（JSON数组包含指定标签）
     */
    @Query("SELECT c FROM Component c WHERE c.deleted = false AND c.isPublic = true AND c.status = 'published' AND c.tags LIKE %:tag%")
    List<Component> findByTag(@Param("tag") String tag);

    /**
     * 统计各类型组件数量
     */
    @Query("SELECT c.type, COUNT(c) FROM Component c WHERE c.deleted = false AND c.isPublic = true GROUP BY c.type")
    List<Object[]> countByType();

    /**
     * 统计各分类组件数量
     */
    @Query("SELECT c.category, COUNT(c) FROM Component c WHERE c.deleted = false AND c.isPublic = true GROUP BY c.category")
    List<Object[]> countByCategory();

    /**
     * 查找用户收藏的组件
     */
    @Query(value = "SELECT c.* FROM component c WHERE c.deleted = false AND c.id IN (SELECT fc.component_id FROM favorite_component fc WHERE fc.user_id = :userId)", nativeQuery = true)
    List<Component> findUserFavorites(@Param("userId") Long userId);

    /**
     * 搜索组件（按名称和描述）
     */
    @Query("SELECT c FROM Component c WHERE c.deleted = false AND c.isPublic = true AND c.status = 'published' AND (c.name LIKE %:keyword% OR c.description LIKE %:keyword%)")
    List<Component> searchComponents(@Param("keyword") String keyword);

    /**
     * 根据ID和未删除状态查找组件
     */
    Optional<Component> findByIdAndDeletedFalse(Long id);
    
    /**
     * 根据创建人和未删除状态查找组件（分页）
     */
    Page<Component> findByCreateByAndDeletedFalse(Long createBy, Pageable pageable);
    
    /**
     * 根据公开状态和未删除状态查找组件（分页）
     */
    Page<Component> findByIsPublicTrueAndDeletedFalse(Pageable pageable);
    
    /**
     * 根据分类和未删除状态查找组件（分页）
     */
    Page<Component> findByCategoryAndDeletedFalse(String category, Pageable pageable);
    
    /**
     * 根据类型和未删除状态查找组件（分页）
     */
    Page<Component> findByTypeAndDeletedFalse(String type, Pageable pageable);
    
    /**
     * 统计用户组件数量（未删除）
     */
    long countByCreateByAndDeletedFalse(Long createBy);
    
    /**
     * 检查同一用户下是否存在相同名称的组件（排除指定ID）
     */
    boolean existsByNameAndCreateByAndDeletedFalseAndIdNot(String name, Long createBy, Long id);
    
    /**
     * 统计所有未删除的组件数量
     */
    long countByDeletedFalse();

    /**
     * 统计公开且未删除的组件数量
     */
    long countByIsPublicTrueAndDeletedFalse();

    /**
     * 统计指定类型且未删除的组件数量
     */
    long countByTypeAndDeletedFalse(String type);
}