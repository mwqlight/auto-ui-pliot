import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

// 应用设置状态管理
export const useSettingsStore = defineStore('settings', () => {
  // 主题设置
  const theme = ref<'light' | 'dark' | 'auto'>('auto')
  const isDark = computed(() => {
    if (theme.value === 'auto') {
      return window.matchMedia('(prefers-color-scheme: dark)').matches
    }
    return theme.value === 'dark'
  })

  // 语言设置
  const language = ref<'zh-CN' | 'en-US'>('zh-CN')

  // 布局设置
  const layout = ref({
    sidebarCollapsed: false,
    sidebarWidth: 240,
    headerHeight: 64,
    footerVisible: false
  })

  // 编辑器设置
  const editor = ref({
    fontSize: 14,
    tabSize: 2,
    lineNumbers: true,
    wordWrap: true,
    minimap: true,
    theme: 'vs-dark'
  })

  // AI设置
  const ai = ref({
    defaultModel: 'gpt-4',
    temperature: 0.7,
    maxTokens: 2000,
    creativity: 0.8,
    autoSave: true,
    previewQuality: 'high' as 'low' | 'medium' | 'high'
  })

  // 代码生成设置
  const codegen = ref({
    defaultFramework: 'vue3' as 'vue3' | 'react' | 'angular',
    includeComments: true,
    formatCode: true,
    exportType: 'component' as 'component' | 'page' | 'project',
    autoExport: false
  })

  // 通知设置
  const notifications = ref({
    enabled: true,
    sound: true,
    desktop: false,
    email: false,
    aiGeneration: true,
    componentUpdates: true,
    systemMaintenance: true
  })

  // 从本地存储恢复设置
  const restoreSettings = () => {
    const saved = localStorage.getItem('app_settings')
    if (saved) {
      try {
        const settings = JSON.parse(saved)
        theme.value = settings.theme || 'auto'
        language.value = settings.language || 'zh-CN'
        layout.value = { ...layout.value, ...settings.layout }
        editor.value = { ...editor.value, ...settings.editor }
        ai.value = { ...ai.value, ...settings.ai }
        codegen.value = { ...codegen.value, ...settings.codegen }
        notifications.value = { ...notifications.value, ...settings.notifications }
      } catch (error) {
        console.error('恢复设置失败:', error)
      }
    }
  }

  // 保存设置到本地存储
  const saveSettings = () => {
    const settings = {
      theme: theme.value,
      language: language.value,
      layout: layout.value,
      editor: editor.value,
      ai: ai.value,
      codegen: codegen.value,
      notifications: notifications.value
    }
    
    try {
      localStorage.setItem('app_settings', JSON.stringify(settings))
    } catch (error) {
      console.error('保存设置失败:', error)
    }
  }

  // 重置设置
  const resetSettings = () => {
    theme.value = 'auto'
    language.value = 'zh-CN'
    layout.value = {
      sidebarCollapsed: false,
      sidebarWidth: 240,
      headerHeight: 64,
      footerVisible: false
    }
    editor.value = {
      fontSize: 14,
      tabSize: 2,
      lineNumbers: true,
      wordWrap: true,
      minimap: true,
      theme: 'vs-dark'
    }
    ai.value = {
      defaultModel: 'gpt-4',
      temperature: 0.7,
      maxTokens: 2000,
      creativity: 0.8,
      autoSave: true,
      previewQuality: 'high'
    }
    codegen.value = {
      defaultFramework: 'vue3',
      includeComments: true,
      formatCode: true,
      exportType: 'component',
      autoExport: false
    }
    notifications.value = {
      enabled: true,
      sound: true,
      desktop: false,
      email: false,
      aiGeneration: true,
      componentUpdates: true,
      systemMaintenance: true
    }
    
    saveSettings()
  }

  // 切换主题
  const toggleTheme = () => {
    if (theme.value === 'light') {
      theme.value = 'dark'
    } else if (theme.value === 'dark') {
      theme.value = 'auto'
    } else {
      theme.value = 'light'
    }
    saveSettings()
  }

  // 切换语言
  const toggleLanguage = () => {
    language.value = language.value === 'zh-CN' ? 'en-US' : 'zh-CN'
    saveSettings()
  }

  // 切换侧边栏
  const toggleSidebar = () => {
    layout.value.sidebarCollapsed = !layout.value.sidebarCollapsed
    saveSettings()
  }

  // 应用主题到DOM
  const applyTheme = () => {
    const html = document.documentElement
    
    if (isDark.value) {
      html.classList.add('dark')
      html.classList.remove('light')
    } else {
      html.classList.add('light')
      html.classList.remove('dark')
    }
  }

  // 监听主题变化
  watch([theme, isDark], applyTheme, { immediate: true })

  // 监听系统主题变化
  if (typeof window !== 'undefined') {
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    mediaQuery.addEventListener('change', applyTheme)
  }

  // 初始化设置
  const initSettings = () => {
    restoreSettings()
    applyTheme()
  }

  return {
    // 状态
    theme,
    language,
    layout,
    editor,
    ai,
    codegen,
    notifications,
    
    // 计算属性
    isDark,
    
    // 方法
    toggleTheme,
    toggleLanguage,
    toggleSidebar,
    saveSettings,
    resetSettings,
    initSettings
  }
})