package com.uipilot.service;

import com.uipilot.dto.request.ComponentCreateRequest;
import com.uipilot.dto.request.ComponentUpdateRequest;
import com.uipilot.dto.response.ComponentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * 组件服务接口
 * 
 * @author UI Pilot Team
 */
public interface ComponentService {

    /**
     * 创建组件
     */
    ComponentResponse createComponent(ComponentCreateRequest request);

    /**
     * 更新组件
     */
    ComponentResponse updateComponent(Long id, ComponentUpdateRequest request);

    /**
     * 根据ID获取组件
     */
    ComponentResponse getComponentById(Long id);

    /**
     * 获取用户组件列表（分页）
     */
    Page<ComponentResponse> getUserComponents(Pageable pageable);

    /**
     * 获取公开组件列表（分页）
     */
    Page<ComponentResponse> getPublicComponents(Pageable pageable);

    /**
     * 获取热门组件列表（分页）
     */
    Page<ComponentResponse> getPopularComponents(Pageable pageable);

    /**
     * 获取最新组件列表（分页）
     */
    Page<ComponentResponse> getLatestComponents(Pageable pageable);

    /**
     * 搜索组件
     */
    Page<ComponentResponse> searchComponents(String keyword, Pageable pageable);

    /**
     * 按分类获取组件
     */
    Page<ComponentResponse> getComponentsByCategory(String category, Pageable pageable);

    /**
     * 按类型获取组件
     */
    Page<ComponentResponse> getComponentsByType(String type, Pageable pageable);

    /**
     * 删除组件（逻辑删除）
     */
    void deleteComponent(Long id);

    /**
     * 更新组件状态
     */
    void updateComponentStatus(Long id, String status);

    /**
     * 更新组件公开状态
     */
    void updateComponentPublicStatus(Long id, Boolean isPublic);

    /**
     * 增加组件下载次数
     */
    void incrementDownloadCount(Long id);

    /**
     * 增加组件收藏次数
     */
    void incrementFavoriteCount(Long id);

    /**
     * 复制组件
     */
    ComponentResponse copyComponent(Long id);

    /**
     * 获取组件统计信息
     */
    ComponentStatistics getStatistics();

    /**
     * 组件统计信息类
     */
    class ComponentStatistics {
        private Long totalComponents;
        private Long userComponents;
        private Long publishedComponents;
        private Long uiComponents;
        private Long layoutComponents;
        private Long chartComponents;

        public ComponentStatistics() {}

        public ComponentStatistics(Long totalComponents, Long userComponents, Long publishedComponents, 
                                 Long uiComponents, Long layoutComponents, Long chartComponents) {
            this.totalComponents = totalComponents;
            this.userComponents = userComponents;
            this.publishedComponents = publishedComponents;
            this.uiComponents = uiComponents;
            this.layoutComponents = layoutComponents;
            this.chartComponents = chartComponents;
        }

        // getter and setter methods
        public Long getTotalComponents() { return totalComponents; }
        public void setTotalComponents(Long totalComponents) { this.totalComponents = totalComponents; }
        
        public Long getUserComponents() { return userComponents; }
        public void setUserComponents(Long userComponents) { this.userComponents = userComponents; }
        
        public Long getPublishedComponents() { return publishedComponents; }
        public void setPublishedComponents(Long publishedComponents) { this.publishedComponents = publishedComponents; }
        
        public Long getUiComponents() { return uiComponents; }
        public void setUiComponents(Long uiComponents) { this.uiComponents = uiComponents; }
        
        public Long getLayoutComponents() { return layoutComponents; }
        public void setLayoutComponents(Long layoutComponents) { this.layoutComponents = layoutComponents; }
        
        public Long getChartComponents() { return chartComponents; }
        public void setChartComponents(Long chartComponents) { this.chartComponents = chartComponents; }
    }
}