<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <AppHeader />
    
    <!-- 侧边栏导航 -->
    <div class="sidebar" :class="{ collapsed: settings.layout.sidebarCollapsed }">
      <div class="sidebar-content">
        <!-- 导航菜单 -->
        <el-menu
          :default-active="currentRoute"
          class="sidebar-menu"
          :collapse="settings.layout.sidebarCollapsed"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/dashboard">
            <el-icon><Monitor /></el-icon>
            <template #title>驾驶舱</template>
          </el-menu-item>
          
          <el-menu-item index="/studio">
            <el-icon><Edit /></el-icon>
            <template #title>设计工作室</template>
          </el-menu-item>
          
          <el-menu-item index="/ai-creative">
            <el-icon><Star /></el-icon>
            <template #title>AI创意思维台</template>
          </el-menu-item>
          
          <el-menu-item index="/code-lab">
            <el-icon><Document /></el-icon>
            <template #title>代码实验室</template>
          </el-menu-item>
          
          <el-menu-item index="/component-market">
            <el-icon><Grid /></el-icon>
            <template #title>组件市场</template>
          </el-menu-item>
          
          <el-menu-item index="/profile">
            <el-icon><User /></el-icon>
            <template #title>个人中心</template>
          </el-menu-item>
          
          <el-menu-item index="/settings">
            <el-icon><Setting /></el-icon>
            <template #title>系统设置</template>
          </el-menu-item>
        </el-menu>
        
        <!-- 底部操作 -->
        <div class="sidebar-footer">
          <el-button 
            type="primary" 
            class="new-project-btn"
            @click="handleNewProject"
          >
            <el-icon><Plus /></el-icon>
            <span v-if="!settings.layout.sidebarCollapsed">新建项目</span>
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 主内容区域 -->
    <main class="main-content" :class="{ 'sidebar-collapsed': settings.layout.sidebarCollapsed }">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useSettingsStore } from '@/store/settings'
import AppHeader from './AppHeader.vue'
import {
  Monitor,
  Edit,
  Document,
  Grid,
  User,
  Setting,
  Plus
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const settings = useSettingsStore()

const currentRoute = computed(() => route.path)

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const handleNewProject = () => {
  // 处理新建项目逻辑
  console.log('新建项目')
}
</script>

<style scoped lang="scss">
.main-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg-color-primary);
}

.sidebar {
  position: fixed;
  top: v-bind('settings.layout.headerHeight + "px"');
  left: 0;
  width: 240px;
  height: calc(100vh - v-bind('settings.layout.headerHeight + "px"'));
  background: var(--bg-color-secondary);
  border-right: 1px solid var(--border-color-light);
  transition: all 0.3s ease;
  z-index: 999;

  &.collapsed {
    width: 64px;
  }

  .sidebar-content {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 16px 0;
  }

  .sidebar-menu {
    flex: 1;
    border: none;
    background: transparent;

    :deep(.el-menu-item) {
      height: 48px;
      margin: 0 8px 4px;
      border-radius: 8px;
      color: var(--text-color-secondary);
      transition: all 0.3s ease;

      &:hover {
        background: var(--primary-color-10);
        color: var(--primary-color);
      }

      &.is-active {
        background: var(--primary-color);
        color: white;
      }

      .el-icon {
        font-size: 18px;
      }
    }
  }

  .sidebar-footer {
    padding: 16px 8px 0;
    border-top: 1px solid var(--border-color-light);

    .new-project-btn {
      width: 100%;
      height: 40px;
      background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
      border: none;
      border-radius: 8px;
      font-weight: 500;

      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px var(--primary-color-30);
      }
    }
  }
}

.main-content {
  margin-left: 240px;
  margin-top: v-bind('settings.layout.headerHeight + "px"');
  height: calc(100vh - v-bind('settings.layout.headerHeight + "px"'));
  overflow-y: auto;
  transition: margin-left 0.3s ease;

  &.sidebar-collapsed {
    margin-left: 64px;
  }
}

// 响应式设计
@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);

    &.collapsed {
      transform: translateX(-100%);
    }

    &.mobile-open {
      transform: translateX(0);
    }
  }

  .main-content {
    margin-left: 0;

    &.sidebar-collapsed {
      margin-left: 0;
    }
  }
}
</style>