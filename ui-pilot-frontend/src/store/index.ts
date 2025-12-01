import { createPinia } from 'pinia'
import type { App } from 'vue'

// 创建Pinia实例
const pinia = createPinia()

// 安装Pinia到Vue应用
export function setupStore(app: App) {
  app.use(pinia)
}

export default pinia