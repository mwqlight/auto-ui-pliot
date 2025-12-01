package com.uipilot.service.impl;

import com.uipilot.dto.request.ComponentCreateRequest;
import com.uipilot.dto.request.ComponentUpdateRequest;
import com.uipilot.dto.response.ComponentResponse;
import com.uipilot.entity.Component;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.ComponentRepository;
import com.uipilot.service.ComponentService;
import com.uipilot.service.UserSecurityService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 组件服务实现类
 * 
 * @author UI Pilot Team
 */
@Service
@RequiredArgsConstructor
public class ComponentServiceImpl implements ComponentService {
    
    private static final Logger log = LoggerFactory.getLogger(ComponentServiceImpl.class);

    private final ComponentRepository componentRepository;
    private final UserSecurityService userSecurityService;

    @Override
    @Transactional
    public ComponentResponse createComponent(ComponentCreateRequest request) {
        log.info("创建组件: {}", request.getName());

        // 检查名称是否重复（同一用户下）
        if (componentRepository.existsByNameAndCreateByAndDeletedFalse(
                request.getName(), userSecurityService.getCurrentUserId())) {
            throw new BusinessException("组件名称已存在");
        }

        // 创建组件实体
        Component component = new Component();
        component.setName(request.getName());
        component.setDescription(request.getDescription());
        component.setType(request.getType());
        component.setCategory(request.getCategory());
        component.setTags(request.getTags());
        component.setConfig(request.getConfig());
        component.setCode(request.getCode());
        component.setDocumentation(request.getDocumentation());
        component.setThumbnail(request.getThumbnail());
        component.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : false);
        component.setStatus("DRAFT");
        component.setDownloadCount(0);
        component.setFavoriteCount(0);
        component.setDeleted(false);
        component.setCreateBy(userSecurityService.getCurrentUserId());

        Component savedComponent = componentRepository.save(component);
        log.info("组件创建成功, ID: {}", savedComponent.getId());

