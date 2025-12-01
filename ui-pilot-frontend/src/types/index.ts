// 用户相关类型
export interface User {
  id: number
  username: string
  email: string
  nickname: string
  phone?: string
  avatar?: string
  role: string
  status: string
  createdAt: string
  updatedAt: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  email: string
  nickname: string
  phone?: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: User
}

// 项目相关类型
export interface Project {
  id: number
  name: string
  description?: string
  type: string
  framework: string
  config: Record<string, any>
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  buildStatus: 'NOT_STARTED' | 'BUILDING' | 'SUCCESS' | 'FAILED'
  isPublic: boolean
  isDeleted: boolean
  downloadCount: number
  favoriteCount: number
  createdBy: number
  createdAt: string
  updatedAt: string
  createdByName?: string
}

export interface ProjectCreateRequest {
  name: string
  description?: string
  type: string
  framework: string
  config?: Record<string, any>
}

export interface ProjectUpdateRequest {
  name?: string
  description?: string
  type?: string
  framework?: string
  config?: Record<string, any>
  status?: string
  isPublic?: boolean
}

// 组件相关类型
export interface Component {
  id: number
  name: string
  description?: string
  type: string
  category: string
  tags?: string
  config: Record<string, any>
  code: string
  documentation?: string
  thumbnail?: string
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  isPublic: boolean
  isDeleted: boolean
  downloadCount: number
  favoriteCount: number
  createdBy: number
  createdAt: string
  updatedAt: string
  createdByName?: string
}

export interface ComponentCreateRequest {
  name: string
  description?: string
  type: string
  category: string
  tags?: string
  config: Record<string, any>
  code: string
  documentation?: string
  thumbnail?: string
  isPublic?: boolean
}

export interface ComponentUpdateRequest {
  name?: string
  description?: string
  type?: string
  category?: string
  tags?: string
  config?: Record<string, any>
  code?: string
  documentation?: string
  thumbnail?: string
  isPublic?: boolean
  status?: string
}

export interface ComponentStatistics {
  totalComponents: number
  userComponents: number
  publishedComponents: number
  uiComponents: number
  layoutComponents: number
  chartComponents: number
}

// AI相关类型
export interface AICreateRequest {
  prompt: string
  type: 'COMPONENT' | 'PAGE' | 'LAYOUT'
  style?: string
  framework?: string
  config?: Record<string, any>
}

export interface AIResponse {
  id: string
  type: string
  code: string
  preview: string
  description: string
  confidence: number
  createdAt: string
}

// 分页相关类型
export interface PageInfo {
  page: number
  size: number
  total: number
  pages: number
}

export interface PageResponse<T> {
  content: T[]
  pageable: {
    pageNumber: number
    pageSize: number
    sort: {
      sorted: boolean
      unsorted: boolean
      empty: boolean
    }
    offset: number
    paged: boolean
    unpaged: boolean
  }
  totalPages: number
  totalElements: number
  last: boolean
  first: boolean
  size: number
  number: number
  sort: {
    sorted: boolean
    unsorted: boolean
    empty: boolean
  }
  numberOfElements: number
  empty: boolean
}

// 通用响应类型
export interface Result<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 设置相关类型
export interface Settings {
  theme: 'light' | 'dark'
  language: 'zh-CN' | 'en-US'
  autoSave: boolean
  codeStyle: 'prettier' | 'standard'
  exportFormat: 'vue' | 'react' | 'html'
}

// 拖拽设计相关类型
export interface DragElement {
  id: string
  type: string
  name: string
  x: number
  y: number
  width: number
  height: number
  props: Record<string, any>
  children?: DragElement[]
}

export interface DesignCanvas {
  id: string
  name: string
  width: number
  height: number
  elements: DragElement[]
  backgroundColor: string
  createdAt: string
  updatedAt: string
}

// 代码导出相关类型
export interface ExportConfig {
  framework: 'vue' | 'react' | 'angular' | 'html'
  style: 'css' | 'scss' | 'less' | 'styled-components'
  typescript: boolean
  responsive: boolean
  minify: boolean
}

export interface ExportResult {
  files: Array<{
    name: string
    content: string
    type: string
  }>
  downloadUrl: string
  previewUrl: string
}