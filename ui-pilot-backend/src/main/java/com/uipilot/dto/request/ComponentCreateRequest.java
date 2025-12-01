package com.uipilot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 组件创建请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
public class ComponentCreateRequest {
    
    // 手动添加getter方法，因为Lombok可能未正确工作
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
    
    public String getTags() {
        return tags;
    }
    
    public String getConfig() {
        return config;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDocumentation() {
        return documentation;
    }
    
    public String getThumbnail() {
        return thumbnail;
    }
    
    public Boolean getIsPublic() {
        return isPublic;
    }

    @NotBlank(message = "组件名称不能为空")
    @Size(max = 100, message = "组件名称长度不能超过100个字符")
    private String name;

    @Size(max = 500, message = "组件描述长度不能超过500个字符")
    private String description;

    @NotBlank(message = "组件类型不能为空")
    private String type; // UI, LAYOUT, CHART, FORM, etc.

    @NotBlank(message = "组件分类不能为空")
    private String category; // BUTTON, TABLE, CARD, etc.

    private String tags;

    private String config;

    private String code;

    private String documentation;

    private String thumbnail;

    private Boolean isPublic = false;
}