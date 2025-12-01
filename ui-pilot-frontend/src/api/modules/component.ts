import { request } from '../index'

// 组件信息
export interface ComponentInfo {
  id: number
  name: string
  description: string
  category: string
  framework: string
  version: string
  author: string
  downloads: number
  rating: number
  price?: number
  free: boolean
  tags: string[]
  preview_url?: string
  created_at: string
  updated_at: string
}

// 组件详情
export interface ComponentDetail extends ComponentInfo {
  install_code: string
  usage_code: string
  api_docs: ApiDoc[]
  dependencies: string[]
  reviews: ComponentReview[]
}

// API文档
export interface ApiDoc {
  name: string
  type: string
  default: string
  description: string
  required: boolean
}

// 组件评价
export interface ComponentReview {
  id: number
  user_id: number
  username: string
  rating: number
  content: string
  created_at: string
}

// 组件搜索参数
export interface ComponentSearchParams {
  keyword?: string
  category?: string
  framework?: string
  sort_by?: 'latest' | 'popular' | 'rating'
  page?: number
  page_size?: number
}

// 组件搜索响应
export interface ComponentSearchResponse {
  items: ComponentInfo[]
  total: number
  page: number
  page_size: number
}

// 组件下载记录
export interface DownloadRecord {
  id: number
  component_id: number
  component_name: string
  downloaded_at: string
}

// 组件API
export const componentApi = {
  // 搜索组件
  search: (params: ComponentSearchParams): Promise<ComponentSearchResponse> => {
    return request.get<ComponentSearchResponse>('/components/search', params)
  },

  // 获取组件详情
  getDetail: (id: number): Promise<ComponentDetail> => {
    return request.get<ComponentDetail>(`/components/${id}`)
  },

  // 下载组件
  download: (id: number): Promise<{ download_url: string }> => {
    return request.post<{ download_url: string }>(`/components/${id}/download`)
  },

  // 获取热门组件
  getPopular: (limit?: number): Promise<ComponentInfo[]> => {
    return request.get<ComponentInfo[]>('/components/popular', { limit })
  },

  // 获取最新组件
  getLatest: (limit?: number): Promise<ComponentInfo[]> => {
    return request.get<ComponentInfo[]>('/components/latest', { limit })
  },

  // 获取用户下载记录
  getDownloadHistory: (): Promise<DownloadRecord[]> => {
    return request.get<DownloadRecord[]>('/components/download-history')
  },

  // 评价组件
  review: (id: number, rating: number, content: string): Promise<void> => {
    return request.post<void>(`/components/${id}/review`, { rating, content })
  },

  // 获取组件分类
  getCategories: (): Promise<string[]> => {
    return request.get<string[]>('/components/categories')
  },

  // 上传组件（开发者）
  upload: (formData: FormData, onProgress?: (progress: number) => void): Promise<ComponentInfo> => {
    return request.upload<ComponentInfo>('/components/upload', formData, onProgress)
  },

  // 更新组件（开发者）
  update: (id: number, data: Partial<ComponentInfo>): Promise<ComponentInfo> => {
    return request.put<ComponentInfo>(`/components/${id}`, data)
  },

  // 删除组件（开发者）
  delete: (id: number): Promise<void> => {
    return request.delete<void>(`/components/${id}`)
  }
}

export default componentApi