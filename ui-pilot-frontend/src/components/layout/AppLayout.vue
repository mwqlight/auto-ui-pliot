<template>
  <div class="app-layout" :class="{ 'sidebar-collapsed': settings.layout.sidebarCollapsed }">
    <!-- 应用头部 -->
    <AppHeader />
    
    <!-- 侧边栏 -->
    <AppSidebar />
    
    <!-- 主内容区域 -->
    <main class="main-content">
      <div class="content-wrapper">
        <!-- 页面标题和面包屑 -->
        <div class="page-header">
          <div class="page-title-section">
            <h1 class="page-title">{{ pageTitle }}</h1>
            <div class="page-actions">
              <slot name="header-actions"></slot>
            </div>
          </div>
          
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbItems" :key="item.path">
              <router-link v-if="item.path" :to="item.path">{{ item.title }}</router-link>
              <span v-else>{{ item.title }}</span>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <!-- 页面内容 -->
        <div class="page-content">
          <slot></slot>
        </div>
      </div>
    </main>
    
    <!-- AI助手悬浮按钮 -->
    <AIAssistant />
    
    <!-- 全局加载状态 -->
    <GlobalLoading />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useSettingsStore } from '@/store/settings'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AIAssistant from '../ai/AIAssistant.vue'
import GlobalLoading from '../feedback/GlobalLoading.vue'

const route = useRoute()
const settings = useSettingsStore()

// 页面标题
const pageTitle = computed(() => {
  return route.meta?.title || 'UI Pilot'
})

// 面包屑导航
const breadcrumbItems = computed(() => {
  const items = []
  
  // 添加首页
  items.push({
    title: '首页',
    path: '/dashboard'
  })
  
  // 添加当前路由的父级路由
  if (route.matched.length > 1) {
    route.matched.slice(0, -1).forEach(match => {
      if (match.meta?.title) {
        items.push({
          title: match.meta.title as string,
          path: match.path
        })
      }
    })
  }
  
  // 添加当前页面
  items.push({
    title: pageTitle.value,
    path: ''
  })
  
  return items
})
</script>

<style scoped lang="scss">
.app-layout {
  min-height: 100vh;
  background: var(--bg-color-primary);
  position: relative;

  .main-content {
    margin-left: v-bind('settings.layout.sidebarWidth + "px"');
    margin-top: v-bind('settings.layout.headerHeight + "px"');
    min-height: calc(100vh - v-bind('settings.layout.headerHeight + "px"'));
    transition: margin-left 0.3s ease;
  }

  &.sidebar-collapsed {
    .main-content {
      margin-left: 64px;
    }
  }
}

.content-wrapper {
  padding: 24px;
  max-width: 100%;
  overflow-x: hidden;
}

.page-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color-light);
}

.page-title-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;

  .page-title {
    font-size: 28px;
    font-weight: 700;
    color: var(--text-color-primary);
    margin: 0;
    background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }

  .page-actions {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

.breadcrumb {
  :deep(.el-breadcrumb__item) {
    .el-breadcrumb__inner {
      color: var(--text-color-secondary);
      font-size: 14px;
      
      a {
        color: var(--text-color-secondary);
        text-decoration: none;
        transition: color 0.3s ease;
        
        &:hover {
          color: var(--primary-color);
        }
      }
    }

    &:last-child {
      .el-breadcrumb__inner {
        color: var(--primary-color);
        font-weight: 600;
      }
    }
  }
}

.page-content {
  background: var(--bg-color-primary);
  border-radius: 16px;
  min-height: 400px;
}

// 响应式设计
@media (max-width: 1200px) {
  .content-wrapper {
    padding: 20px;
  }

  .page-title-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;

    .page-title {
      font-size: 24px;
    }
  }
}

@media (max-width: 768px) {
  .app-layout {
    .main-content {
      margin-left: 0;
    }

    &.sidebar-collapsed {
      .main-content {
        margin-left: 0;
      }
    }
  }

  .content-wrapper {
    padding: 16px;
  }

  .page-title {
    font-size: 20px !important;
  }
}

// 暗色主题适配
:global(.dark) {
  .app-layout {
    background: var(--bg-color-primary);
  }

  .page-header {
    border-bottom-color: var(--border-color-dark);
  }

  .page-content {
    background: var(--bg-color-secondary);
  }
}
</style>