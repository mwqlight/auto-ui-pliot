package com.uipilot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 项目创建请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class ProjectCreateRequest {
    
    // 手动添加getter方法，因为Lombok可能未正确工作
    public String getName() {
        return name;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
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

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    private String name;

    @Size(max = 500, message = "项目描述长度不能超过500个字符")
    private String description;

    @NotBlank(message = "项目类型不能为空")
    private String type; // WEB, MOBILE, DESKTOP

    @NotBlank(message = "项目框架不能为空")
    private String framework; // REACT, VUE, ANGULAR, FLUTTER, etc.

    private String tags;

    private String config;

    private Boolean isPublic = false;
}