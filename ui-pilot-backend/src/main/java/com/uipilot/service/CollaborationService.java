package com.uipilot.service;

import com.uipilot.dto.request.CollaborationInviteRequest;
import com.uipilot.dto.response.CollaborationResponse;
import com.uipilot.entity.Collaboration;
import com.uipilot.entity.User;

import java.util.List;

/**
 * 协作服务接口
 */
public interface CollaborationService {
    
    /**
     * 邀请用户协作
     */
    Collaboration inviteUser(CollaborationInviteRequest request, Long currentUserId);
    
    /**
     * 接受协作邀请
     */
    Collaboration acceptInvitation(Long collaborationId, Long userId);
    
    /**
     * 拒绝协作邀请
     */
    Collaboration rejectInvitation(Long collaborationId, Long userId);
    
    /**
     * 获取项目协作成员
     */
    List<CollaborationResponse> getProjectCollaborators(Long projectId);
    
    /**
     * 获取用户的协作项目
     */
    List<CollaborationResponse> getUserCollaborations(Long userId);
    
    /**
     * 更新协作角色
     */
    Collaboration updateRole(Long collaborationId, String role, Long currentUserId);
    
    /**
     * 移除协作成员
     */
    void removeCollaborator(Long collaborationId, Long currentUserId);
    
    /**
     * 检查用户对项目的权限
     */
    boolean hasProjectAccess(Long projectId, Long userId);
    
    /**
     * 检查用户对项目的编辑权限
     */
    boolean hasEditPermission(Long projectId, Long userId);
}