package com.uipilot.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 协作关系响应DTO
 */
@Data
public class CollaborationResponse {
    
    private Long id;
    
    /** 项目信息 */
    private ProjectResponse project;
    
    /** 用户信息 */
    private UserResponse user;
    
    /** 协作角色 */
    private String role;
    
    /** 权限设置 */
    private String permissions;
    
    /** 邀请状态 */
    private String status;
    
    /** 邀请人信息 */
    private UserResponse invitedBy;
    
    /** 邀请时间 */
    private LocalDateTime invitedAt;
    
    /** 接受时间 */
    private LocalDateTime acceptedAt;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}