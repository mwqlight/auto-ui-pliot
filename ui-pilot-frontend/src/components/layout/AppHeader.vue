<template>
  <header class="app-header">
    <!-- 左侧：Logo和导航切换 -->
    <div class="header-left">
      <div class="logo-section">
        <div class="logo">
          <div class="logo-icon">
            <div class="logo-circle"></div>
            <div class="logo-pulse"></div>
          </div>
          <span class="logo-text">UI Pilot</span>
        </div>
        <el-button
          class="nav-toggle"
          :icon="settings.layout.sidebarCollapsed ? 'Expand' : 'Fold'"
          @click="settings.toggleSidebar"
          circle
          size="small"
        />
      </div>
    </div>

    <!-- 中间：搜索框 -->
    <div class="header-center">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索组件、项目或功能..."
        class="search-input"
        :prefix-icon="Search"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button :icon="Search" @click="handleSearch" />
        </template>
      </el-input>
    </div>

    <!-- 右侧：用户操作 -->
    <div class="header-right">
      <!-- 通知 -->
      <el-dropdown trigger="click" class="header-action">
        <el-badge :value="5" :max="99" class="badge">
          <el-button :icon="Bell" circle />
        </el-badge>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item>
              <div class="notification-item">
                <div class="notification-icon success">
                  <el-icon><SuccessFilled /></el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">AI生成完成</div>
                  <div class="notification-desc">您的UI设计已生成完成</div>
                  <div class="notification-time">2分钟前</div>
                </div>
              </div>
            </el-dropdown-item>
            <el-dropdown-item>
              <div class="notification-item">
                <div class="notification-icon warning">
                  <el-icon><WarningFilled /></el-icon>
                </div>
                <div class="notification-content">
                  <div class="notification-title">组件更新</div>
                  <div class="notification-desc">5个组件有新版本可用</div>
                  <div class="notification-time">1小时前</div>
                </div>
              </div>
            </el-dropdown-item>
            <el-dropdown-item divided>
              <div class="view-all">查看全部通知</div>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <!-- 主题切换 -->
      <el-button
        :icon="settings.isDark ? Sunny : Moon"
        @click="settings.toggleTheme"
        circle
        class="header-action"
      />

      <!-- 语言切换 -->
      <el-button
        :icon="Setting"
        @click="settings.toggleLanguage"
        circle
        class="header-action"
      />

      <!-- 用户菜单 -->
      <el-dropdown trigger="click" class="user-menu">
        <div class="user-info">
          <el-avatar :size="32" :src="auth.user?.avatar" class="user-avatar">
            {{ auth.user?.username?.charAt(0).toUpperCase() }}
          </el-avatar>
          <span class="username">{{ auth.user?.username }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="router.push('/profile')">
              <el-icon><User /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item @click="router.push('/settings')">
              <el-icon><Setting /></el-icon>
              系统设置
            </el-dropdown-item>
            <el-dropdown-item divided>
              <el-icon><Document /></el-icon>
              我的项目
            </el-dropdown-item>
            <el-dropdown-item>
              <el-icon><Download /></el-icon>
              下载记录
            </el-dropdown-item>
            <el-dropdown-item divided>
              <el-icon><SwitchButton /></el-icon>
              <span @click="auth.logout">退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useSettingsStore } from '@/store/settings'
import {
  Search,
  Bell,
  Sunny,
  Moon,
  User,
  Setting,
  Document,
  Download,
  SwitchButton,
  ArrowDown,
  SuccessFilled,
  WarningFilled
} from '@element-plus/icons-vue'

const router = useRouter()
const auth = useAuthStore()
const settings = useSettingsStore()

const searchKeyword = ref('')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    // 跳转到搜索结果页或执行搜索
    console.log('搜索关键词:', searchKeyword.value)
  }
}
</script>

