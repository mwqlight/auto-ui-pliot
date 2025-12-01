import { request } from '../index'

// 项目信息
export interface ProjectInfo {
  id: number
  name: string
  description?: string
  framework: string
  status: 'active' | 'archived' | 'deleted'
  created_at: string
  updated_at: string
  last_modified_by: string
  file_count: number
  size: number
  collaborators: ProjectCollaborator[]
}

// 项目协作者
export interface ProjectCollaborator {
  user_id: number
  username: string
  role: 'owner' | 'editor' | 'viewer'
  joined_at: string
}

// 项目文件
export interface ProjectFile {
  id: number
  name: string
  type: 'file' | 'folder'
  path: string
  size?: number
  created_at: string
  updated_at: string
  content?: string
  children?: ProjectFile[]
}

// 项目设置
export interface ProjectSettings {
  id: number
  project_id: number
  auto_save: boolean
  save_interval: number
  code_format: 'prettier' | 'eslint'
  theme: string
  hotkeys: Record<string, string>
  plugins: string[]
}

// 项目模板
export interface ProjectTemplate {
  id: number
  name: string
  description: string
  framework: string
  category: string
  preview_url?: string
  files: ProjectFile[]
  created_at: string
}

// 项目创建参数
export interface CreateProjectParams {
  name: string
  description?: string
  framework: string
  template_id?: number
}

// 项目更新参数
export interface UpdateProjectParams {
  name?: string
  description?: string
  status?: 'active' | 'archived'
}

// 文件操作参数
export interface FileOperationParams {
  project_id: number
  path: string
  content?: string
}

// 项目API
export const projectApi = {
  // 获取项目列表
  getList: (params?: { status?: string; page?: number; page_size?: number }): Promise<{
    items: ProjectInfo[]
    total: number
  }> => {
    return request.get('/projects', params)
  },

  // 创建项目
  create: (params: CreateProjectParams): Promise<ProjectInfo> => {
    return request.post<ProjectInfo>('/projects', params)
  },

  // 获取项目详情
  getDetail: (id: number): Promise<ProjectInfo> => {
    return request.get<ProjectInfo>(`/projects/${id}`)
  },

  // 更新项目
  update: (id: number, params: UpdateProjectParams): Promise<ProjectInfo> => {
    return request.put<ProjectInfo>(`/projects/${id}`, params)
  },

  // 删除项目
  delete: (id: number): Promise<void> => {
    return request.delete<void>(`/projects/${id}`)
  },

  // 获取项目文件结构
  getFiles: (id: number, path?: string): Promise<ProjectFile[]> => {
    return request.get<ProjectFile[]>(`/projects/${id}/files`, { path })
  },

  // 创建文件/文件夹
  createFile: (params: FileOperationParams & { type: 'file' | 'folder' }): Promise<ProjectFile> => {
    return request.post<ProjectFile>('/projects/files', params)
  },

  // 读取文件内容
  readFile: (params: FileOperationParams): Promise<{ content: string }> => {
    return request.get<{ content: string }>('/projects/files/content', params)
  },

  // 写入文件内容
  writeFile: (params: FileOperationParams & { content: string }): Promise<void> => {
    return request.post<void>('/projects/files/content', params)
  },

  // 删除文件/文件夹
  deleteFile: (params: FileOperationParams): Promise<void> => {
    return request.delete<void>('/projects/files', params)
  },

  // 重命名文件/文件夹
  renameFile: (params: FileOperationParams & { new_path: string }): Promise<ProjectFile> => {
    return request.put<ProjectFile>('/projects/files/rename', params)
  },

  // 获取项目设置
  getSettings: (project_id: number): Promise<ProjectSettings> => {
    return request.get<ProjectSettings>(`/projects/${project_id}/settings`)
  },

  // 更新项目设置
  updateSettings: (project_id: number, settings: Partial<ProjectSettings>): Promise<ProjectSettings> => {
    return request.put<ProjectSettings>(`/projects/${project_id}/settings`, settings)
  },

  // 导出项目
  export: (id: number, format: 'zip' | 'git' = 'zip'): Promise<{ download_url: string }> => {
    return request.post<{ download_url: string }>(`/projects/${id}/export`, { format })
  },

  // 导入项目
  import: (file: File, params?: { name?: string; framework?: string }): Promise<ProjectInfo> => {
    const formData = new FormData()
    formData.append('file', file)
    if (params?.name) formData.append('name', params.name)
    if (params?.framework) formData.append('framework', params.framework)
    
    return request.upload<ProjectInfo>('/projects/import', formData)
  },

  // 获取项目模板
  getTemplates: (params?: { framework?: string; category?: string }): Promise<ProjectTemplate[]> => {
    return request.get<ProjectTemplate[]>('/projects/templates', params)
  },

  // 从模板创建项目
  createFromTemplate: (template_id: number, params: CreateProjectParams): Promise<ProjectInfo> => {
    return request.post<ProjectInfo>(`/projects/templates/${template_id}/create`, params)
  },

  // 添加协作者
  addCollaborator: (project_id: number, username: string, role: 'editor' | 'viewer'): Promise<void> => {
    return request.post<void>(`/projects/${project_id}/collaborators`, { username, role })
  },

  // 移除协作者
  removeCollaborator: (project_id: number, user_id: number): Promise<void> => {
    return request.delete<void>(`/projects/${project_id}/collaborators/${user_id}`)
  },

  // 更新协作者角色
  updateCollaborator: (project_id: number, user_id: number, role: 'editor' | 'viewer'): Promise<void> => {
    return request.put<void>(`/projects/${project_id}/collaborators/${user_id}`, { role })
  },

  // 获取项目统计
  getStats: (id: number): Promise<{
    file_count: number
    total_size: number
    last_activity: string
    active_collaborators: number
  }> => {
    return request.get(`/projects/${id}/stats`)
  }
}

export default projectApi