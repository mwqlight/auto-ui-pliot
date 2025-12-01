package com.uipilot.dto.request;

import lombok.Data;

/**
 * 协作邀请请求DTO
 */
@Data
public class CollaborationInviteRequest {
    
    /** 项目ID */
    private Long projectId;
    
    /** 被邀请用户ID */
    private Long userId;
    
    /** 被邀请用户邮箱 */
    private String email;
    
    /** 协作角色 */
    private String role;
    
    /** 权限设置 */
    private String permissions;
    
    /** 邀请消息 */
    private String message;
}