        return convertToResponse(savedComponent);
    }

    @Override
    @Transactional
    public ComponentResponse updateComponent(Long id, ComponentUpdateRequest request) {
        log.info("更新组件, ID: {}", id);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(component.getCreateBy())) {
            throw new BusinessException("无权限修改此组件");
        }

        // 更新字段
        if (request.getName() != null) {
            // 检查名称是否重复（排除当前组件）
            if (componentRepository.existsByNameAndCreateByAndDeletedFalseAndIdNot(
                    request.getName(), userSecurityService.getCurrentUserId(), id)) {
                throw new BusinessException("组件名称已存在");
            }
            component.setName(request.getName());
        }
        
        if (request.getDescription() != null) {
            component.setDescription(request.getDescription());
        }
        
        if (request.getType() != null) {
            component.setType(request.getType());
        }
        
        if (request.getCategory() != null) {
            component.setCategory(request.getCategory());
        }
        
        if (request.getTags() != null) {
            component.setTags(request.getTags());
        }
        
        if (request.getConfig() != null) {
            component.setConfig(request.getConfig());
        }
        
        if (request.getCode() != null) {
            component.setCode(request.getCode());
        }
        
        if (request.getDocumentation() != null) {
            component.setDocumentation(request.getDocumentation());
        }
        
        if (request.getThumbnail() != null) {
            component.setThumbnail(request.getThumbnail());
        }
        
        if (request.getIsPublic() != null) {
            component.setIsPublic(request.getIsPublic());
        }
        
        if (request.getStatus() != null) {
            component.setStatus(request.getStatus());
        }

        component.setUpdatedAt(LocalDateTime.now());
        Component updatedComponent = componentRepository.save(component);
        log.info("组件更新成功, ID: {}", updatedComponent.getId());

        return convertToResponse(updatedComponent);
    }

    @Override
    public ComponentResponse getComponentById(Long id) {
        log.info("获取组件详情, ID: {}", id);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限：公开组件或自己的组件
        if (!component.getIsPublic() && !userSecurityService.isCurrentUser(component.getCreateBy())) {
            throw new BusinessException("无权限查看此组件");
        }

        return convertToResponse(component);
    }

    @Override
    public Page<ComponentResponse> getUserComponents(Pageable pageable) {
        log.info("获取用户组件列表");

        Page<Component> components = componentRepository.findByCreateByAndDeletedFalse(
                userSecurityService.getCurrentUserId(), pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> getPublicComponents(Pageable pageable) {
        log.info("获取公开组件列表");

        Page<Component> components = componentRepository.findByIsPublicTrueAndDeletedFalse(pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> getPopularComponents(Pageable pageable) {
        log.info("获取热门组件列表");

        Page<Component> components = componentRepository.findPopularComponents(pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> getLatestComponents(Pageable pageable) {
        log.info("获取最新组件列表");

        Page<Component> components = componentRepository.findLatestComponents(pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> searchComponents(String keyword, Pageable pageable) {
        log.info("搜索组件, 关键词: {}", keyword);

        Specification<Component> spec = (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String likeKeyword = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likeKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), likeKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("tags")), likeKeyword),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("category")), likeKeyword)
            );
        };

        Page<Component> components = componentRepository.findAll(spec, pageable);
        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> getComponentsByCategory(String category, Pageable pageable) {
        log.info("按分类获取组件, 分类: {}", category);

        Page<Component> components = componentRepository.findByCategoryAndDeletedFalse(category, pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    public Page<ComponentResponse> getComponentsByType(String type, Pageable pageable) {
        log.info("按类型获取组件, 类型: {}", type);

        Page<Component> components = componentRepository.findByTypeAndDeletedFalse(type, pageable);

        return components.map(this::convertToResponse);
    }

    @Override
    @Transactional
    public void deleteComponent(Long id) {
        log.info("删除组件, ID: {}", id);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(component.getCreatedBy())) {
            throw new BusinessException("无权限删除此组件");
        }

        component.setIsDeleted(true);
        component.setUpdatedAt(LocalDateTime.now());
        componentRepository.save(component);
        log.info("组件删除成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void updateComponentStatus(Long id, String status) {
        log.info("更新组件状态, ID: {}, 状态: {}", id, status);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(component.getCreatedBy())) {
            throw new BusinessException("无权限修改此组件");
        }

        component.setStatus(status);
        component.setUpdatedAt(LocalDateTime.now());
        componentRepository.save(component);
        log.info("组件状态更新成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void updateComponentPublicStatus(Long id, Boolean isPublic) {
        log.info("更新组件公开状态, ID: {}, 公开状态: {}", id, isPublic);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限
        if (!userSecurityService.isCurrentUser(component.getCreatedBy())) {
            throw new BusinessException("无权限修改此组件");
        }

        component.setIsPublic(isPublic);
        component.setUpdatedAt(LocalDateTime.now());
        componentRepository.save(component);
        log.info("组件公开状态更新成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void incrementDownloadCount(Long id) {
        log.info("增加组件下载次数, ID: {}", id);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        component.setDownloadCount(component.getDownloadCount() + 1);
        component.setUpdatedAt(LocalDateTime.now());
        componentRepository.save(component);
        log.info("组件下载次数增加成功, ID: {}", id);
    }

    @Override
    @Transactional
    public void incrementFavoriteCount(Long id) {
        log.info("增加组件收藏次数, ID: {}", id);

        Component component = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        component.setFavoriteCount(component.getFavoriteCount() + 1);
        component.setUpdatedAt(LocalDateTime.now());
        componentRepository.save(component);
        log.info("组件收藏次数增加成功, ID: {}", id);
    }

    @Override
    @Transactional
    public ComponentResponse copyComponent(Long id) {
        log.info("复制组件, ID: {}", id);

        Component originalComponent = componentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("组件不存在"));

        // 检查权限：公开组件或自己的组件
        if (!originalComponent.getIsPublic() && !userSecurityService.isCurrentUser(originalComponent.getCreatedBy())) {
            throw new BusinessException("无权限复制此组件");
        }

        // 创建新组件
        Component newComponent = new Component();
        newComponent.setName(originalComponent.getName() + " - 副本");
        newComponent.setDescription(originalComponent.getDescription());
        newComponent.setType(originalComponent.getType());
        newComponent.setCategory(originalComponent.getCategory());
        newComponent.setTags(originalComponent.getTags());
        newComponent.setConfig(originalComponent.getConfig());
        newComponent.setCode(originalComponent.getCode());
        newComponent.setDocumentation(originalComponent.getDocumentation());
        newComponent.setThumbnail(originalComponent.getThumbnail());
        newComponent.setIsPublic(false); // 副本默认不公开
        newComponent.setStatus("DRAFT");
        newComponent.setDownloadCount(0);
        newComponent.setFavoriteCount(0);
        newComponent.setIsDeleted(false);
        newComponent.setCreatedBy(userSecurityService.getCurrentUserId());

        Component savedComponent = componentRepository.save(newComponent);
        log.info("组件复制成功, 新组件ID: {}", savedComponent.getId());

        return convertToResponse(savedComponent);
    }

    @Override
    public ComponentStatistics getStatistics() {
        log.info("获取组件统计信息");

        Long totalComponents = Long.valueOf(componentRepository.countByDeletedFalse());
        Long userComponents = Long.valueOf(componentRepository.countByCreateByAndDeletedFalse(userSecurityService.getCurrentUserId()));
        Long publishedComponents = Long.valueOf(componentRepository.countByIsPublicTrueAndDeletedFalse());
        Long uiComponents = Long.valueOf(componentRepository.countByTypeAndDeletedFalse("UI"));
        Long layoutComponents = Long.valueOf(componentRepository.countByTypeAndDeletedFalse("LAYOUT"));
        Long chartComponents = Long.valueOf(componentRepository.countByTypeAndDeletedFalse("CHART"));

        return new ComponentStatistics(totalComponents, userComponents, publishedComponents, uiComponents, layoutComponents, chartComponents);
    }

    /**
     * 将Component实体转换为ComponentResponse
     */
    private ComponentResponse convertToResponse(Component component) {
        ComponentResponse response = new ComponentResponse();
        response.setId(component.getId());
        response.setName(component.getName());
        response.setDescription(component.getDescription());
        response.setType(component.getType());
        response.setCategory(component.getCategory());
        response.setTags(component.getTags());
        response.setConfig(component.getConfig());
        response.setCode(component.getCode());
        response.setDocumentation(component.getDocumentation());
        response.setThumbnail(component.getThumbnail());
        response.setStatus(component.getStatus());
        response.setIsPublic(component.getIsPublic());
        response.setIsDeleted(component.getIsDeleted());
        response.setDownloadCount(component.getDownloadCount().longValue());
        response.setFavoriteCount(component.getFavoriteCount().longValue());
        response.setCreatedBy(component.getCreatedBy());
        response.setCreatedAt(component.getCreatedAt());
        response.setUpdatedAt(component.getUpdatedAt());
        
        // 这里可以添加创建者名称的查询逻辑
        response.setCreatedByName("用户" + component.getCreatedBy());
        
        return response;
    }
}