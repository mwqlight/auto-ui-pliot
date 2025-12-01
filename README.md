# UI Pilot - 智能UI设计平台

> 基于SpringBoot + Vue3的前后端分离智能UI设计平台，支持拖拽设计、AI创意辅助、多框架代码导出

## 🚀 项目特色

- **智能拖拽设计** - 可视化组件拖拽，所见即所得
- **AI创意思维台** - 图片识别 + 文字生成，助力创意设计
- **多框架支持** - Vue3、React、Angular等多框架代码导出
- **权限管理** - 基于RBAC的精细化权限控制
- **响应式设计** - 完美适配桌面端和移动端

## 🏗️ 技术架构

### 后端技术栈
- **框架**: Spring Boot 3.2.0
- **安全**: Spring Security 6.1.1 + JWT
- **ORM**: Spring Data JPA + Hibernate
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **构建工具**: Maven

### 前端技术栈
- **框架**: Vue 3.4.0 + TypeScript
- **构建工具**: Vite 4.5.14
- **UI组件**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router 4
- **HTTP客户端**: Axios

## 📦 项目结构

```
auto-ui-pliot/
├── ui-pilot-backend/          # 后端SpringBoot项目
│   ├── src/main/java/com/uipilot/
│   │   ├── config/           # 配置类
│   │   ├── controller/       # RESTful API控制器
│   │   ├── entity/          # 实体类
│   │   ├── repository/      # 数据访问层
│   │   ├── service/         # 业务逻辑层
│   │   ├── security/        # 安全配置
│   │   └── aspect/          # AOP切面
│   └── pom.xml
├── ui-pilot-frontend/        # 前端Vue3项目
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── components/      # 公共组件
│   │   ├── views/           # 页面视图
│   │   ├── router/          # 路由配置
│   │   ├── store/           # 状态管理
│   │   └── utils/           # 工具函数
│   └── package.json
└── README.md
```

## 🛠️ 快速开始

### 环境要求
- JDK 17+
- Node.js 16+
- MySQL 8.0+
- Redis

### 后端启动
```bash
cd ui-pilot-backend
mvn spring-boot:run
```

### 前端启动
```bash
cd ui-pilot-frontend
npm install
npm run dev
```

### 默认测试用户
- **管理员**: admin/admin123
- **普通用户**: user/user123
- **测试用户**: test/test123

## 📋 功能模块

### 🎯 驾驶舱总览
- 项目统计概览
- 最近活动记录
- 快速操作入口

### 🎨 设计工作室
- 可视化拖拽设计
- 组件库管理
- 实时预览功能
- 布局调整工具

### 🤖 AI创意思维台
- 图片识别分析
- 智能文字生成
- 设计建议推荐
- 创意灵感库

### 📦 组件市场
- 组件分类展示
- 组件搜索筛选
- 组件详情预览
- 组件收藏管理

### 👥 协作中心
- 团队项目管理
- 实时协作编辑
- 版本控制
- 评论反馈

### ⚙️ 系统设置
- 用户管理
- 权限配置
- 系统参数
- 数据备份

## 🔐 权限体系

### 角色定义
- **管理员(ADMIN)**: 系统所有权限
- **普通用户(USER)**: 基础设计权限
- **访客(GUEST)**: 只读权限

### 权限控制
- 基于注解的权限检查
- 路由级别的权限验证
- 按钮级别的权限控制

## 📊 数据库设计

### 核心表结构
- **用户表(user)**: 用户基本信息
- **角色表(role)**: 角色定义
- **权限表(permission)**: 权限定义
- **项目表(project)**: 项目管理
- **组件表(component)**: 组件库
- **设计表(design)**: 设计作品

## 🚀 部署说明

### 生产环境部署
1. 配置数据库连接
2. 配置Redis连接
3. 构建后端JAR包
4. 构建前端静态资源
5. 配置Nginx反向代理

### Docker部署
项目支持Docker容器化部署，具体配置参考部署文档。

## 🤝 开发规范

本项目遵循5A6S开发规范：
- **5A原则**: Architecture、API、Automation、Assurance、Agility
- **6S标准**: Structure、Standards、Security、Stability、Scalability、Sustainability

## 📝 更新日志

### v1.0.0 (2025-12-01)
- ✅ 完成前后端基础架构搭建
- ✅ 实现用户认证和权限管理
- ✅ 开发拖拽设计工作室
- ✅ 实现AI创意思维台
- ✅ 完成多框架代码导出
- ✅ 完善个人中心和系统设置

## 📞 联系我们

如有问题或建议，请通过以下方式联系：
- 邮箱: support@uipilot.com
- 项目地址: [GitHub Repository]

## 📄 许可证

本项目采用 MIT 许可证，详见 LICENSE 文件。
