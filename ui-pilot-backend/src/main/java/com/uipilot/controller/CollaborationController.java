package com.uipilot.controller;

import com.uipilot.annotation.RequiresPermission;
import com.uipilot.dto.request.CollaborationInviteRequest;
import com.uipilot.dto.response.CollaborationResponse;
import com.uipilot.dto.response.ResponseResult;
import com.uipilot.entity.Collaboration;
import com.uipilot.service.CollaborationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 协作管理控制器
 */
@RestController
@RequestMapping("/api/v1/collaboration")
@Tag(name = "协作管理", description = "项目协作相关接口")
@Slf4j
@RequiredArgsConstructor
public class CollaborationController {
    
    private final CollaborationService collaborationService;
    
    @PostMapping("/invite")
    @Operation(summary = "邀请用户协作")
    @RequiresPermission("collaboration:invite")
    public ResponseResult<Collaboration> inviteUser(@RequestBody CollaborationInviteRequest request,
                                                   HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        Collaboration collaboration = collaborationService.inviteUser(request, currentUserId);
        return ResponseResult.success(collaboration);
    }
    
    @PostMapping("/{id}/accept")
    @Operation(summary = "接受协作邀请")
    public ResponseResult<Collaboration> acceptInvitation(@PathVariable Long id,
                                                         HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        Collaboration collaboration = collaborationService.acceptInvitation(id, currentUserId);
        return ResponseResult.success(collaboration);
    }
    
    @PostMapping("/{id}/reject")
    @Operation(summary = "拒绝协作邀请")
    public ResponseResult<Collaboration> rejectInvitation(@PathVariable Long id,
                                                         HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        Collaboration collaboration = collaborationService.rejectInvitation(id, currentUserId);
        return ResponseResult.success(collaboration);
    }
    
    @GetMapping("/project/{projectId}")
    @Operation(summary = "获取项目协作成员")
    @RequiresPermission("collaboration:view")
    public ResponseResult<List<CollaborationResponse>> getProjectCollaborators(@PathVariable Long projectId) {
        List<CollaborationResponse> collaborators = collaborationService.getProjectCollaborators(projectId);
        return ResponseResult.success(collaborators);
    }
    
    @GetMapping("/my")
    @Operation(summary = "获取我的协作项目")
    public ResponseResult<List<CollaborationResponse>> getMyCollaborations(HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        List<CollaborationResponse> collaborations = collaborationService.getUserCollaborations(currentUserId);
        return ResponseResult.success(collaborations);
    }
    
    @PutMapping("/{id}/role")
    @Operation(summary = "更新协作角色")
    @RequiresPermission("collaboration:manage")
    public ResponseResult<Collaboration> updateRole(@PathVariable Long id,
                                                   @RequestParam String role,
                                                   HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        Collaboration collaboration = collaborationService.updateRole(id, role, currentUserId);
        return ResponseResult.success(collaboration);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "移除协作成员")
    @RequiresPermission("collaboration:manage")
    public ResponseResult<Void> removeCollaborator(@PathVariable Long id,
                                                  HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        collaborationService.removeCollaborator(id, currentUserId);
        return ResponseResult.success();
    }
    
    @GetMapping("/project/{projectId}/access")
    @Operation(summary = "检查项目访问权限")
    public ResponseResult<Boolean> checkProjectAccess(@PathVariable Long projectId,
                                                     HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        boolean hasAccess = collaborationService.hasProjectAccess(projectId, currentUserId);
        return ResponseResult.success(hasAccess);
    }
    
    @GetMapping("/project/{projectId}/edit")
    @Operation(summary = "检查项目编辑权限")
    public ResponseResult<Boolean> checkEditPermission(@PathVariable Long projectId,
                                                      HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        boolean hasEdit = collaborationService.hasEditPermission(projectId, currentUserId);
        return ResponseResult.success(hasEdit);
    }
}