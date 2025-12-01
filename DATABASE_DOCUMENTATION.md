# UI Pilot 数据库设计文档

## 📊 数据库概述

UI Pilot使用MySQL 8.0作为主要数据库，Redis作为缓存数据库。数据库设计遵循第三范式，支持事务处理和并发访问。

## 🗃️ 数据库表结构

### 用户表 (user)
存储用户基本信息

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 用户ID，主键 |
| username | VARCHAR | 50 | NO | - | 用户名，唯一 |
| password | VARCHAR | 100 | NO | - | 密码（BCrypt加密） |
| email | VARCHAR | 100 | YES | - | 邮箱，唯一 |
| phone | VARCHAR | 20 | YES | - | 手机号，唯一 |
| nickname | VARCHAR | 50 | YES | - | 昵称 |
| avatar | VARCHAR | 500 | YES | - | 头像URL |
| status | INT | - | NO | 1 | 状态：0-禁用，1-启用 |
| role | VARCHAR | 20 | NO | 'user' | 角色：admin/user |
| last_login_time | DATETIME | - | YES | - | 最后登录时间 |
| last_login_ip | VARCHAR | 50 | YES | - | 最后登录IP |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| create_by | BIGINT | - | YES | - | 创建人 |
| update_by | BIGINT | - | YES | - | 更新人 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |
| description | TEXT | - | YES | - | 描述 |
| settings | TEXT | - | YES | - | 用户设置 |

**索引**
- 主键：PRIMARY KEY (id)
- 唯一索引：UNIQUE KEY uk_username (username)
- 唯一索引：UNIQUE KEY uk_email (email)
- 唯一索引：UNIQUE KEY uk_phone (phone)
- 普通索引：INDEX idx_status (status)
- 普通索引：INDEX idx_role (role)

### 角色表 (role)
存储角色定义

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 角色ID，主键 |
| name | VARCHAR | 50 | NO | - | 角色名称 |
| code | VARCHAR | 50 | NO | - | 角色代码，唯一 |
| description | VARCHAR | 200 | YES | - | 角色描述 |
| status | INT | - | NO | 1 | 状态：0-禁用，1-启用 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 唯一索引：UNIQUE KEY uk_code (code)

### 权限表 (permission)
存储权限定义

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 权限ID，主键 |
| name | VARCHAR | 100 | NO | - | 权限名称 |
| code | VARCHAR | 100 | NO | - | 权限代码，唯一 |
| description | VARCHAR | 200 | YES | - | 权限描述 |
| type | VARCHAR | 50 | NO | - | 权限类型：MENU/BUTTON/API |
| parent_id | BIGINT | - | YES | - | 父权限ID |
| sort | INT | - | NO | 0 | 排序 |
| status | INT | - | NO | 1 | 状态：0-禁用，1-启用 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 唯一索引：UNIQUE KEY uk_code (code)
- 普通索引：INDEX idx_parent_id (parent_id)
- 普通索引：INDEX idx_type (type)

### 角色权限关联表 (role_permission)
存储角色和权限的关联关系

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 关联ID，主键 |
| role_id | BIGINT | - | NO | - | 角色ID |
| permission_id | BIGINT | - | NO | - | 权限ID |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 唯一索引：UNIQUE KEY uk_role_permission (role_id, permission_id)
- 普通索引：INDEX idx_role_id (role_id)
- 普通索引：INDEX idx_permission_id (permission_id)

### 项目表 (project)
存储用户创建的项目

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 项目ID，主键 |
| name | VARCHAR | 100 | NO | - | 项目名称 |
| description | TEXT | - | YES | - | 项目描述 |
| type | VARCHAR | 50 | NO | - | 项目类型：WEB/MOBILE |
| framework | VARCHAR | 50 | NO | - | 框架：VUE3/REACT/ANGULAR |
| owner_id | BIGINT | - | NO | - | 项目所有者ID |
| status | INT | - | NO | 1 | 状态：0-归档，1-活跃 |
| cover_image | VARCHAR | 500 | YES | - | 封面图片URL |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 普通索引：INDEX idx_owner_id (owner_id)
- 普通索引：INDEX idx_status (status)
- 普通索引：INDEX idx_type (type)

### 组件表 (component)
存储组件库信息

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 组件ID，主键 |
| name | VARCHAR | 100 | NO | - | 组件名称 |
| category | VARCHAR | 50 | NO | - | 组件分类 |
| description | TEXT | - | YES | - | 组件描述 |
| code | TEXT | - | NO | - | 组件代码 |
| props | JSON | - | YES | - | 组件属性配置 |
| author_id | BIGINT | - | NO | - | 作者ID |
| status | INT | - | NO | 1 | 状态：0-禁用，1-启用 |
| is_public | BOOLEAN | - | NO | true | 是否公开 |
| download_count | INT | - | NO | 0 | 下载次数 |
| favorite_count | INT | - | NO | 0 | 收藏次数 |
| version | VARCHAR | 20 | NO | '1.0.0' | 版本号 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 普通索引：INDEX idx_category (category)
- 普通索引：INDEX idx_author_id (author_id)
- 普通索引：INDEX idx_status (status)
- 普通索引：INDEX idx_is_public (is_public)

