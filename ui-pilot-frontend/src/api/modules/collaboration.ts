import { request } from '../index'

// 协作邀请请求
interface CollaborationInviteRequest {
  projectId: number
  userId?: number
  email?: string
  role: 'owner' | 'editor' | 'viewer'
  permissions?: string
  message?: string
}

// 协作关系响应
interface CollaborationResponse {
  id: number
  project: {
    id: number
    name: string
    description: string
  }
  user: {
    id: number
    username: string
    email: string
  }
  role: string
  permissions?: string
  status: 'pending' | 'accepted' | 'rejected'
  invitedBy?: {
    id: number
    username: string
    email: string
  }
  invitedAt?: string
  acceptedAt?: string
  createTime: string
}

// 协作成员信息
interface CollaboratorInfo {
  id: number
  username: string
  email: string
  role: string
  avatar?: string
  online: boolean
  lastActive?: string
}

// 协作API
export const collaborationApi = {
  // 邀请用户协作
  invite: (data: CollaborationInviteRequest) => {
    return request.post<CollaborationResponse>('/collaboration/invite', data)
  },

  // 接受协作邀请
  accept: (id: number) => {
    return request.post<CollaborationResponse>(`/collaboration/${id}/accept`)
  },

  // 拒绝协作邀请
  reject: (id: number) => {
    return request.post<CollaborationResponse>(`/collaboration/${id}/reject`)
  },

  // 获取项目协作成员
  getProjectCollaborators: (projectId: number) => {
    return request.get<CollaborationResponse[]>(`/collaboration/project/${projectId}`)
  },

  // 获取我的协作项目
  getMyCollaborations: () => {
    return request.get<CollaborationResponse[]>('/collaboration/my')
  },

  // 更新协作角色
  updateRole: (id: number, role: string) => {
    return request.put<CollaborationResponse>(`/collaboration/${id}/role?role=${role}`)
  },

  // 移除协作成员
  removeCollaborator: (id: number) => {
    return request.delete<void>(`/collaboration/${id}`)
  },

  // 检查项目访问权限
  checkProjectAccess: (projectId: number) => {
    return request.get<boolean>(`/collaboration/project/${projectId}/access`)
  },

  // 检查项目编辑权限
  checkEditPermission: (projectId: number) => {
    return request.get<boolean>(`/collaboration/project/${projectId}/edit`)
  },

  // 获取在线协作者
  getOnlineCollaborators: (projectId: number) => {
    return request.get<CollaboratorInfo[]>(`/collaboration/project/${projectId}/online`)
  },

  // 发送协作消息
  sendMessage: (projectId: number, message: string) => {
    return request.post<void>('/collaboration/message', { projectId, message })
  },

  // 获取协作消息
  getMessages: (projectId: number, lastMessageId?: number) => {
    return request.get<any[]>(`/collaboration/messages/${projectId}`, { lastMessageId })
  }
}

export type { CollaborationInviteRequest, CollaborationResponse, CollaboratorInfo }

export default collaborationApi