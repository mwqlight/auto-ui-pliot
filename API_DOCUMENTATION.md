# UI Pilot API 文档

## 📋 概述

本文档描述了UI Pilot智能UI设计平台的后端API接口规范。所有API遵循RESTful设计原则，使用JSON格式进行数据交换。

## 🔐 认证机制

### JWT认证
所有受保护的API请求需要在Header中包含有效的JWT Token：
```
Authorization: Bearer <jwt-token>
```

### 认证接口

#### 用户登录
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "email": "admin@uipilot.com",
      "role": "ADMIN",
      "permissions": ["user:read", "user:write", "component:read", "component:write"]
    }
  },
  "timestamp": 1733040000000
}
```

#### 用户注册
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "email": "newuser@uipilot.com",
  "nickname": "新用户"
}
```

#### 刷新Token
```http
POST /api/v1/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

## 👤 用户管理

### 获取当前用户信息
```http
GET /api/v1/user/me
Authorization: Bearer <jwt-token>
```

### 更新用户信息
```http
PUT /api/v1/user/profile
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "nickname": "新昵称",
  "email": "newemail@uipilot.com",
  "phone": "13800000001"
}
```

### 修改密码
```http
PUT /api/v1/user/password
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "oldPassword": "oldpassword",
  "newPassword": "newpassword"
}
```

### 用户列表（管理员权限）
```http
GET /api/v1/users?page=1&size=10&keyword=admin
Authorization: Bearer <jwt-token>
```

### 创建用户（管理员权限）
```http
POST /api/v1/users
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "email": "newuser@uipilot.com",
  "nickname": "新用户",
  "role": "USER"
}
```

## 🎨 项目管理

### 获取项目列表
```http
GET /api/v1/projects?page=1&size=10&status=active
Authorization: Bearer <jwt-token>
```

### 创建项目
```http
POST /api/v1/projects
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "name": "我的设计项目",
  "description": "项目描述",
  "type": "WEB",
  "framework": "VUE3"
}
```

### 获取项目详情
```http
GET /api/v1/projects/{projectId}
Authorization: Bearer <jwt-token>
```

### 更新项目
```http
PUT /api/v1/projects/{projectId}
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "name": "更新后的项目名",
  "description": "更新后的描述"
}
```

### 删除项目
```http
DELETE /api/v1/projects/{projectId}
Authorization: Bearer <jwt-token>
```

## 📦 组件管理

### 获取组件列表
```http
GET /api/v1/components?category=button&page=1&size=20
Authorization: Bearer <jwt-token>
```

### 获取组件详情
```http
GET /api/v1/components/{componentId}
Authorization: Bearer <jwt-token>
```

### 创建组件
```http
POST /api/v1/components
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "name": "按钮组件",
  "category": "button",
  "description": "通用按钮组件",
  "code": "<button class='btn'>按钮</button>",
  "props": [
    {
      "name": "type",
      "type": "string",
      "default": "primary"
    }
  ]
}
```

### 收藏组件
```http
POST /api/v1/components/{componentId}/favorite
Authorization: Bearer <jwt-token>
```

### 取消收藏
```http
DELETE /api/v1/components/{componentId}/favorite
Authorization: Bearer <jwt-token>
```

## 🎯 设计工作室

### 保存设计
```http
POST /api/v1/designs
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "projectId": 1,
  "name": "首页设计",
  "content": {
    "components": [...],
    "layout": {...},
    "styles": {...}
  }
}
```

### 获取设计列表
```http
GET /api/v1/designs?projectId=1
Authorization: Bearer <jwt-token>
```

### 获取设计详情
```http
GET /api/v1/designs/{designId}
Authorization: Bearer <jwt-token>
```

### 导出代码
```http
POST /api/v1/designs/{designId}/export
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "framework": "VUE3",
  "exportType": "COMPONENT"
}
```

## 🤖 AI创意思维台

### 图片识别
```http
POST /api/v1/ai/analyze-image
Authorization: Bearer <jwt-token>
Content-Type: multipart/form-data

{
  "image": <file>
}
```

### 文字生成
```http
POST /api/v1/ai/generate-text
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "prompt": "生成一个登录页面的设计思路",
  "style": "modern"
}
```

## 🔐 权限管理（管理员权限）

### 获取角色列表
```http
GET /api/v1/roles
Authorization: Bearer <jwt-token>
```

### 创建角色
```http
POST /api/v1/roles
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "name": "设计师",
  "code": "DESIGNER",
  "description": "设计相关权限"
}
```

### 分配权限给角色
```http
POST /api/v1/roles/{roleId}/permissions
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "permissionIds": [1, 2, 3]
}
```

## 📊 系统统计

### 获取系统统计
```http
GET /api/v1/stats
Authorization: Bearer <jwt-token>
```

**响应示例**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "userCount": 150,
    "projectCount": 320,
    "componentCount": 1250,
    "designCount": 890,
    "todayActiveUsers": 45
  },
  "timestamp": 1733040000000
}
```

## ⚠️ 错误码说明

### 通用错误码
| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 200 | 成功 | 200 OK |
| 400 | 请求参数错误 | 400 Bad Request |
| 401 | 未认证 | 401 Unauthorized |
| 403 | 权限不足 | 403 Forbidden |
| 404 | 资源不存在 | 404 Not Found |
| 500 | 服务器内部错误 | 500 Internal Server Error |

### 业务错误码
| 错误码 | 说明 |
|--------|------|
| 10001 | 用户名已存在 |
| 10002 | 邮箱已存在 |
| 10003 | 手机号已存在 |
| 10004 | 用户名或密码错误 |
| 10005 | 原密码错误 |
| 10006 | 验证码错误 |
| 10007 | Token已过期 |
| 10008 | Token无效 |

## 📝 接口规范

### 请求格式
- 所有请求使用UTF-8编码
- GET请求参数使用Query String
- POST/PUT请求使用JSON格式
- 文件上传使用multipart/form-data

### 响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1733040000000
}
```

### 分页响应格式
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "items": [...],
    "total": 100,
    "page": 1,
    "size": 10,
    "pages": 10
  },
  "timestamp": 1733040000000
}
```

## 🔄 版本历史

### v1.0.0 (2025-12-01)
- 初始版本发布
- 包含用户认证、项目管理、组件管理、设计工作室等核心功能
- 支持JWT认证和RBAC权限控制