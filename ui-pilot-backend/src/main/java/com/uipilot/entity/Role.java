package com.uipilot.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 角色实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "role")
public class Role {
    
    // 手动添加必要的getter和setter方法，因为Lombok可能未正确工作
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Long getId() {
        return id;
    }
    
    public Boolean getDeleted() {
        return deleted;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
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
    
    // public Set<Permission> getPermissions() {
    //     return permissions;
    // }

    /**
     * 角色ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 角色代码
     */
    @Column(unique = true, nullable = false, length = 50)
    private String code;

    /**
     * 角色名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 角色描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 角色状态：0-禁用，1-启用
     */
    @Column(nullable = false)
    private Integer status = 1;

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
     * 是否删除：0-未删除，1-已删除
     */
    @Column(nullable = false)
    private Boolean deleted = false;

    /**
     * 角色权限关联（暂时移除关联关系，避免Hibernate初始化问题）
     */
    // @ManyToMany(fetch = FetchType.LAZY)
    // @JoinTable(
    //     name = "role_permission",
    //     joinColumns = @JoinColumn(name = "role_id"),
    //     inverseJoinColumns = @JoinColumn(name = "permission_id")
    // )
    // private Set<Permission> permissions;

    // 移除角色用户关联的反向映射，避免循环依赖
}