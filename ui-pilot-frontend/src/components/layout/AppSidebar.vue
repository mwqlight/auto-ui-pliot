<template>
  <aside class="app-sidebar" :class="{ collapsed: settings.layout.sidebarCollapsed }">
    <!-- 导航菜单 -->
    <nav class="sidebar-nav">
      <!-- 主导航 -->
      <div class="nav-section">
        <div class="nav-title">主要功能</div>
        <ul class="nav-menu">
          <li
            v-for="item in mainNavItems"
            :key="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
            @click="navigateTo(item.path)"
          >
            <div class="nav-link">
              <el-icon class="nav-icon">
                <component :is="item.icon" />
              </el-icon>
              <span class="nav-text">{{ item.name }}</span>
              <div v-if="item.badge" class="nav-badge">{{ item.badge }}</div>
            </div>
          </li>
        </ul>
      </div>

      <!-- 设计工具 -->
      <div class="nav-section">
        <div class="nav-title">设计工具</div>
        <ul class="nav-menu">
          <li
            v-for="item in designNavItems"
            :key="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
            @click="navigateTo(item.path)"
          >
            <div class="nav-link">
              <el-icon class="nav-icon">
                <component :is="item.icon" />
              </el-icon>
              <span class="nav-text">{{ item.name }}</span>
            </div>
          </li>
        </ul>
      </div>

      <!-- 资源中心 -->
      <div class="nav-section">
        <div class="nav-title">资源中心</div>
        <ul class="nav-menu">
          <li
            v-for="item in resourceNavItems"
            :key="item.path"
            class="nav-item"
            :class="{ active: isActive(item.path) }"
            @click="navigateTo(item.path)"
          >
            <div class="nav-link">
              <el-icon class="nav-icon">
                <component :is="item.icon" />
              </el-icon>
              <span class="nav-text">{{ item.name }}</span>
              <div v-if="item.badge" class="nav-badge">{{ item.badge }}</div>
            </div>
          </li>
        </ul>
      </div>
    </nav>

    <!-- 底部操作 -->
    <div class="sidebar-footer">
      <!-- 快速操作 -->
      <div class="quick-actions">
        <el-tooltip
          v-for="action in quickActions"
          :key="action.name"
          :content="action.name"
          placement="right"
        >
          <el-button
            :icon="action.icon"
            circle
            size="small"
            class="quick-action-btn"
            @click="action.handler"
          />
        </el-tooltip>
      </div>

      <!-- 用户状态 -->
      <div class="user-status">
        <div class="status-indicator" :class="userStatus"></div>
        <span class="status-text">{{ statusText }}</span>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useSettingsStore } from '@/store/settings'
