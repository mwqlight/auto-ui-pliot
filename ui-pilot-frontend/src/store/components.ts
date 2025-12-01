import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { componentApi, type ComponentInfo, type ComponentDetail, type ComponentSearchParams, type ComponentSearchResponse, type DownloadRecord } from '@/api/modules/component'

// 组件状态管理
export const useComponentsStore = defineStore('components', () => {
  // 组件列表
  const components = ref<ComponentInfo[]>([])
  const currentComponent = ref<ComponentDetail | null>(null)
  const isLoading = ref(false)
  const searchError = ref<string>('')

  // 搜索参数
  const searchParams = ref<ComponentSearchParams>({
    keyword: '',
    category: '',
    framework: '',
    sort_by: 'latest',
    page: 1,
    page_size: 20
  })

  // 搜索结果
  const searchResult = ref<ComponentSearchResponse>({
    items: [],
    total: 0,
    page: 1,
    page_size: 20
  })

  // 下载历史
  const downloadHistory = ref<DownloadRecord[]>([])

  // 收藏列表
  const favorites = ref<ComponentInfo[]>([])

  // 分类列表
  const categories = ref<string[]>([])

  // 热门组件
  const popularComponents = ref<ComponentInfo[]>([])

  // 最新组件
  const latestComponents = ref<ComponentInfo[]>([])

  // 计算属性
  const totalPages = computed(() => {
    return Math.ceil(searchResult.value.total / searchResult.value.page_size)
  })

  const hasNextPage = computed(() => {
    return searchResult.value.page < totalPages.value
  })

  const hasPrevPage = computed(() => {
    return searchResult.value.page > 1
  })

  const favoriteIds = computed(() => {
    return favorites.value.map(comp => comp.id)
  })

  // 搜索组件
  const searchComponents = async (params?: Partial<ComponentSearchParams>) => {
    isLoading.value = true
    searchError.value = ''

    try {
      // 合并搜索参数
      const mergedParams = { ...searchParams.value, ...params }
      searchParams.value = mergedParams

      const result = await componentApi.search(mergedParams)
      searchResult.value = result
      
      return result
    } catch (error: any) {
      searchError.value = error.response?.data?.message || '搜索失败，请稍后重试'
      throw error
    } finally {
      isLoading.value = false
    }
  }

  // 获取组件详情
  const getComponentDetail = async (id: number) => {
    try {
      const detail = await componentApi.getDetail(id)
      currentComponent.value = detail
      return detail
    } catch (error: any) {
      throw new Error(error.response?.data?.message || '获取组件详情失败')
    }
  }

  // 下载组件
  const downloadComponent = async (id: number) => {
    try {
      const result = await componentApi.download(id)
      
      // 添加到下载历史
      const component = components.value.find(comp => comp.id === id) || currentComponent.value
      if (component) {
        const record: DownloadRecord = {
          id: Date.now(),
          component_id: id,
          component_name: component.name,
          downloaded_at: new Date().toISOString()
        }
        downloadHistory.value.unshift(record)
        
        // 保存到本地存储
        saveDownloadHistory()
      }
      
      return result
    } catch (error: any) {
      throw new Error(error.response?.data?.message || '下载失败，请稍后重试')
    }
  }

  // 获取热门组件
  const getPopularComponents = async (limit?: number) => {
    try {
      const components = await componentApi.getPopular(limit)
      popularComponents.value = components
      return components
    } catch (error) {
      console.error('获取热门组件失败:', error)
      throw error
    }
  }

  // 获取最新组件
  const getLatestComponents = async (limit?: number) => {
    try {
      const components = await componentApi.getLatest(limit)
      latestComponents.value = components
      return components
    } catch (error) {
      console.error('获取最新组件失败:', error)
      throw error
    }
  }

  // 获取下载历史
  const getDownloadHistory = async () => {
    try {
      const history = await componentApi.getDownloadHistory()
      downloadHistory.value = history
      
      // 保存到本地存储
      saveDownloadHistory()
      
      return history
    } catch (error) {
      console.error('获取下载历史失败:', error)
      // 从本地存储恢复
      restoreDownloadHistory()
      throw error
    }
  }

  // 评价组件
  const reviewComponent = async (id: number, rating: number, content: string) => {
    try {
      await componentApi.review(id, rating, content)
      
      // 更新组件评分
      if (currentComponent.value && currentComponent.value.id === id) {
        // 这里需要重新获取组件详情以更新评分
        await getComponentDetail(id)
      }
    } catch (error: any) {
      throw new Error(error.response?.data?.message || '评价失败，请稍后重试')
    }
  }

  // 获取分类列表
  const getCategories = async () => {
    try {
      const categoriesList = await componentApi.getCategories()
      categories.value = categoriesList
      return categoriesList
    } catch (error) {
      console.error('获取分类列表失败:', error)
      throw error
    }
  }

  // 添加到收藏
  const addToFavorites = (component: ComponentInfo) => {
    if (!favorites.value.find(comp => comp.id === component.id)) {
      favorites.value.push(component)
      saveFavorites()
    }
  }

  // 从收藏移除
  const removeFromFavorites = (id: number) => {
    favorites.value = favorites.value.filter(comp => comp.id !== id)
    saveFavorites()
  }

  // 切换收藏状态
  const toggleFavorite = (component: ComponentInfo) => {
    if (favoriteIds.value.includes(component.id)) {
      removeFromFavorites(component.id)
    } else {
      addToFavorites(component)
    }
  }

  // 检查是否已收藏
  const isFavorite = (id: number) => {
    return favoriteIds.value.includes(id)
  }

  // 保存下载历史到本地存储
  const saveDownloadHistory = () => {
    try {
      localStorage.setItem('component_download_history', JSON.stringify(downloadHistory.value))
    } catch (error) {
      console.error('保存下载历史失败:', error)
    }
  }

  // 从本地存储恢复下载历史
  const restoreDownloadHistory = () => {
    try {
      const saved = localStorage.getItem('component_download_history')
      if (saved) {
        downloadHistory.value = JSON.parse(saved)
      }
    } catch (error) {
      console.error('恢复下载历史失败:', error)
    }
  }

  // 保存收藏列表到本地存储
  const saveFavorites = () => {
    try {
      localStorage.setItem('component_favorites', JSON.stringify(favorites.value))
    } catch (error) {
      console.error('保存收藏列表失败:', error)
    }
  }

  // 从本地存储恢复收藏列表
  const restoreFavorites = () => {
    try {
      const saved = localStorage.getItem('component_favorites')
      if (saved) {
        favorites.value = JSON.parse(saved)
      }
    } catch (error) {
      console.error('恢复收藏列表失败:', error)
    }
  }

  // 清空搜索
  const clearSearch = () => {
    searchParams.value = {
      keyword: '',
      category: '',
      framework: '',
      sort_by: 'latest',
      page: 1,
      page_size: 20
    }
    searchResult.value = {
      items: [],
      total: 0,
      page: 1,
      page_size: 20
    }
  }

  // 下一页
  const nextPage = async () => {
    if (hasNextPage.value) {
      await searchComponents({ page: searchParams.value.page + 1 })
    }
  }

  // 上一页
  const prevPage = async () => {
    if (hasPrevPage.value) {
      await searchComponents({ page: searchParams.value.page - 1 })
    }
  }

  // 跳转到指定页
  const goToPage = async (page: number) => {
    if (page >= 1 && page <= totalPages.value) {
      await searchComponents({ page })
    }
  }

  // 初始化组件状态
  const initComponents = () => {
    restoreDownloadHistory()
    restoreFavorites()
    
    // 预加载热门和最新组件
    getPopularComponents(10).catch(() => {
      // 忽略错误
    })
    getLatestComponents(10).catch(() => {
      // 忽略错误
    })
    getCategories().catch(() => {
      // 忽略错误
    })
  }

  return {
    // 状态
    components,
    currentComponent,
    isLoading,
    searchError,
    searchParams,
    searchResult,
    downloadHistory,
    favorites,
    categories,
    popularComponents,
    latestComponents,
    
    // 计算属性
    totalPages,
    hasNextPage,
    hasPrevPage,
    favoriteIds,
    
    // 方法
    searchComponents,
    getComponentDetail,
    downloadComponent,
    getPopularComponents,
    getLatestComponents,
    getDownloadHistory,
    reviewComponent,
    getCategories,
    addToFavorites,
    removeFromFavorites,
    toggleFavorite,
    isFavorite,
    clearSearch,
    nextPage,
    prevPage,
    goToPage,
    initComponents
  }
})