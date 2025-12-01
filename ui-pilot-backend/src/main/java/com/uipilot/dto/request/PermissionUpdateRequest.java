package com.uipilot.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 权限更新请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
@Schema(description = "权限更新请求")
public class PermissionUpdateRequest {
    
    // 手动添加getter方法，因为Lombok可能未正确工作
    public String getCode() {
        return code;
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
    
    public String getPath() {
        return path;
    }
    
    public String getMethod() {
        return method;
    }
    
    public Long getParentId() {
        return parentId;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public Integer getStatus() {
        return status;
    }

    @NotBlank(message = "权限代码不能为空")
    @Schema(description = "权限代码", example = "user:read")
    private String code;

    @NotBlank(message = "权限名称不能为空")
    @Schema(description = "权限名称", example = "查看用户")
    private String name;

    @Schema(description = "权限描述", example = "允许查看用户信息")
    private String description;

    @NotBlank(message = "权限类型不能为空")
    @Schema(description = "权限类型：menu-菜单权限，button-按钮权限，api-接口权限", example = "api")
    private String type;

    @Schema(description = "权限路径", example = "/api/users/**")
    private String path;

    @Schema(description = "权限方法（仅接口权限使用）", example = "GET")
    private String method;

    @Schema(description = "父权限ID", example = "1")
    private Long parentId;

    @NotNull(message = "排序号不能为空")
    @Schema(description = "排序号", example = "1")
    private Integer sortOrder = 0;

    @NotNull(message = "状态不能为空")
    @Schema(description = "权限状态：0-禁用，1-启用", example = "1")
    private Integer status = 1;
}