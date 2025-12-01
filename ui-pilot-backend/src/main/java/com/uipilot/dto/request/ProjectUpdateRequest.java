package com.uipilot.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目更新请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class ProjectUpdateRequest {
    
    // 手动添加必要的getter方法，因为Lombok可能未正确工作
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
    
    public String getTags() {
        return tags;
    }
    
    public String getConfig() {
        return config;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }
    
    public String getStatus() {
        return status;
    }

    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    private String name;

    @Size(max = 500, message = "项目描述长度不能超过500个字符")
    private String description;

    private String type; // WEB, MOBILE, DESKTOP

    private String framework; // REACT, VUE, ANGULAR, FLUTTER, etc.

    private String tags;

    private String config;

    private Boolean isPublic;

    private String status; // DRAFT, PUBLISHED, ARCHIVED
}