### 设计表 (design)
存储用户的设计作品

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 设计ID，主键 |
| name | VARCHAR | 100 | NO | - | 设计名称 |
| project_id | BIGINT | - | NO | - | 所属项目ID |
| content | JSON | - | NO | - | 设计内容 |
| author_id | BIGINT | - | NO | - | 作者ID |
| version | INT | - | NO | 1 | 版本号 |
| status | INT | - | NO | 1 | 状态：0-草稿，1-发布 |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 更新时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 普通索引：INDEX idx_project_id (project_id)
- 普通索引：INDEX idx_author_id (author_id)
- 普通索引：INDEX idx_status (status)

### 组件收藏表 (component_favorite)
存储用户收藏的组件

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|------|--------|--------|------|
| id | BIGINT | - | NO | AUTO_INCREMENT | 收藏ID，主键 |
| user_id | BIGINT | - | NO | - | 用户ID |
| component_id | BIGINT | - | NO | - | 组件ID |
| create_time | DATETIME | - | NO | CURRENT_TIMESTAMP | 创建时间 |
| deleted | BOOLEAN | - | NO | false | 逻辑删除标志 |

**索引**
- 主键：PRIMARY KEY (id)
- 唯一索引：UNIQUE KEY uk_user_component (user_id, component_id)
- 普通索引：INDEX idx_user_id (user_id)
- 普通索引：INDEX idx_component_id (component_id)

## 🔗 表关系图

```mermaid
erDiagram
    user ||--o{ project : "拥有"
    user ||--o{ component : "创建"
    user ||--o{ design : "创建"
    user ||--o{ component_favorite : "收藏"
    
    project ||--o{ design : "包含"
    
    role ||--o{ role_permission : "拥有"
    permission ||--o{ role_permission : "被关联"
    
    user ||--|| role : "属于"
    
    component ||--o{ component_favorite : "被收藏"
```

## 📋 初始数据

### 默认角色数据
```sql
INSERT INTO role (name, code, description, status) VALUES
('系统管理员', 'ADMIN', '拥有系统所有权限', 1),
('普通用户', 'USER', '基础设计权限', 1),
('访客', 'GUEST', '只读权限', 1);
```

### 默认权限数据
```sql
INSERT INTO permission (name, code, description, type, sort) VALUES
('用户管理', 'user:manage', '用户管理权限', 'MENU', 1),
('用户查看', 'user:read', '查看用户信息', 'BUTTON', 2),
('用户编辑', 'user:write', '编辑用户信息', 'BUTTON', 3),
('项目管理', 'project:manage', '项目管理权限', 'MENU', 4),
('项目查看', 'project:read', '查看项目信息', 'BUTTON', 5),
('项目编辑', 'project:write', '编辑项目信息', 'BUTTON', 6),
('组件管理', 'component:manage', '组件管理权限', 'MENU', 7),
('组件查看', 'component:read', '查看组件信息', 'BUTTON', 8),
('组件编辑', 'component:write', '编辑组件信息', 'BUTTON', 9),
('设计管理', 'design:manage', '设计管理权限', 'MENU', 10),
('设计查看', 'design:read', '查看设计信息', 'BUTTON', 11),
('设计编辑', 'design:write', '编辑设计信息', 'BUTTON', 12);
```

### 默认用户数据
```sql
INSERT INTO user (username, password, email, nickname, phone, role, status) VALUES
('admin', '$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'admin@uipilot.com', '系统管理员', '13800000000', 'ADMIN', 1),
('user', '$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'user@uipilot.com', '普通用户', '13900000000', 'USER', 1),
('test', '$2a$10$xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx', 'test@uipilot.com', '测试用户', '13700000000', 'USER', 1);
```

## 🔧 数据库配置

### MySQL配置
```properties
# 数据库连接
spring.datasource.url=jdbc:mysql://localhost:3306/ui_pilot?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=root

# JPA配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# 连接池配置
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
```

### Redis配置
```properties
# Redis连接
spring.redis.host=localhost
spring.redis.port=6379
spring.redis.password=
spring.redis.database=0

# 连接池配置
spring.redis.lettuce.pool.max-active=20
spring.redis.lettuce.pool.max-idle=10
spring.redis.lettuce.pool.min-idle=5
```

## 📈 性能优化建议

### 索引优化
- 为经常查询的字段建立索引
- 避免在索引列上使用函数
- 定期分析索引使用情况

### 查询优化
- 使用分页查询避免大数据量查询
- 合理使用连接查询和子查询
- 避免SELECT *，只查询需要的字段

### 缓存策略
- 用户信息缓存：30分钟
- 权限信息缓存：1小时
- 组件数据缓存：2小时
- 项目数据缓存：1小时

## 🔄 数据备份

### 自动备份脚本
```bash
#!/bin/bash
# 数据库备份脚本
BACKUP_DIR="/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
DB_NAME="ui_pilot"

mysqldump -u root -p$DB_PASSWORD $DB_NAME > $BACKUP_DIR/${DB_NAME}_${DATE}.sql
gzip $BACKUP_DIR/${DB_NAME}_${DATE}.sql

# 保留最近7天的备份
find $BACKUP_DIR -name "${DB_NAME}_*.sql.gz" -mtime +7 -delete
```

### 恢复脚本
```bash
#!/bin/bash
# 数据库恢复脚本
BACKUP_FILE="$1"
DB_NAME="ui_pilot"

gunzip -c $BACKUP_FILE | mysql -u root -p$DB_PASSWORD $DB_NAME
```

## 📝 版本历史

### v1.0.0 (2025-12-01)
- 初始数据库设计
- 包含用户、角色、权限、项目、组件、设计等核心表
- 支持逻辑删除和审计字段
- 优化索引和表关系设计