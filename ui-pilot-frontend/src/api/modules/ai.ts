import { request } from '../index'

// AI生成请求参数
export interface AIGenerateParams {
  prompt: string
  style?: string
  creativity?: number
  quality?: 'fast' | 'standard' | 'high'
  framework?: 'vue3' | 'react' | 'angular'
  components?: string[]
}

// AI生成响应数据
export interface AIGenerateResponse {
  id: string
  status: 'processing' | 'completed' | 'failed'
  result?: AIGenerationResult
  progress?: number
  estimated_time?: number
  error_message?: string
}

// AI生成结果
export interface AIGenerationResult {
  html_code: string
  css_code: string
  js_code?: string
  vue_code?: string
  react_code?: string
  preview_image?: string
  components: GeneratedComponent[]
  layout: LayoutInfo
  style_guide: StyleGuide
}

// 生成的组件
export interface GeneratedComponent {
  name: string
  type: string
  props: Record<string, any>
  children?: GeneratedComponent[]
}

// 布局信息
export interface LayoutInfo {
  type: 'grid' | 'flex' | 'absolute'
  columns?: number
  gap: number
  responsive: boolean
}

// 样式指南
export interface StyleGuide {
  colors: ColorPalette
  typography: TypographyConfig
  spacing: SpacingConfig
  shadows: ShadowConfig[]
}

// 颜色调色板
export interface ColorPalette {
  primary: string
  secondary: string
  accent: string
  background: string
  text: string
}

// 字体配置
export interface TypographyConfig {
  font_family: string
  font_sizes: Record<string, string>
  font_weights: Record<string, number>
  line_heights: Record<string, number>
}

// 间距配置
export interface SpacingConfig {
  base: number
  scale: number[]
}

// 阴影配置
export interface ShadowConfig {
  name: string
  value: string
}

// 图片识别请求参数
export interface ImageRecognitionParams {
  image: File | string
  detect_components?: boolean
  extract_colors?: boolean
  analyze_layout?: boolean
}

// 图片识别响应数据
export interface ImageRecognitionResponse {
  components: RecognizedComponent[]
  colors: RecognizedColor[]
  layout: RecognizedLayout
  confidence: number
}

// 识别的组件
export interface RecognizedComponent {
  type: string
  bounds: Bounds
  confidence: number
  properties: Record<string, any>
}

// 识别的颜色
export interface RecognizedColor {
  color: string
  percentage: number
  usage: string
}

// 识别的布局
export interface RecognizedLayout {
  type: string
  grid?: GridInfo
  flex?: FlexInfo
}

// 边界框
export interface Bounds {
  x: number
  y: number
  width: number
  height: number
}

// 网格信息
export interface GridInfo {
  columns: number
  rows: number
  gaps: { row: number; column: number }
}

// Flex布局信息
export interface FlexInfo {
  direction: 'row' | 'column'
  justify: string
  align: string
  wrap: boolean
}

// AI聊天消息
export interface AIChatMessage {
  role: 'user' | 'assistant'
  content: string
  timestamp: number
}

// AI聊天请求
export interface AIChatRequest {
  messages: AIChatMessage[]
  context?: 'design' | 'code' | 'general'
}

// AI聊天响应
export interface AIChatResponse {
  message: AIChatMessage
  suggestions?: string[]
  related_components?: string[]
}

// AI API
export const aiApi = {
  // 文字生成UI
  generateFromText: (params: AIGenerateParams): Promise<AIGenerateResponse> => {
    return request.post<AIGenerateResponse>('/ai/generate/text', params)
  },

  // 图片转UI
  generateFromImage: (params: ImageRecognitionParams, onProgress?: (progress: number) => void): Promise<AIGenerateResponse> => {
    const formData = new FormData()
    
    if (params.image instanceof File) {
      formData.append('image', params.image)
    } else {
      formData.append('image_url', params.image)
    }
    
    formData.append('detect_components', String(params.detect_components || true))
    formData.append('extract_colors', String(params.extract_colors || true))
    formData.append('analyze_layout', String(params.analyze_layout || true))
    
    return request.upload<AIGenerateResponse>('/ai/generate/image', formData, onProgress)
  },

  // 获取生成状态
  getGenerationStatus: (id: string): Promise<AIGenerateResponse> => {
    return request.get<AIGenerateResponse>(`/ai/generate/status/${id}`)
  },

  // 取消生成任务
  cancelGeneration: (id: string): Promise<void> => {
    return request.post<void>(`/ai/generate/cancel/${id}`)
  },

  // AI设计助手聊天
  chat: (params: AIChatRequest): Promise<AIChatResponse> => {
    return request.post<AIChatResponse>('/ai/chat', params)
  },

  // 获取生成历史
  getGenerationHistory: (page?: number, pageSize?: number): Promise<{
    items: AIGenerateResponse[]
    total: number
  }> => {
    return request.get('/ai/generate/history', { page, page_size: pageSize })
  },

  // 删除生成记录
  deleteGeneration: (id: string): Promise<void> => {
    return request.delete<void>(`/ai/generate/history/${id}`)
  },

  // 优化现有代码
  optimizeCode: (code: string, target: 'performance' | 'readability' | 'maintainability'): Promise<{
    original_code: string
    optimized_code: string
    improvements: string[]
  }> => {
    return request.post('/ai/optimize/code', { code, target })
  },

  // 代码转换
  convertCode: (code: string, from: string, to: string): Promise<{
    original_code: string
    converted_code: string
    warnings: string[]
  }> => {
    return request.post('/ai/convert/code', { code, from, to })
  },

  // 获取支持的AI模型
  getModels: (): Promise<{
    text_models: string[]
    image_models: string[]
    code_models: string[]
  }> => {
    return request.get('/ai/models')
  },

  // 获取使用统计
  getUsageStats: (): Promise<{
    total_generations: number
    successful_generations: number
    average_generation_time: number
    credits_remaining: number
  }> => {
    return request.get('/ai/usage/stats')
  }
}

export default aiApi