package com.uipilot.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 协作实体类
 * 记录项目协作关系和权限
 */
@Entity
@Table(name = "collaboration")
@Data
public class Collaboration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** 项目ID */
    @Column(nullable = false)
    private Long projectId;
    
    /** 协作用户ID */
    @Column(nullable = false)
    private Long userId;
    
    /** 协作角色：owner/editor/viewer */
    @Column(nullable = false, length = 20)
    private String role;
    
    /** 权限设置 */
    @Column(columnDefinition = "JSON")
    private String permissions;
    
    /** 邀请状态：pending/accepted/rejected */
    @Column(nullable = false, length = 20)
    private String status = "accepted";
    
    /** 邀请人ID */
    private Long invitedBy;
    
    /** 邀请时间 */
    private LocalDateTime invitedAt;
    
    /** 接受时间 */
    private LocalDateTime acceptedAt;
    
    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime = LocalDateTime.now();
    
    /** 更新时间 */
    @Column(nullable = false)
    private LocalDateTime updateTime = LocalDateTime.now();
    
    /** 逻辑删除标志 */
    @Column(nullable = false)
    private Boolean deleted = false;
}