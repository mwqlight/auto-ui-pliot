// Store模块统一导出
export * from '../auth'
export * from '../settings'
export * from '../ai'
export * from '../components'

// 默认导出所有store模块
export { useAuthStore } from '../auth'
export { useSettingsStore } from '../settings'
export { useAIStore } from '../ai'
export { useComponentsStore } from '../components'