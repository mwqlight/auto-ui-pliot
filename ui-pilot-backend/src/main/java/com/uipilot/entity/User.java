package com.uipilot.entity;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import java.util.Set;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "user")
@EntityListeners(AuditingEntityListener.class)
public class User {
    
    // 手动添加必要的getter方法，因为Lombok可能未正确工作
    public Long getId() {
        return id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public String getRole() {
        return role;
    }
    
    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }
    
    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
    
    public String getLastLoginIp() {
        return lastLoginIp;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getSettings() {
        return settings;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setSettings(String settings) {
        this.settings = settings;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 用户ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名
     */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /**
     * 密码（加密存储）
     */
    @Column(nullable = false, length = 100)
    private String password;

    /**
     * 邮箱
     */
    @Column(unique = true, length = 100)
    private String email;

    /**
     * 手机号
     */
    @Column(unique = true, length = 20)
    private String phone;

    /**
     * 昵称
     */
    @Column(length = 50)
    private String nickname;

    /**
     * 头像URL
     */
    @Column(length = 500)
    private String avatar;

    /**
     * 用户状态：0-禁用，1-启用
     */
    @Column(nullable = false)
    private Integer status = 1;

    /**
     * 用户角色：admin-管理员，user-普通用户（保留字段，兼容旧系统）
     */
    @Column(nullable = false, length = 20)
    private String role = "user";

    /**
     * 用户角色关联（暂时移除关联关系，避免Hibernate初始化问题）
     */
    // @ManyToMany(fetch = FetchType.LAZY)
    // @JoinTable(
    //     name = "user_role",
    //     joinColumns = @JoinColumn(name = "user_id"),
    //     inverseJoinColumns = @JoinColumn(name = "role_id")
    // )
    // private Set<Role> roles;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    @Column(length = 50)
    private String lastLoginIp;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @CreatedBy
    @Column(updatable = false)
    private Long createBy;

    /**
     * 更新人
     */
    @LastModifiedBy
    private Long updateBy;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @Column(nullable = false)
    private Boolean deleted = false;

    /**
     * 用户描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 用户设置（JSON格式）
     */
    @Column(columnDefinition = "text")
    private String settings;
}