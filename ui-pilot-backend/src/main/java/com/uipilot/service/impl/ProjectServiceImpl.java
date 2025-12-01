package com.uipilot.service.impl;

import com.uipilot.dto.request.ProjectCreateRequest;
import com.uipilot.dto.request.ProjectUpdateRequest;
import com.uipilot.dto.response.ProjectResponse;
import com.uipilot.entity.Project;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.ProjectRepository;
import com.uipilot.service.ProjectService;
import com.uipilot.service.UserSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 项目服务实现类
 * 
 * @author UI Pilot Team
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {
    
    // 手动添加log变量，因为Lombok可能未正确工作
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final UserSecurityService userSecurityService;

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        log.info("创建项目: {}", request.getName());

        // 检查项目名称是否已存在
        if (projectRepository.existsByNameAndCreateBy(
                request.getName(), userSecurityService.getCurrentUserId())) {
            throw new BusinessException("项目名称已存在");
        }

        // 创建项目实体
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setType(request.getType());
        project.setFramework(request.getFramework());
        project.setTags(request.getTags());
        project.setConfig(request.getConfig());
        project.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : false);
        project.setStatus("DRAFT");
        project.setBuildStatus("NOT_STARTED");
        project.setIsDeleted(false);
        project.setCreatedBy(userSecurityService.getCurrentUserId());

        Project savedProject = projectRepository.save(project);
        log.info("项目创建成功, ID: {}", savedProject.getId());

        return convertToResponse(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectUpdateRequest request) {
        log.info("更新项目, ID: {}", id);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限修改此项目");
        }

        // 更新字段
        if (request.getName() != null) {
            // 检查名称是否重复（排除当前项目）
            // 这里需要自定义查询方法，暂时简化处理
            if (projectRepository.existsByNameAndCreateBy(
                    request.getName(), userSecurityService.getCurrentUserId())) {
                throw new BusinessException("项目名称已存在");
            }
            project.setName(request.getName());
        }
        
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        
        if (request.getType() != null) {
            project.setType(request.getType());
        }
        
        if (request.getFramework() != null) {
            project.setFramework(request.getFramework());
        }
        
        if (request.getTags() != null) {
            project.setTags(request.getTags());
        }
        
        if (request.getConfig() != null) {
            project.setConfig(request.getConfig());
        }
        
        if (request.getIsPublic() != null) {
            project.setIsPublic(request.getIsPublic());
        }
        
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }

        project.setUpdatedAt(LocalDateTime.now());
        Project updatedProject = projectRepository.save(project);
        log.info("项目更新成功, ID: {}", updatedProject.getId());

        return convertToResponse(updatedProject);
    }

    @Override
    public ProjectResponse getProjectById(Long id) {
        log.info("获取项目详情, ID: {}", id);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限：公开项目或自己的项目
        if (!project.getIsPublic() && !userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限查看此项目");
        }

        return convertToResponse(project);
    }

    @Override
    public Page<ProjectResponse> getUserProjects(Pageable pageable) {
        log.info("获取用户项目列表");

        // 这里需要自定义分页查询方法，暂时使用通用查询
        Specification<Project> spec = (root, query, criteriaBuilder) -> 
            criteriaBuilder.and(
                criteriaBuilder.equal(root.get("createBy"), userSecurityService.getCurrentUserId()),
                criteriaBuilder.equal(root.get("deleted"), false)
            );
        Page<Project> projects = projectRepository.findAll(spec, pageable);

        return projects.map(this::convertToResponse);
    }

    @Override
    public Page<ProjectResponse> getPublicProjects(Pageable pageable) {
        log.info("获取公开项目列表");

        // 这里需要自定义分页查询方法，暂时使用通用查询
        Specification<Project> spec = (root, query, criteriaBuilder) -> 
            criteriaBuilder.and(
                criteriaBuilder.equal(root.get("isPublic"), true),
                criteriaBuilder.equal(root.get("deleted"), false)
            );
        Page<Project> projects = projectRepository.findAll(spec, pageable);

        return projects.map(this::convertToResponse);
    }

    @Override
    public Page<ProjectResponse> searchProjects(String keyword, Pageable pageable) {
        log.info("搜索项目, 关键词: {}", keyword);

        Specification<Project> spec = (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String likeKeyword = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likeKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), likeKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("tags")), likeKeyword)
            );
        };

        Page<Project> projects = projectRepository.findAll(spec, pageable);
        return projects.map(this::convertToResponse);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        log.info("删除项目, ID: {}", id);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限删除此项目");
        }

        project.setIsDeleted(true);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
        log.info("项目删除成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void updateProjectStatus(Long id, String status) {
        log.info("更新项目状态, ID: {}, 状态: {}", id, status);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限修改此项目");
        }

        project.setStatus(status);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
        log.info("项目状态更新成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void updateBuildStatus(Long id, String buildStatus) {
        log.info("更新项目构建状态, ID: {}, 构建状态: {}", id, buildStatus);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限修改此项目");
        }

        project.setBuildStatus(buildStatus);
        project.setUpdatedAt(LocalDateTime.now());
        projectRepository.save(project);
        log.info("项目构建状态更新成功, ID: {}", id);
    }

    @Override
    @Transactional
    public ProjectResponse copyProject(Long id) {
        log.info("复制项目, ID: {}", id);

        Project originalProject = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限：公开项目或自己的项目
        if (!originalProject.getIsPublic() && !userSecurityService.isCurrentUser(originalProject.getCreatedBy())) {
            throw new BusinessException("无权限复制此项目");
        }

        // 创建新项目
        Project newProject = new Project();
        newProject.setName(originalProject.getName() + " - 副本");
        newProject.setDescription(originalProject.getDescription());
        newProject.setType(originalProject.getType());
        newProject.setFramework(originalProject.getFramework());
        newProject.setTags(originalProject.getTags());
        newProject.setConfig(originalProject.getConfig());
        newProject.setIsPublic(false); // 副本默认不公开
        newProject.setStatus("DRAFT");
        newProject.setBuildStatus("NOT_STARTED");
        newProject.setIsDeleted(false);
        newProject.setCreatedBy(userSecurityService.getCurrentUserId());

        Project savedProject = projectRepository.save(newProject);
        log.info("项目复制成功, 新项目ID: {}", savedProject.getId());

        return convertToResponse(savedProject);
    }

    @Override
    public String exportProjectCode(Long id) {
        log.info("导出项目代码, ID: {}", id);

        Project project = projectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("项目不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(project.getCreatedBy())) {
            throw new BusinessException("无权限导出此项目");
        }

        // 这里应该实现实际的代码导出逻辑
        // 简化实现：返回项目配置
        return project.getConfig();
    }

    @Override
    public ProjectStatistics getStatistics() {
        log.info("获取项目统计信息");

        // 这里需要自定义统计查询方法，暂时简化实现
        Long totalProjects = projectRepository.countByDeletedFalse();
        Long userProjects = projectRepository.countByCreateByAndDeletedFalse(userSecurityService.getCurrentUserId());
        Long publishedProjects = projectRepository.countByIsPublicTrueAndDeletedFalse();
        // 类型统计暂时简化
        Long webProjects = 0L;
        Long mobileProjects = 0L;

        return new ProjectStatistics(totalProjects, userProjects, publishedProjects, webProjects, mobileProjects);
    }

    /**
     * 将Project实体转换为ProjectResponse
     */
    private ProjectResponse convertToResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setType(project.getType());
        response.setFramework(project.getFramework());
        response.setTags(project.getTags());
        response.setConfig(project.getConfig());
        response.setStatus(project.getStatus());
        response.setBuildStatus(project.getBuildStatus());
        response.setIsPublic(project.getIsPublic());
        response.setIsDeleted(project.getIsDeleted());
        response.setCreatedBy(project.getCreatedBy());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        response.setStatistics(project.getStatistics());
        
        // 这里可以添加创建者名称的查询逻辑
        response.setCreatedByName("用户" + project.getCreatedBy());
        
        return response;
    }
}