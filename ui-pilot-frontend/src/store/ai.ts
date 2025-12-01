import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { aiApi, type AIGenerateResponse, type AIGenerationResult, type AIGenerateParams, type ImageRecognitionParams, type AIChatMessage, type AIChatResponse } from '@/api/modules/ai'

// AI生成状态管理
export const useAIStore = defineStore('ai', () => {
  // 生成任务状态
  const generationTasks = ref<Map<string, AIGenerateResponse>>(new Map())
  const currentTaskId = ref<string>('')
  const isGenerating = ref(false)
  const generationProgress = ref(0)
  const generationError = ref<string>('')

  // 生成历史
  const generationHistory = ref<AIGenerateResponse[]>([])
  const selectedHistoryItem = ref<AIGenerateResponse | null>(null)

  // AI聊天
  const chatMessages = ref<AIChatMessage[]>([])
  const isChatting = ref(false)
  const chatContext = ref<'design' | 'code' | 'general'>('design')

  // AI模型设置
  const aiModels = ref({
    text_models: ['gpt-4', 'gpt-3.5-turbo', 'claude-2'],
    image_models: ['dall-e-3', 'midjourney', 'stable-diffusion'],
    code_models: ['codex', 'copilot', 'tabnine']
  })

  // 使用统计
  const usageStats = ref({
    total_generations: 0,
    successful_generations: 0,
    average_generation_time: 0,
    credits_remaining: 100
  })

  // 计算属性
  const currentTask = computed(() => {
    return currentTaskId.value ? generationTasks.value.get(currentTaskId.value) : null
  })

  const completedGenerations = computed(() => {
    return generationHistory.value.filter(task => task.status === 'completed')
  })

  const failedGenerations = computed(() => {
    return generationHistory.value.filter(task => task.status === 'failed')
  })

  const successRate = computed(() => {
    if (usageStats.value.total_generations === 0) return 0
    return (usageStats.value.successful_generations / usageStats.value.total_generations) * 100
  })

  // 文字生成UI
  const generateFromText = async (params: AIGenerateParams) => {
    isGenerating.value = true
    generationProgress.value = 0
    generationError.value = ''

    try {
      const response = await aiApi.generateFromText(params)
      
      // 添加到任务列表
      generationTasks.value.set(response.id, response)
      currentTaskId.value = response.id
      
      // 开始轮询状态
      await pollGenerationStatus(response.id)
      
      return response
    } catch (error: any) {
      generationError.value = error.response?.data?.message || '生成失败，请稍后重试'
      throw error
    } finally {
      isGenerating.value = false
    }
  }

  // 图片转UI
  const generateFromImage = async (params: ImageRecognitionParams, onProgress?: (progress: number) => void) => {
    isGenerating.value = true
    generationProgress.value = 0
    generationError.value = ''

    try {
      const response = await aiApi.generateFromImage(params, (progress) => {
        generationProgress.value = progress
        onProgress?.(progress)
      })
      
      // 添加到任务列表
      generationTasks.value.set(response.id, response)
      currentTaskId.value = response.id
      
      // 开始轮询状态
      await pollGenerationStatus(response.id)
      
      return response
    } catch (error: any) {
      generationError.value = error.response?.data?.message || '图片识别失败，请检查图片格式'
      throw error
    } finally {
      isGenerating.value = false
    }
  }

  // 轮询生成状态
  const pollGenerationStatus = async (taskId: string, maxRetries = 60) => {
    let retries = 0
    
    const poll = async () => {
      try {
        const status = await aiApi.getGenerationStatus(taskId)
        
        // 更新任务状态
        generationTasks.value.set(taskId, status)
        
        if (status.progress !== undefined) {
          generationProgress.value = status.progress
        }
        
        // 检查是否完成
        if (status.status === 'completed') {
          // 添加到历史记录
          generationHistory.value.unshift(status)
          
          // 更新使用统计
          usageStats.value.total_generations++
          usageStats.value.successful_generations++
          
          // 保存到本地存储
          saveGenerationHistory()
          
          return status.result
        } else if (status.status === 'failed') {
          generationError.value = status.error_message || '生成任务失败'
          
          // 更新使用统计
          usageStats.value.total_generations++
          
          // 保存到本地存储
          saveGenerationHistory()
          
          throw new Error(generationError.value)
        } else if (retries < maxRetries) {
          // 继续轮询
          retries++
          setTimeout(poll, 2000) // 2秒后再次轮询
        } else {
          throw new Error('生成任务超时')
        }
      } catch (error) {
        generationError.value = error instanceof Error ? error.message : '轮询状态失败'
        throw error
      }
    }
    
    await poll()
  }

  // 取消生成任务
  const cancelGeneration = async (taskId: string) => {
    try {
      await aiApi.cancelGeneration(taskId)
      
      // 从任务列表中移除
      generationTasks.value.delete(taskId)
      
      if (currentTaskId.value === taskId) {
        currentTaskId.value = ''
      }
      
      isGenerating.value = false
      generationProgress.value = 0
    } catch (error) {
      console.error('取消任务失败:', error)
    }
  }

  // AI聊天
  const sendChatMessage = async (content: string) => {
    const userMessage: AIChatMessage = {
      role: 'user',
      content,
      timestamp: Date.now()
    }
    
    chatMessages.value.push(userMessage)
    isChatting.value = true
    
    try {
      const request = {
        messages: chatMessages.value,
        context: chatContext.value
      }
      
      const response = await aiApi.chat(request)
      
      chatMessages.value.push(response.message)
      
      return response
    } catch (error: any) {
      const errorMessage: AIChatMessage = {
        role: 'assistant',
        content: '抱歉，我暂时无法回答这个问题，请稍后重试。',
        timestamp: Date.now()
      }
      
      chatMessages.value.push(errorMessage)
      throw error
    } finally {
      isChatting.value = false
    }
  }

  // 清除聊天记录
  const clearChat = () => {
    chatMessages.value = []
  }

  // 设置聊天上下文
  const setChatContext = (context: 'design' | 'code' | 'general') => {
    chatContext.value = context
  }

  // 保存生成历史到本地存储
  const saveGenerationHistory = () => {
    try {
      const history = generationHistory.value.slice(0, 50) // 只保存最近50条
      localStorage.setItem('ai_generation_history', JSON.stringify(history))
    } catch (error) {
      console.error('保存生成历史失败:', error)
    }
  }

  // 从本地存储恢复生成历史
  const restoreGenerationHistory = () => {
    try {
      const saved = localStorage.getItem('ai_generation_history')
      if (saved) {
        generationHistory.value = JSON.parse(saved)
      }
    } catch (error) {
      console.error('恢复生成历史失败:', error)
    }
  }

  // 删除生成记录
  const deleteGeneration = async (taskId: string) => {
    try {
      await aiApi.deleteGeneration(taskId)
      
      // 从历史记录中移除
      generationHistory.value = generationHistory.value.filter(task => task.id !== taskId)
      
      // 更新本地存储
      saveGenerationHistory()
    } catch (error) {
      console.error('删除生成记录失败:', error)
    }
  }

  // 获取AI模型列表
  const getModels = async () => {
    try {
      const models = await aiApi.getModels()
      aiModels.value = models
      return models
    } catch (error) {
      console.error('获取AI模型失败:', error)
      throw error
    }
  }

  // 获取使用统计
  const getUsageStats = async () => {
    try {
      const stats = await aiApi.getUsageStats()
      usageStats.value = stats
      return stats
    } catch (error) {
      console.error('获取使用统计失败:', error)
      throw error
    }
  }

  // 初始化AI状态
  const initAI = () => {
    restoreGenerationHistory()
    getModels().catch(() => {
      // 忽略错误，使用默认模型
    })
    getUsageStats().catch(() => {
      // 忽略错误，使用默认统计
    })
  }

  return {
    // 状态
    generationTasks,
    currentTaskId,
    isGenerating,
    generationProgress,
    generationError,
    generationHistory,
    selectedHistoryItem,
    chatMessages,
    isChatting,
    chatContext,
    aiModels,
    usageStats,
    
    // 计算属性
    currentTask,
    completedGenerations,
    failedGenerations,
    successRate,
    
    // 方法
    generateFromText,
    generateFromImage,
    cancelGeneration,
    sendChatMessage,
    clearChat,
    setChatContext,
    deleteGeneration,
    getModels,
    getUsageStats,
    initAI
  }
})