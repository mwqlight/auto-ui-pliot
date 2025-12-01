package com.uipilot.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 权限实体类
 * 
 * @author UI Pilot Team
 */
@Data
@Entity
@Table(name = "permission")
public class Permission {
    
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
    
    public void setType(String type) {
        this.type = type;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public void setMethod(String method) {
        this.method = method;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
    
    public Integer getStatus() {
        return status;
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
    
    public String getType() {
        return type;
    }
    
    public String getPath() {
        return path;
    }
    
    public String getMethod() {
        return method;
    }
    
    public Long getParentId() {
        return parentId;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * 权限ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 权限代码
     */
    @Column(unique = true, nullable = false, length = 100)
    private String code;

    /**
     * 权限名称
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * 权限描述
     */
    @Column(length = 500)
    private String description;

    /**
     * 权限类型：menu-菜单权限，button-按钮权限，api-接口权限
     */
    @Column(nullable = false, length = 20)
    private String type;

    /**
     * 权限路径（菜单路径或接口路径）
     */
    @Column(length = 200)
    private String path;

    /**
     * 权限方法（仅接口权限使用）
     */
    @Column(length = 10)
    private String method;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 排序号
     */
    private Integer sortOrder = 0;

    /**
     * 权限状态：0-禁用，1-启用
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

    // 移除权限角色关联的反向映射，避免循环依赖
}