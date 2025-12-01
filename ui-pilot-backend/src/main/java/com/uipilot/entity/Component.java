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
 * 组件实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "component")
@EntityListeners(AuditingEntityListener.class)
public class Component {
    
    // 手动添加setter方法，因为Lombok可能未正确工作
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public void setConfig(String config) {
        this.config = config;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public void setPreviewImage(String previewImage) {
        this.previewImage = previewImage;
    }
    
    public void setThumbnail(String thumbnail) {
        this.previewImage = thumbnail; // thumbnail和previewImage可能是同一个字段
    }
    
    public void setIsDeleted(boolean deleted) {
        this.deleted = deleted;
    }
    
    public void setCreatedBy(Long createdBy) {
        this.createBy = createdBy;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }
    
    public void setFavoriteCount(Integer favoriteCount) {
        this.favoriteCount = favoriteCount;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }
    
    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }
    
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
    
    public void setDependencies(String dependencies) {
        this.dependencies = dependencies;
    }
    
    public void setDocumentation(String documentation) {
        this.documentation = documentation;
    }
    
    public void setExampleCode(String exampleCode) {
        this.exampleCode = exampleCode;
    }
    
    public void setProps(String props) {
        this.props = props;
    }
    
    public void setEvents(String events) {
        this.events = events;
    }
    
    public void setSlots(String slots) {
        this.slots = slots;
    }
    
    // 手动添加getter方法，因为Lombok可能未正确工作
    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getType() {
        return type;
    }
    
    public String getCategory() {
        return category;
    }
    
    public String getConfig() {
        return config;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getPreviewImage() {
        return previewImage;
    }
    
    public String getTags() {
        return tags;
    }
    
    public String getStatus() {
        return status;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public Integer getDownloadCount() {
        return downloadCount;
    }
    
    public Integer getFavoriteCount() {
        return favoriteCount;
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
    
    public Long getCreatedBy() {
        return createBy;
    }
    
    public Long getUpdateBy() {
        return updateBy;
    }
    
    public Boolean getDeleted() {
        return deleted;
    }
    
    public String getDependencies() {
        return dependencies;
    }
    
    public String getDocumentation() {
        return documentation;
    }
    
    public String getExampleCode() {
        return exampleCode;
    }
    
    public String getProps() {
        return props;
    }
    
    public String getEvents() {
        return events;
    }
    
    public String getSlots() {
        return slots;
    }
    
    public String getThumbnail() {
        return previewImage;
    }
    
    public Boolean getIsDeleted() {
        return deleted;
    }
    
    public LocalDateTime getCreatedAt() {
        return createTime;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updateTime;
    }

    /**
     * 组件ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 组件名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 组件描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 组件类型：button-按钮，input-输入框，form-表单，table-表格，chart-图表，layout-布局，custom-自定义
     */
    @Column(nullable = false, length = 20)
    private String type;

    /**
     * 组件分类：basic-基础，form-表单，data-数据，navigation-导航，feedback-反馈，other-其他
     */
    @Column(nullable = false, length = 20)
    private String category;

    /**
     * 组件配置（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String config;

    /**
     * 组件代码（JSON格式，包含不同框架的代码）
     */
    @Column(columnDefinition = "text")
    private String code;

    /**
     * 组件预览图URL
     */
    @Column(length = 500)
    private String previewImage;

    /**
     * 组件标签（JSON数组格式）
     */
    @Column(columnDefinition = "text")
    private String tags;

    /**
     * 组件状态：draft-草稿，published-已发布，archived-已归档
     */
    @Column(nullable = false, length = 20)
    private String status = "draft";

    /**
     * 是否公开：0-私有，1-公开
     */
    @Column(nullable = false)
    private Boolean isPublic = false;

    /**
     * 下载次数
     */
    @Column(nullable = false)
    private Integer downloadCount = 0;

    /**
     * 收藏次数
     */
    @Column(nullable = false)
    private Integer favoriteCount = 0;

    /**
     * 版本号
     */
    @Column(nullable = false, length = 20)
    private String version = "1.0.0";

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
     * 组件依赖（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String dependencies;

    /**
     * 组件文档（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String documentation;

    /**
     * 组件示例代码
     */
    @Column(columnDefinition = "text")
    private String exampleCode;

    /**
     * 组件属性（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String props;

    /**
     * 组件事件（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String events;

    /**
     * 组件插槽（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String slots;
}