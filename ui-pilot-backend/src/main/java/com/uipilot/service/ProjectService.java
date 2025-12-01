package com.uipilot.service;

import com.uipilot.dto.request.ProjectCreateRequest;
import com.uipilot.dto.request.ProjectUpdateRequest;
import com.uipilot.dto.response.ProjectResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 项目服务接口
 * 
 * @author UI Pilot Team
 */
public interface ProjectService {

    /**
     * 创建项目
     */
    ProjectResponse createProject(ProjectCreateRequest request);

    /**
     * 更新项目
     */
    ProjectResponse updateProject(Long id, ProjectUpdateRequest request);

    /**
     * 根据ID获取项目
     */
    ProjectResponse getProjectById(Long id);

    /**
     * 获取用户项目列表（分页）
     */
    Page<ProjectResponse> getUserProjects(Pageable pageable);

    /**
     * 获取公开项目列表（分页）
     */
    Page<ProjectResponse> getPublicProjects(Pageable pageable);

    /**
     * 搜索项目
     */
    Page<ProjectResponse> searchProjects(String keyword, Pageable pageable);

    /**
     * 删除项目（逻辑删除）
     */
    void deleteProject(Long id);

    /**
     * 更新项目状态
     */
    void updateProjectStatus(Long id, String status);

    /**
     * 更新项目构建状态
     */
    void updateBuildStatus(Long id, String buildStatus);

    /**
     * 复制项目
     */
    ProjectResponse copyProject(Long id);

    /**
     * 导出项目代码
     */
    String exportProjectCode(Long id);

    /**
     * 获取项目统计信息
     */
    ProjectStatistics getStatistics();

    /**
     * 项目统计信息类
     */
    class ProjectStatistics {
        private Long totalProjects;
        private Long userProjects;
        private Long publishedProjects;
        private Long webProjects;
        private Long mobileProjects;

        public ProjectStatistics() {}

        public ProjectStatistics(Long totalProjects, Long userProjects, Long publishedProjects, 
                               Long webProjects, Long mobileProjects) {
            this.totalProjects = totalProjects;
            this.userProjects = userProjects;
            this.publishedProjects = publishedProjects;
            this.webProjects = webProjects;
            this.mobileProjects = mobileProjects;
        }

        // getter and setter methods
        public Long getTotalProjects() { return totalProjects; }
        public void setTotalProjects(Long totalProjects) { this.totalProjects = totalProjects; }
        
        public Long getUserProjects() { return userProjects; }
        public void setUserProjects(Long userProjects) { this.userProjects = userProjects; }
        
        public Long getPublishedProjects() { return publishedProjects; }
        public void setPublishedProjects(Long publishedProjects) { this.publishedProjects = publishedProjects; }
        
        public Long getWebProjects() { return webProjects; }
        public void setWebProjects(Long webProjects) { this.webProjects = webProjects; }
        
        public Long getMobileProjects() { return mobileProjects; }
        public void setMobileProjects(Long mobileProjects) { this.mobileProjects = mobileProjects; }
    }
}