<style scoped lang="scss">
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: v-bind('settings.layout.headerHeight + "px"');
  padding: 0 24px;
  background: var(--bg-color-primary);
  border-bottom: 1px solid var(--border-color-light);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 1000;

  .header-left {
    display: flex;
    align-items: center;
    flex: 0 0 auto;

    .logo-section {
      display: flex;
      align-items: center;
      gap: 12px;

      .logo {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 600;
        font-size: 18px;
        color: var(--text-color-primary);

        .logo-icon {
          position: relative;
          width: 32px;
          height: 32px;

          .logo-circle {
            width: 100%;
            height: 100%;
            background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
            border-radius: 50%;
            animation: logo-rotate 8s linear infinite;
          }

          .logo-pulse {
            position: absolute;
            top: 50%;
            left: 50%;
            width: 4px;
            height: 4px;
            background: white;
            border-radius: 50%;
            transform: translate(-50%, -50%);
            animation: logo-pulse 2s ease-in-out infinite;
          }
        }

        .logo-text {
          background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
        }
      }

      .nav-toggle {
        border: 1px solid var(--border-color-light);
        background: var(--bg-color-secondary);
        
        &:hover {
          border-color: var(--primary-color);
          background: var(--primary-color);
          color: white;
        }
      }
    }
  }

  .header-center {
    flex: 0 1 400px;
    margin: 0 24px;

    .search-input {
      :deep(.el-input__wrapper) {
        background: var(--bg-color-secondary);
        border: 1px solid var(--border-color-light);
        border-radius: 20px;
        box-shadow: var(--shadow-sm);
        
        &:hover {
          border-color: var(--primary-color);
        }

        &.is-focus {
          border-color: var(--primary-color);
          box-shadow: 0 0 0 2px var(--primary-color-20);
        }
      }

      :deep(.el-input-group__append) {
        background: var(--primary-color);
        border: none;
        border-radius: 0 20px 20px 0;
        
        .el-button {
          color: white;
          
          &:hover {
            background: var(--primary-color-dark);
          }
        }
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 8px;
    flex: 0 0 auto;

    .header-action {
      border: 1px solid var(--border-color-light);
      background: var(--bg-color-secondary);
      
      &:hover {
        border-color: var(--primary-color);
        background: var(--primary-color);
        color: white;
      }
    }

    .badge {
      :deep(.el-badge__content) {
        background: var(--accent-color);
        border: 2px solid var(--bg-color-primary);
      }
    }

    .user-menu {
      cursor: pointer;
      
      .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 4px 12px;
        border-radius: 20px;
        background: var(--bg-color-secondary);
        border: 1px solid var(--border-color-light);
        transition: all 0.3s ease;

        &:hover {
          border-color: var(--primary-color);
          background: var(--primary-color-10);
        }

        .user-avatar {
          background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
        }

        .username {
          font-weight: 500;
          color: var(--text-color-primary);
        }
      }
    }
  }
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 8px 0;
  min-width: 280px;

  .notification-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border-radius: 8px;
    flex-shrink: 0;

    &.success {
      background: var(--success-color-10);
      color: var(--success-color);
    }

    &.warning {
      background: var(--warning-color-10);
      color: var(--warning-color);
    }
  }

  .notification-content {
    flex: 1;

    .notification-title {
      font-weight: 600;
      color: var(--text-color-primary);
      margin-bottom: 2px;
    }

    .notification-desc {
      font-size: 12px;
      color: var(--text-color-secondary);
      margin-bottom: 4px;
    }

    .notification-time {
      font-size: 11px;
      color: var(--text-color-tertiary);
    }
  }
}

.view-all {
  text-align: center;
  color: var(--primary-color);
  font-weight: 500;
  padding: 8px 0;
}

@keyframes logo-rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes logo-pulse {
  0%, 100% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 0.5;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

// 响应式设计
@media (max-width: 768px) {
  .app-header {
    padding: 0 16px;

    .header-center {
      display: none;
    }

    .header-right {
      gap: 4px;

      .user-menu .user-info .username {
        display: none;
      }
    }
  }
}
</style>