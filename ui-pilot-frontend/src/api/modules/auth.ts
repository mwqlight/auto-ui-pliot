import { request } from '../index'

// 登录请求参数
export interface LoginParams {
  username: string
  password: string
}

// 登录响应数据
export interface LoginResponse {
  access_token: string
  refresh_token: string
  expires_in: number
  user: UserInfo
}

// 用户信息
export interface UserInfo {
  id: number
  username: string
  email: string
  avatar?: string
  role: string
  created_at: string
  last_login?: string
}

// 注册请求参数
export interface RegisterParams {
  username: string
  email: string
  password: string
  confirmPassword: string
}

// 认证API
export const authApi = {
  // 用户登录
  login: (params: LoginParams): Promise<LoginResponse> => {
    return request.post<LoginResponse>('/auth/login', params)
  },

  // 用户注册
  register: (params: RegisterParams): Promise<void> => {
    return request.post<void>('/auth/register', params)
  },

  // 获取当前用户信息
  getCurrentUser: (): Promise<UserInfo> => {
    return request.get<UserInfo>('/auth/me')
  },

  // 刷新token
  refreshToken: (refreshToken: string): Promise<LoginResponse> => {
    return request.post<LoginResponse>('/auth/refresh', { refresh_token: refreshToken })
  },

  // 用户登出
  logout: (): Promise<void> => {
    return request.post<void>('/auth/logout')
  },

  // 修改密码
  changePassword: (params: { oldPassword: string; newPassword: string }): Promise<void> => {
    return request.post<void>('/auth/change-password', params)
  },

  // 重置密码
  resetPassword: (email: string): Promise<void> => {
    return request.post<void>('/auth/reset-password', { email })
  }
}

export default authApi