package com.uipilot.repository;

import com.uipilot.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目数据访问层
 * 
 * @author UI Pilot Team
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    /**
     * 根据创建人查找项目列表
     */
    List<Project> findByCreateBy(Long createBy);

    /**
     * 根据创建人和状态查找项目列表
     */
    List<Project> findByCreateByAndStatus(Long createBy, String status);

    /**
     * 根据项目名称和创建人查找项目
     */
    Optional<Project> findByNameAndCreateBy(String name, Long createBy);

    /**
     * 根据项目类型查找项目列表
     */
    List<Project> findByType(String type);

    /**
     * 根据项目框架查找项目列表
     */
    List<Project> findByFramework(String framework);

    /**
     * 根据项目状态查找项目列表
     */
    List<Project> findByStatus(String status);

    /**
     * 检查项目名称是否存在（同一用户下）
     */
    boolean existsByNameAndCreateBy(String name, Long createBy);

    /**
     * 更新项目状态
     */
    @Modifying
    @Query("UPDATE Project p SET p.status = :status WHERE p.id = :id")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 更新项目构建状态
     */
    @Modifying
    @Query("UPDATE Project p SET p.buildStatus = :buildStatus, p.lastBuildTime = CURRENT_TIMESTAMP WHERE p.id = :id")
    void updateBuildStatus(@Param("id") Long id, @Param("buildStatus") String buildStatus);

    /**
     * 逻辑删除项目
     */
    @Modifying
    @Query("UPDATE Project p SET p.deleted = true WHERE p.id = :id")
    void softDelete(@Param("id") Long id);

    /**
     * 统计用户项目数量
     */
    @Query("SELECT COUNT(p) FROM Project p WHERE p.createBy = :createBy AND p.deleted = false")
    long countByCreateBy(@Param("createBy") Long createBy);

    /**
     * 查找最近更新的项目
     */
    @Query("SELECT p FROM Project p WHERE p.deleted = false ORDER BY p.updateTime DESC")
    List<Project> findRecentProjects();

    /**
     * 根据标签查找项目（JSON数组包含指定标签）
     */
    @Query("SELECT p FROM Project p WHERE p.deleted = false AND p.tags LIKE %:tag%")
    List<Project> findByTag(@Param("tag") String tag);

    /**
     * 查找公开项目列表
     */
    @Query("SELECT p FROM Project p WHERE p.deleted = false AND p.status = 'published' ORDER BY p.createTime DESC")
    List<Project> findPublicProjects();

    /**
     * 统计各类型项目数量
     */
    @Query("SELECT p.type, COUNT(p) FROM Project p WHERE p.deleted = false GROUP BY p.type")
    List<Object[]> countByType();

    /**
     * 统计各框架项目数量
     */
    @Query("SELECT p.framework, COUNT(p) FROM Project p WHERE p.deleted = false GROUP BY p.framework")
    List<Object[]> countByFramework();

    /**
     * 根据ID和未删除状态查找项目
     */
    Optional<Project> findByIdAndDeletedFalse(Long id);

    /**
     * 统计未删除的项目数量
     */
    long countByDeletedFalse();

    /**
     * 根据创建人和未删除状态统计项目数量
     */
    long countByCreateByAndDeletedFalse(Long createBy);

    /**
     * 统计公开且未删除的项目数量
     */
    long countByIsPublicTrueAndDeletedFalse();
}