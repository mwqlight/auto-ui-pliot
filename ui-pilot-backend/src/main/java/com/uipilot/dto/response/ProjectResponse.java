package com.uipilot.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 项目响应DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class ProjectResponse {
    
    // 手动添加setter方法，因为Lombok可能未正确工作
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }
    
    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public void setBuildStatus(String buildStatus) {
        this.buildStatus = buildStatus;
    }
    
    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public void setStatistics(String statistics) {
        this.statistics = statistics;
    }
    
    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    private Long id;

    private String name;

    private String description;

    private String type; // WEB, MOBILE, DESKTOP

    private String framework; // REACT, VUE, ANGULAR, FLUTTER, etc.

    private String tags;

    private String config;

    private String status; // DRAFT, PUBLISHED, ARCHIVED

    private String buildStatus; // NOT_STARTED, BUILDING, SUCCESS, FAILED

    private Boolean isPublic;

    private Boolean isDeleted;

    private Long createdBy;

    private String createdByName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String statistics;
}