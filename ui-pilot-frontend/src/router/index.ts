import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Dashboard',
      component: () => import('@/views/Dashboard.vue'),
      meta: {
        title: '驾驶舱总览',
        requiresAuth: true
      }
    },
    {
      path: '/studio',
      name: 'Studio',
      component: () => import('@/views/Studio.vue'),
      meta: {
        title: '拖拽设计工作室',
        requiresAuth: true
      }
    },
    {
      path: '/ai-creative',
      name: 'AiCreative',
      component: () => import('@/views/AiCreative.vue'),
      meta: {
        title: 'AI创意思维台',
        requiresAuth: true
      }
    },
    {
      path: '/code-lab',
      name: 'CodeLab',
      component: () => import('@/views/CodeLab.vue'),
      meta: {
        title: '代码实验室',
        requiresAuth: true
      }
    },
    {
      path: '/component-market',
      name: 'ComponentMarket',
      component: () => import('@/views/ComponentMarket.vue'),
      meta: {
        title: '组件市场',
        requiresAuth: true
      }
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: {
        title: '登录',
        requiresAuth: false
      }
    },
    {
      path: '/profile',
      name: 'Profile',
      component: () => import('@/views/Profile.vue'),
      meta: {
        title: '个人中心',
        requiresAuth: true
      }
    },
    {
      path: '/settings',
      name: 'Settings',
      component: () => import('@/views/Settings.vue'),
      meta: {
        title: '系统设置',
        requiresAuth: true
      }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - UI Pilot`
  }
  
  // 检查认证
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('access_token')
    if (!token) {
      next('/login')
      return
    }
    
    // 检查权限
    if (to.meta.requiresPermission) {
      const userInfo = localStorage.getItem('user_info')
      if (userInfo) {
        try {
          const user = JSON.parse(userInfo)
          // 简化权限检查：实际应该从后端获取用户权限列表
          if (user.username === 'admin') {
            // admin用户拥有所有权限
            next()
          } else {
            // 普通用户权限检查
            const hasPermission = checkUserPermission(user, to.meta.requiresPermission)
            if (hasPermission) {
              next()
            } else {
              // 权限不足，跳转到无权限页面或首页
              next('/dashboard')
            }
          }
        } catch (error) {
          console.error('解析用户信息失败:', error)
          next('/login')
        }
      } else {
        next('/login')
      }
    } else {
      next()
    }
  } else {
    next()
  }
})

/**
 * 检查用户权限
 */
function checkUserPermission(user: any, requiredPermission: string | string[]): boolean {
  // 简化实现：实际应该从后端获取用户权限列表
  const userPermissions = getDefaultPermissions(user.username)
  
  if (Array.isArray(requiredPermission)) {
    return requiredPermission.some(permission => userPermissions.includes(permission))
  } else {
    return userPermissions.includes(requiredPermission)
  }
}

/**
 * 获取默认权限（简化实现）
 */
function getDefaultPermissions(username: string): string[] {
  if (username === 'admin') {
    return ['user:read', 'user:write', 'component:read', 'component:write', 'project:read', 'project:write']
  } else {
    return ['component:read', 'project:read', 'project:write']
  }
}

export default router