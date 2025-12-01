package com.uipilot.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 项目实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "project")
@EntityListeners(AuditingEntityListener.class)
public class Project {
    
    // 手动添加必要的setter方法，因为Lombok可能未正确工作
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public void setFramework(String framework) {
        this.framework = framework;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public void setConfig(String config) {
        this.config = config;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public Long getId() {
        return id;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public Long getCreatedBy() {
        return createBy;
    }
    
    public void setCreatedBy(Long createBy) {
        this.createBy = createBy;
    }
    
    public Boolean getIsDeleted() {
        return deleted;
    }
    
    public void setIsDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
    
    public void setBuildStatus(String buildStatus) {
        this.buildStatus = buildStatus;
    }
    
    public String getConfig() {
        return config;
    }
    
    public String getTags() {
        return tags;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getBuildStatus() {
        return buildStatus;
    }
    
    public LocalDateTime getCreatedAt() {
        return createTime;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updateTime;
    }
    
    public String getStatistics() {
        return statistics;
    }
    
    // 手动添加缺少的getter方法
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getType() {
        return type;
    }
    
    public String getFramework() {
        return framework;
    }
    
    public String getCoverImage() {
        return coverImage;
    }
    
    public String getVersion() {
        return version;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updateTime = updatedAt;
    }
    
    public Long getCreateBy() {
        return createBy;
    }
    
    public Long getUpdateBy() {
        return updateBy;
    }
    
    public Boolean getDeleted() {
        return deleted;
    }
    
    public String getPreviewUrl() {
        return previewUrl;
    }
    
    public LocalDateTime getLastBuildTime() {
        return lastBuildTime;
    }

    /**
     * 项目ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 项目名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 项目描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 项目类型：web-网页应用，mobile-移动应用，desktop-桌面应用
     */
    @Column(nullable = false, length = 20)
    private String type = "web";

    /**
     * 项目框架：vue3- Vue3，react- React，angular- Angular，flutter- Flutter
     */
    @Column(nullable = false, length = 20)
    private String framework = "vue3";

    /**
     * 项目配置（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String config;

    /**
     * 项目状态：draft-草稿，published-已发布，archived-已归档
     */
    @Column(nullable = false, length = 20)
    private String status = "draft";

    /**
     * 项目封面图URL
     */
    @Column(length = 500)
    private String coverImage;

    /**
     * 项目标签（JSON数组格式）
     */
    @Column(columnDefinition = "text")
    private String tags;

    /**
     * 项目版本号
     */
    @Column(nullable = false, length = 20)
    private String version = "1.0.0";

    /**
     * 是否公开：false-私有，true-公开
     */
    @Column(nullable = false)
    private Boolean isPublic = false;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @CreatedBy
    @Column(nullable = false, updatable = false)
    private Long createBy;

    /**
     * 更新人
     */
    @LastModifiedBy
    private Long updateBy;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Column(nullable = false)
    private Boolean deleted = false;

    /**
     * 项目统计信息（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String statistics;

    /**
     * 项目预览URL
     */
    @Column(length = 500)
    private String previewUrl;

    /**
     * 项目构建状态：building-构建中，success-成功，failed-失败
     */
    @Column(length = 20)
    private String buildStatus;

    /**
     * 最后构建时间
     */
    private LocalDateTime lastBuildTime;
}