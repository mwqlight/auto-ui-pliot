import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, type UserInfo, type LoginParams, type RegisterParams } from '@/api/modules/auth'
import { useRouter } from 'vue-router'

// 用户认证状态管理
export const useAuthStore = defineStore('auth', () => {
  const router = useRouter()
  
  // 状态
  const user = ref<UserInfo | null>(null)
  const accessToken = ref<string>('')
  const refreshToken = ref<string>('')
  const isAuthenticated = computed(() => !!accessToken.value && !!user.value)
  const isLoading = ref(false)
  const error = ref<string>('')

  // 从本地存储恢复状态
  const restoreAuthState = () => {
    const storedToken = localStorage.getItem('access_token')
    const storedUser = localStorage.getItem('user_info')
    
    if (storedToken) {
      accessToken.value = storedToken
    }
    
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
      } catch {
        user.value = null
      }
    }
  }

  // 保存到本地存储
  const persistAuthState = () => {
    if (accessToken.value) {
      localStorage.setItem('access_token', accessToken.value)
    }
    
    if (user.value) {
      localStorage.setItem('user_info', JSON.stringify(user.value))
    }
  }

  // 清除本地存储
  const clearAuthState = () => {
    localStorage.removeItem('access_token')
    localStorage.removeItem('refresh_token')
    localStorage.removeItem('user_info')
  }

  // 用户登录
  const login = async (params: LoginParams) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const response = await authApi.login(params)
      
      accessToken.value = response.access_token
      refreshToken.value = response.refresh_token
      user.value = response.user
      
      // 保存到本地存储
      localStorage.setItem('access_token', response.access_token)
      localStorage.setItem('refresh_token', response.refresh_token)
      localStorage.setItem('user_info', JSON.stringify(response.user))
      
      // 跳转到首页
      router.push('/dashboard')
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || '登录失败，请检查用户名和密码'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 用户注册
  const register = async (params: RegisterParams) => {
    isLoading.value = true
    error.value = ''
    
    try {
      await authApi.register(params)
      
      // 注册成功后自动登录
      const loginParams: LoginParams = {
        username: params.username,
        password: params.password
      }
      
      return await login(loginParams)
    } catch (err: any) {
      error.value = err.response?.data?.message || '注册失败，请稍后重试'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 用户登出
  const logout = async () => {
    try {
      await authApi.logout()
    } catch (err) {
      console.error('登出失败:', err)
    } finally {
      // 清除状态
      user.value = null
      accessToken.value = ''
      refreshToken.value = ''
      
      // 清除本地存储
      clearAuthState()
      
      // 跳转到登录页
      router.push('/login')
    }
  }

  // 获取当前用户信息
  const getCurrentUser = async () => {
    try {
      const userInfo = await authApi.getCurrentUser()
      user.value = userInfo
      localStorage.setItem('user_info', JSON.stringify(userInfo))
      return userInfo
    } catch (err) {
      console.error('获取用户信息失败:', err)
      // 如果获取失败，清除认证状态
      clearAuthState()
      throw err
    }
  }

  // 刷新token
  const refreshAccessToken = async () => {
    if (!refreshToken.value) {
      throw new Error('没有可用的刷新token')
    }
    
    try {
      const response = await authApi.refreshToken(refreshToken.value)
      
      accessToken.value = response.access_token
      refreshToken.value = response.refresh_token
      
      // 更新本地存储
      localStorage.setItem('access_token', response.access_token)
      localStorage.setItem('refresh_token', response.refresh_token)
      
      return response
    } catch (err) {
      // 刷新失败，清除认证状态
      clearAuthState()
      throw err
    }
  }

  // 修改密码
  const changePassword = async (oldPassword: string, newPassword: string) => {
    try {
      await authApi.changePassword({ oldPassword, newPassword })
    } catch (err: any) {
      throw new Error(err.response?.data?.message || '修改密码失败')
    }
  }

  // 重置密码
  const resetPassword = async (email: string) => {
    try {
      await authApi.resetPassword(email)
    } catch (err: any) {
      throw new Error(err.response?.data?.message || '重置密码失败')
    }
  }

  // 检查认证状态
  const checkAuth = async () => {
    if (!accessToken.value) {
      restoreAuthState()
    }
    
    if (accessToken.value && !user.value) {
      try {
        await getCurrentUser()
      } catch {
        // 如果获取用户信息失败，清除认证状态
        clearAuthState()
      }
    }
    
    return isAuthenticated.value
  }

  // 初始化认证状态
  const initAuth = () => {
    restoreAuthState()
    
    // 如果有token但没有用户信息，尝试获取用户信息
    if (accessToken.value && !user.value) {
      getCurrentUser().catch(() => {
        // 忽略错误，保持当前状态
      })
    }
  }

  return {
    // 状态
    user,
    accessToken,
    refreshToken,
    isAuthenticated,
    isLoading,
    error,
    
    // 计算属性
    isAdmin: computed(() => user.value?.role === 'admin'),
    
    // 方法
    login,
    register,
    logout,
    getCurrentUser,
    refreshAccessToken,
    changePassword,
    resetPassword,
    checkAuth,
    initAuth,
    clearAuthState
  }
})