import { useAIStore } from '@/store/ai'
import {
  House,
  Star,
  Monitor,
  ShoppingCart,
  Setting,
  Brush,
  Picture,
  Collection,
  Download,
  ChatDotRound,
  Plus,
  Upload
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const settings = useSettingsStore()
const ai = useAIStore()

// 导航项配置
const mainNavItems = [
  { name: '驾驶舱', path: '/dashboard', icon: House, badge: null },
  { name: 'AI创意思维', path: '/ai-creative', icon: Star, badge: 'NEW' },
  { name: '拖拽设计', path: '/studio', icon: Monitor, badge: null },
  { name: '组件市场', path: '/market', icon: ShoppingCart, badge: 'HOT' },
  { name: '系统设置', path: '/settings', icon: Setting, badge: null }
]

const designNavItems = [
  { name: '画布设计', path: '/canvas', icon: Brush, badge: null },
  { name: '图片识别', path: '/image-recognition', icon: Picture, badge: null },
  { name: '组件库', path: '/components', icon: Collection, badge: null }
]

const resourceNavItems = [
  { name: '模板中心', path: '/templates', icon: Star, badge: null },
  { name: '下载管理', path: '/downloads', icon: Download, badge: null },
  { name: '帮助文档', path: '/help', icon: ChatDotRound, badge: null }
]

// 快速操作
const quickActions = [
  {
    name: '新建项目',
    icon: Plus,
    handler: () => {
      console.log('新建项目')
      // 这里可以打开新建项目的对话框
    }
  },
  {
    name: '导入设计',
    icon: Upload,
    handler: () => {
      console.log('导入设计')
      // 这里可以打开导入设计的对话框
    }
  },
  {
    name: 'AI助手',
    icon: Star,
    handler: () => {
      console.log('打开AI助手')
      // 这里可以打开AI助手对话框
    }
  }
]

// 计算属性
const isActive = (path: string) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const userStatus = computed(() => {
  return auth.isAuthenticated ? 'online' : 'offline'
})

const statusText = computed(() => {
  return auth.isAuthenticated ? '在线' : '离线'
})

// 方法
const navigateTo = (path: string) => {
  router.push(path)
}

// 初始化
const init = () => {
  // 可以在这里添加初始化逻辑
}

init()
</script>

<style scoped lang="scss">
.app-sidebar {
  width: v-bind('settings.layout.sidebarWidth + "px"');
  height: calc(100vh - v-bind('settings.layout.headerHeight + "px"'));
  background: var(--bg-color-secondary);
  border-right: 1px solid var(--border-color-light);
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
  position: fixed;
  left: 0;
  top: v-bind('settings.layout.headerHeight + "px"');
  z-index: 999;

  &.collapsed {
    width: 64px;

    .nav-title,
    .nav-text,
    .status-text {
      opacity: 0;
      width: 0;
      overflow: hidden;
    }

    .nav-section {
      padding: 0 12px;
    }

    .sidebar-footer {
      padding: 0 12px;
    }
  }
}

.sidebar-nav {
  flex: 1;
  padding: 0;
  overflow-y: auto;

  &::-webkit-scrollbar {
    width: 4px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: var(--border-color-light);
    border-radius: 2px;
  }
}

.nav-section {
  padding: 0 20px;
  margin-bottom: 24px;

  &:first-child {
    margin-top: 20px;
  }
}

.nav-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-color-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.nav-menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.nav-item {
  margin-bottom: 4px;
  position: relative;

  &.active {
    .nav-link {
      background: var(--primary-color-10);
      border-color: var(--primary-color);
      color: var(--primary-color);

      .nav-icon {
        color: var(--primary-color);
      }

      &::before {
        content: '';
        position: absolute;
        left: -20px;
        top: 50%;
        transform: translateY(-50%);
        width: 4px;
        height: 20px;
        background: var(--primary-color);
        border-radius: 0 2px 2px 0;
      }
    }
  }

  &:hover:not(.active) {
    .nav-link {
      background: var(--bg-color-hover);
      border-color: var(--border-color-hover);
    }
  }
}

.nav-link {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-radius: 12px;
  border: 1px solid transparent;
  color: var(--text-color-secondary);
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;

  .nav-icon {
    font-size: 18px;
    margin-right: 12px;
    flex-shrink: 0;
    color: var(--text-color-tertiary);
    transition: color 0.3s ease;
  }

  .nav-text {
    font-weight: 500;
    flex: 1;
    transition: opacity 0.3s ease;
  }

  .nav-badge {
    background: var(--accent-color);
    color: white;
    font-size: 10px;
    font-weight: 600;
    padding: 2px 6px;
    border-radius: 8px;
    margin-left: 8px;
  }
}

.sidebar-footer {
  padding: 0 20px 20px;
  border-top: 1px solid var(--border-color-light);
  margin-top: auto;
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  margin: 16px 0;

  .quick-action-btn {
    border: 1px solid var(--border-color-light);
    background: var(--bg-color-primary);
    
    &:hover {
      border-color: var(--primary-color);
      background: var(--primary-color);
      color: white;
    }
  }
}

.user-status {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 0;
  border-top: 1px solid var(--border-color-light);

  .status-indicator {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    flex-shrink: 0;

    &.online {
      background: var(--success-color);
      box-shadow: 0 0 0 2px var(--success-color-20);
      animation: status-pulse 2s ease-in-out infinite;
    }

    &.offline {
      background: var(--text-color-tertiary);
    }
  }

  .status-text {
    font-size: 12px;
    color: var(--text-color-secondary);
    transition: opacity 0.3s ease;
  }
}

@keyframes status-pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.2);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .app-sidebar {
    transform: translateX(-100%);
    
    &.collapsed {
      transform: translateX(0);
      width: 100%;
    }
  }
}

// 暗色主题适配
:global(.dark) {
  .app-sidebar {
    background: var(--bg-color-secondary);
    border-right-color: var(--border-color-dark);
  }

  .nav-link {
    color: var(--text-color-secondary);
    
    &:hover {
      background: var(--bg-color-hover);
    }
  }
}
</style>