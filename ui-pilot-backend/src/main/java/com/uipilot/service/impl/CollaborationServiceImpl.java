package com.uipilot.service.impl;

import com.uipilot.dto.request.CollaborationInviteRequest;
import com.uipilot.dto.response.CollaborationResponse;
import com.uipilot.dto.response.ProjectResponse;
import com.uipilot.dto.response.UserResponse;
import com.uipilot.entity.Collaboration;
import com.uipilot.entity.Project;
import com.uipilot.entity.User;
import com.uipilot.exception.BusinessException;
import com.uipilot.repository.CollaborationRepository;
import com.uipilot.repository.ProjectRepository;
import com.uipilot.repository.UserRepository;
import com.uipilot.service.CollaborationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 协作服务实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CollaborationServiceImpl implements CollaborationService {
    
    private final CollaborationRepository collaborationRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public Collaboration inviteUser(CollaborationInviteRequest request, Long currentUserId) {
        // 验证项目存在性
        Project project = projectRepository.findByIdAndDeletedFalse(request.getProjectId())
                .orElseThrow(() -> new BusinessException("项目不存在"));
        
        // 验证当前用户是否有权限邀请
        if (!hasEditPermission(project.getId(), currentUserId)) {
            throw new BusinessException("没有权限邀请用户协作");
        }
        
        // 查找被邀请用户
        User invitedUser = null;
        if (request.getUserId() != null) {
            invitedUser = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new BusinessException("被邀请用户不存在"));
        } else if (request.getEmail() != null) {
            invitedUser = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BusinessException("被邀请用户不存在"));
        } else {
            throw new BusinessException("必须提供用户ID或邮箱");
        }
        
        // 检查是否已经存在协作关系
        Optional<Collaboration> existing = collaborationRepository
                .findByProjectIdAndUserIdAndDeletedFalse(project.getId(), invitedUser.getId());
        if (existing.isPresent()) {
            throw new BusinessException("该用户已经是项目协作者");
        }
        
        // 创建协作关系
        Collaboration collaboration = new Collaboration();
        collaboration.setProjectId(project.getId());
        collaboration.setUserId(invitedUser.getId());
        collaboration.setRole(request.getRole() != null ? request.getRole() : "viewer");
        collaboration.setPermissions(request.getPermissions());
        collaboration.setStatus("pending");
        collaboration.setInvitedBy(currentUserId);
        collaboration.setInvitedAt(LocalDateTime.now());
        
        Collaboration saved = collaborationRepository.save(collaboration);
        log.info("用户{}邀请用户{}协作项目{}", currentUserId, invitedUser.getId(), project.getId());
        
        return saved;
    }
    
    @Override
    @Transactional
    public Collaboration acceptInvitation(Long collaborationId, Long userId) {
        Collaboration collaboration = collaborationRepository.findById(collaborationId)
                .orElseThrow(() -> new BusinessException("协作邀请不存在"));
        
        if (!collaboration.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此邀请");
        }
        
        if (!"pending".equals(collaboration.getStatus())) {
            throw new BusinessException("邀请状态不正确");
        }
        
        collaboration.setStatus("accepted");
        collaboration.setAcceptedAt(LocalDateTime.now());
        collaboration.setUpdateTime(LocalDateTime.now());
        
        return collaborationRepository.save(collaboration);
    }
    
    @Override
    @Transactional
    public Collaboration rejectInvitation(Long collaborationId, Long userId) {
        Collaboration collaboration = collaborationRepository.findById(collaborationId)
                .orElseThrow(() -> new BusinessException("协作邀请不存在"));
        
        if (!collaboration.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此邀请");
        }
        
        if (!"pending".equals(collaboration.getStatus())) {
            throw new BusinessException("邀请状态不正确");
        }
        
        collaboration.setStatus("rejected");
        collaboration.setUpdateTime(LocalDateTime.now());
        
        return collaborationRepository.save(collaboration);
    }
    
    @Override
    public List<CollaborationResponse> getProjectCollaborators(Long projectId) {
        List<Collaboration> collaborations = collaborationRepository
                .findByProjectIdAndDeletedFalse(projectId);
        
        return collaborations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CollaborationResponse> getUserCollaborations(Long userId) {
        List<Collaboration> collaborations = collaborationRepository
                .findByUserIdAndDeletedFalse(userId);
        
        return collaborations.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public Collaboration updateRole(Long collaborationId, String role, Long currentUserId) {
        Collaboration collaboration = collaborationRepository.findById(collaborationId)
                .orElseThrow(() -> new BusinessException("协作关系不存在"));
        
        // 验证当前用户是否有权限修改
        if (!hasEditPermission(collaboration.getProjectId(), currentUserId)) {
            throw new BusinessException("没有权限修改协作角色");
        }
        
        collaboration.setRole(role);
        collaboration.setUpdateTime(LocalDateTime.now());
        
        return collaborationRepository.save(collaboration);
    }
    
    @Override
    @Transactional
    public void removeCollaborator(Long collaborationId, Long currentUserId) {
        Collaboration collaboration = collaborationRepository.findById(collaborationId)
                .orElseThrow(() -> new BusinessException("协作关系不存在"));
        
        // 验证当前用户是否有权限移除
        if (!hasEditPermission(collaboration.getProjectId(), currentUserId)) {
            throw new BusinessException("没有权限移除协作者");
        }
        
        // 不能移除项目所有者
        if ("owner".equals(collaboration.getRole())) {
            throw new BusinessException("不能移除项目所有者");
        }
        
        collaboration.setDeleted(true);
        collaboration.setUpdateTime(LocalDateTime.now());
        collaborationRepository.save(collaboration);
    }
    
    @Override
    public boolean hasProjectAccess(Long projectId, Long userId) {
        return collaborationRepository.hasAccessToProject(projectId, userId);
    }
    
    @Override
    public boolean hasEditPermission(Long projectId, Long userId) {
        return collaborationRepository.hasEditPermission(projectId, userId);
    }
    
    private CollaborationResponse convertToResponse(Collaboration collaboration) {
        CollaborationResponse response = new CollaborationResponse();
        response.setId(collaboration.getId());
        response.setRole(collaboration.getRole());
        response.setPermissions(collaboration.getPermissions());
        response.setStatus(collaboration.getStatus());
        response.setInvitedAt(collaboration.getInvitedAt());
        response.setAcceptedAt(collaboration.getAcceptedAt());
        response.setCreateTime(collaboration.getCreateTime());
        
        // 设置项目信息
        Project project = projectRepository.findByIdAndDeletedFalse(collaboration.getProjectId()).orElse(null);
        if (project != null) {
            ProjectResponse projectResponse = new ProjectResponse();
            projectResponse.setId(project.getId());
            projectResponse.setName(project.getName());
            projectResponse.setDescription(project.getDescription());
            response.setProject(projectResponse);
        }
        
        // 设置用户信息
        User user = userRepository.findById(collaboration.getUserId()).orElse(null);
        if (user != null) {
            UserResponse userResponse = new UserResponse();
            userResponse.setId(user.getId());
            userResponse.setUsername(user.getUsername());
            userResponse.setEmail(user.getEmail());
            response.setUser(userResponse);
        }
        
        // 设置邀请人信息
        if (collaboration.getInvitedBy() != null) {
            User inviter = userRepository.findById(collaboration.getInvitedBy()).orElse(null);
            if (inviter != null) {
                UserResponse inviterResponse = new UserResponse();
                inviterResponse.setId(inviter.getId());
                inviterResponse.setUsername(inviter.getUsername());
                inviterResponse.setEmail(inviter.getEmail());
                response.setInvitedBy(inviterResponse);
            }
        }
        
        return response;
    }
}