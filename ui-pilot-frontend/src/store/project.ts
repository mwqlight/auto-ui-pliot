import { defineStore } from 'pinia'
import { ref } from 'vue'
import { projectApi } from '@/api/modules/project'
import type { Project, ProjectCreateRequest, ProjectUpdateRequest } from '@/types'

export const useProjectStore = defineStore('project', () => {
  // 状态
  const projects = ref<Project[]>([])
  const currentProject = ref<Project | null>(null)
  const isLoading = ref(false)
  const error = ref<string>('')
  
  // 分页信息
  const pagination = ref({
    page: 0,
    size: 10,
    total: 0,
    pages: 0
  })

  // 获取用户项目列表
  const getUserProjects = async (page = 0, size = 10, sort = 'createdAt', direction = 'desc') => {
    isLoading.value = true
    error.value = ''
    
    try {
      const response = await projectApi.getUserProjects(page, size, sort, direction)
      projects.value = response.content
      
      pagination.value = {
        page: response.number,
        size: response.size,
        total: response.totalElements,
        pages: response.totalPages
      }
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取项目列表失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 获取公开项目列表
  const getPublicProjects = async (page = 0, size = 10, sort = 'createdAt', direction = 'desc') => {
    isLoading.value = true
    error.value = ''
    
    try {
      const response = await projectApi.getPublicProjects(page, size, sort, direction)
      projects.value = response.content
      
      pagination.value = {
        page: response.number,
        size: response.size,
        total: response.totalElements,
        pages: response.totalPages
      }
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取公开项目列表失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 获取项目详情
  const getProjectById = async (id: number) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const project = await projectApi.getProjectById(id)
      currentProject.value = project
      return project
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取项目详情失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 创建项目
  const createProject = async (request: ProjectCreateRequest) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const project = await projectApi.createProject(request)
      projects.value.unshift(project)
      return project
    } catch (err: any) {
      error.value = err.response?.data?.message || '创建项目失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 更新项目
  const updateProject = async (id: number, request: ProjectUpdateRequest) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const project = await projectApi.updateProject(id, request)
      
      // 更新项目列表中的项目
      const index = projects.value.findIndex(p => p.id === id)
      if (index !== -1) {
        projects.value[index] = project
      }
      
      // 如果当前项目是更新的项目，也更新当前项目
      if (currentProject.value?.id === id) {
        currentProject.value = project
      }
      
      return project
    } catch (err: any) {
      error.value = err.response?.data?.message || '更新项目失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 删除项目
  const deleteProject = async (id: number) => {
    isLoading.value = true
    error.value = ''
    
    try {
      await projectApi.deleteProject(id)
      
      // 从项目列表中移除
      projects.value = projects.value.filter(p => p.id !== id)
      
      // 如果当前项目是删除的项目，清空当前项目
      if (currentProject.value?.id === id) {
        currentProject.value = null
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '删除项目失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 更新项目状态
  const updateProjectStatus = async (id: number, status: string) => {
    isLoading.value = true
    error.value = ''
    
    try {
      await projectApi.updateProjectStatus(id, status)
      
      // 更新项目列表中的项目状态
      const project = projects.value.find(p => p.id === id)
      if (project) {
        project.status = status
      }
      
      // 如果当前项目是更新的项目，也更新当前项目状态
      if (currentProject.value?.id === id) {
        currentProject.value.status = status
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '更新项目状态失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 更新项目构建状态
  const updateProjectBuildStatus = async (id: number, buildStatus: string) => {
    isLoading.value = true
    error.value = ''
    
    try {
      await projectApi.updateProjectBuildStatus(id, buildStatus)
      
      // 更新项目列表中的项目构建状态
      const project = projects.value.find(p => p.id === id)
      if (project) {
        project.buildStatus = buildStatus
      }
      
      // 如果当前项目是更新的项目，也更新当前项目构建状态
      if (currentProject.value?.id === id) {
        currentProject.value.buildStatus = buildStatus
      }
    } catch (err: any) {
      error.value = err.response?.data?.message || '更新项目构建状态失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 复制项目
  const copyProject = async (id: number) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const project = await projectApi.copyProject(id)
      projects.value.unshift(project)
      return project
    } catch (err: any) {
      error.value = err.response?.data?.message || '复制项目失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 导出项目代码
  const exportProjectCode = async (id: number) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const result = await projectApi.exportProjectCode(id)
      return result
    } catch (err: any) {
      error.value = err.response?.data?.message || '导出项目代码失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 搜索项目
  const searchProjects = async (keyword: string, page = 0, size = 10) => {
    isLoading.value = true
    error.value = ''
    
    try {
      const response = await projectApi.searchProjects(keyword, page, size)
      projects.value = response.content
      
      pagination.value = {
        page: response.number,
        size: response.size,
        total: response.totalElements,
        pages: response.totalPages
      }
      
      return response
    } catch (err: any) {
      error.value = err.response?.data?.message || '搜索项目失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 获取项目统计信息
  const getProjectStatistics = async () => {
    isLoading.value = true
    error.value = ''
    
    try {
      const statistics = await projectApi.getStatistics()
      return statistics
    } catch (err: any) {
      error.value = err.response?.data?.message || '获取项目统计信息失败'
      throw err
    } finally {
      isLoading.value = false
    }
  }

  // 清空当前项目
  const clearCurrentProject = () => {
    currentProject.value = null
  }

  // 清空错误信息
  const clearError = () => {
    error.value = ''
  }

  return {
    // 状态
    projects,
    currentProject,
    isLoading,
    error,
    pagination,
    
    // 方法
    getUserProjects,
    getPublicProjects,
    getProjectById,
    createProject,
    updateProject,
    deleteProject,
    updateProjectStatus,
    updateProjectBuildStatus,
    copyProject,
    exportProjectCode,
    searchProjects,
    getProjectStatistics,
    clearCurrentProject,
    clearError
  }
})