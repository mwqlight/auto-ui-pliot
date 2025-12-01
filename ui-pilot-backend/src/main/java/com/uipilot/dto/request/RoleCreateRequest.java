package com.uipilot.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 角色创建请求DTO
 * 
 * @author UI Pilot Team
 */
@Data
@Schema(description = "角色创建请求")
public class RoleCreateRequest {
    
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
    
    public Integer getStatus() {
        return status;
    }
    
    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    @NotBlank(message = "角色代码不能为空")
    @Schema(description = "角色代码", example = "admin")
    private String code;

    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称", example = "管理员")
    private String name;

    @Schema(description = "角色描述", example = "系统管理员，拥有所有权限")
    private String description;

    @NotNull(message = "状态不能为空")
    @Schema(description = "角色状态：0-禁用，1-启用", example = "1")
    private Integer status = 1;

    @Schema(description = "权限ID列表")
    private List<Long> permissionIds;
}