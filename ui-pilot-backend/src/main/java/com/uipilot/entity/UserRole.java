package com.uipilot.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户角色关联实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "user_role")
public class UserRole {
    
    // 手动添加setter方法，因为Lombok可能未正确工作
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }
    
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 关联ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户ID
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * 角色ID
     */
    @Column(nullable = false)
    private Long roleId;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Column(nullable = false)
    private Boolean deleted = false;
}