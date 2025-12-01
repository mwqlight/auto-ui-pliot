<template>
  <div class="code-lab">
    <!-- 顶部标题栏 -->
    <div class="header high-tech-card">
      <div class="header-content">
        <h1 class="title">
          <el-icon><Document /></el-icon>
          代码实验室
        </h1>
        <p class="subtitle">多框架代码导出、实时预览和性能分析</p>
      </div>
      
      <div class="header-actions">
        <el-button :icon="Setting" @click="showSettings">设置</el-button>
        <el-button :icon="Help" @click="showHelp">帮助</el-button>
      </div>
    </div>

    <!-- 主工作区 -->
    <div class="main-content">
      <!-- 左侧代码编辑区 -->
      <div class="editor-panel high-tech-card">
        <div class="panel-header">
          <h3>代码编辑器</h3>
          <div class="editor-actions">
            <el-select v-model="currentFramework" placeholder="选择框架" style="width: 120px">
              <el-option label="Vue 3" value="vue3"></el-option>
              <el-option label="React" value="react"></el-option>
              <el-option label="Angular" value="angular"></el-option>
              <el-option label="Svelte" value="svelte"></el-option>
            </el-select>
            
            <el-button-group>
              <el-button :icon="CopyDocument" @click="copyCode">复制</el-button>
              <el-button :icon="Download" @click="downloadCode">下载</el-button>
              <el-button :icon="Refresh" @click="refreshCode">刷新</el-button>
            </el-button-group>
          </div>
        </div>

        <!-- 代码编辑器 -->
        <div class="code-editor">
          <div class="editor-tabs">
            <div 
              v-for="file in codeFiles" 
              :key="file.name"
              class="tab-item"
              :class="{ active: activeFile === file.name }"
              @click="activeFile = file.name">
              {{ file.name }}
              <el-icon 
                v-if="file.name !== 'App.vue'" 
                class="close-tab"
                @click.stop="closeTab(file.name)">
                <Close />
              </el-icon>
            </div>
            <el-button class="add-tab" :icon="Plus" @click="addNewFile"></el-button>
          </div>
          
          <div class="editor-content">
            <textarea
              v-model="currentCode"
              class="code-textarea"
              placeholder="开始编写代码..."
              @input="onCodeChange">
            </textarea>
            
            <div class="editor-status">
              <span class="language">语言: {{ getLanguageName }}</span>
              <span class="line-count">行数: {{ lineCount }}</span>
              <span class="char-count">字符: {{ charCount }}</span>
            </div>
          </div>
        </div>

        <!-- 代码操作 -->
        <div class="code-actions">
          <el-button type="primary" :icon="VideoPlay" @click="runCode">
            运行代码
          </el-button>
          <el-button :icon="Star" @click="optimizeCode">代码优化</el-button>
          <el-button :icon="Search" @click="analyzeCode">性能分析</el-button>
          <el-button :icon="Share" @click="shareCode">分享</el-button>
        </div>
      </div>

      <!-- 右侧预览和分析区 -->
      <div class="preview-panel">
        <!-- 实时预览 -->
        <div class="preview-section high-tech-card">
          <div class="panel-header">
            <h3>实时预览</h3>
            <div class="preview-actions">
              <el-select v-model="previewDevice" size="small" style="width: 100px">
                <el-option label="桌面" value="desktop"></el-option>
                <el-option label="平板" value="tablet"></el-option>
                <el-option label="手机" value="mobile"></el-option>
              </el-select>
              <el-button :icon="FullScreen" size="small" @click="fullscreenPreview">全屏</el-button>
            </div>
          </div>
          
          <div class="preview-content">
            <div 
              class="preview-frame"
              :style="{ width: previewWidth, height: previewHeight }">
              
              <div v-if="!hasPreview" class="empty-preview">
                <el-icon :size="48" color="#666"><Monitor /></el-icon>
                <p>暂无预览内容</p>
                <p class="empty-hint">编写代码后点击"运行代码"查看效果</p>
              </div>
              
              <iframe 
                v-else
                ref="previewIframe"
                :srcdoc="previewHtml"
                class="preview-iframe"
                frameborder="0">
              </iframe>
            </div>
          </div>
        </div>

        <!-- 性能分析 -->
        <div class="analysis-section high-tech-card">
          <div class="panel-header">
            <h3>性能分析</h3>
            <el-button :icon="Refresh" size="small" @click="refreshAnalysis">刷新</el-button>
          </div>
          
          <div class="analysis-content">
            <div v-if="!analysisResult" class="empty-analysis">
              <el-icon :size="32" color="#666"><DataAnalysis /></el-icon>
              <p>点击"性能分析"查看代码性能指标</p>
            </div>
            
            <div v-else class="analysis-metrics">
              <div class="metric-grid">
                <div class="metric-item">
                  <div class="metric-value" :class="{ good: analysisResult.bundleSize < 100 }">
                    {{ analysisResult.bundleSize }} KB
                  </div>
                  <div class="metric-label">打包大小</div>
                </div>
                
                <div class="metric-item">
                  <div class="metric-value" :class="{ good: analysisResult.loadTime < 1000 }">
                    {{ analysisResult.loadTime }} ms
                  </div>
                  <div class="metric-label">加载时间</div>
                </div>
                
                <div class="metric-item">
                  <div class="metric-value" :class="{ good: analysisResult.performance > 80 }">
                    {{ analysisResult.performance }}%
                  </div>
                  <div class="metric-label">性能评分</div>
                </div>
                
                <div class="metric-item">
                  <div class="metric-value" :class="{ good: analysisResult.accessibility > 90 }">
                    {{ analysisResult.accessibility }}%
                  </div>
                  <div class="metric-label">可访问性</div>
                </div>
              </div>
              
              <div class="analysis-details">
                <el-tabs v-model="activeAnalysisTab">
                  <el-tab-pane label="优化建议" name="suggestions">
                    <div class="suggestions-list">
                      <div 
                        v-for="suggestion in analysisResult.suggestions" 
                        :key="suggestion.id"
                        class="suggestion-item">
                        <el-icon :color="suggestion.type === 'warning' ? '#e6a23c' : '#f56c6c'">
                          <component :is="suggestion.type === 'warning' ? 'Warning' : 'CircleClose'" />
                        </el-icon>
                        <span class="suggestion-text">{{ suggestion.text }}</span>
                      </div>
                    </div>
                  </el-tab-pane>
                  
                  <el-tab-pane label="依赖分析" name="dependencies">
                    <div class="dependencies-list">
                      <div 
                        v-for="dep in analysisResult.dependencies" 
                        :key="dep.name"
                        class="dependency-item">
                        <span class="dep-name">{{ dep.name }}</span>
                        <span class="dep-version">{{ dep.version }}</span>
                        <span class="dep-size" :class="{ large: dep.size > 50 }">
                          {{ dep.size }} KB
                        </span>
                      </div>
                    </div>
                  </el-tab-pane>
                </el-tabs>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部输出控制台 -->
    <div class="console-panel high-tech-card">
      <div class="console-header">
        <h3>控制台输出</h3>
        <div class="console-actions">
          <el-button size="small" :icon="Delete" @click="clearConsole">清空</el-button>
          <el-button size="small" :icon="CopyDocument" @click="copyConsole">复制</el-button>
        </div>
      </div>
      
      <div class="console-content">
        <pre class="console-output">{{ consoleOutput }}</pre>
      </div>
    </div>

    <!-- 代码模板模态框 -->
    <el-dialog v-model="showTemplates" title="代码模板" width="600px">
      <div class="templates-grid">
        <div 
          v-for="template in codeTemplates" 
          :key="template.id"
          class="template-card"
          @click="applyTemplate(template)">
          
          <div class="template-icon">
            <el-icon :size="24">
              <component :is="template.icon" />
            </el-icon>
          </div>
          
          <div class="template-info">
            <h4>{{ template.name }}</h4>
            <p>{{ template.description }}</p>
          </div>
          
          <div class="template-framework">
            <el-tag size="small">{{ template.framework }}</el-tag>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Document, Setting, Help, CopyDocument, Download, Refresh,
  Plus, Close, VideoPlay, Star, Search, Share, FullScreen,
  Monitor, DataAnalysis, Warning, CircleClose, Delete
} from '@element-plus/icons-vue'

// 框架选择
const currentFramework = ref('vue3')

// 代码文件管理
const codeFiles = ref([
  { name: 'App.vue', code: '<template>\n  <div class="app">\n    <h1>欢迎使用代码实验室</h1>\n    <p>开始编写您的代码吧！</p>\n  </div>\n</template>\n\n<script setup>\n// 在这里编写您的逻辑\n</script>\n\n<style scoped>\n.app {\n  padding: 20px;\n  text-align: center;\n}\n</style>' }
])
const activeFile = ref('App.vue')

// 代码编辑
const currentCode = computed({
  get: () => {
    const file = codeFiles.value.find(f => f.name === activeFile.value)
    return file?.code || ''
  },
  set: (value) => {
    const file = codeFiles.value.find(f => f.name === activeFile.value)
    if (file) {
      file.code = value
    }
  }
})

// 预览相关
const previewDevice = ref('desktop')
const previewIframe = ref()
const hasPreview = ref(false)
const previewHtml = ref('')

// 性能分析
const analysisResult = ref<any>(null)
const activeAnalysisTab = ref('suggestions')

// 控制台输出
const consoleOutput = ref('控制台就绪...\n')

// 模板模态框
const showTemplates = ref(false)

// 计算属性
const getLanguageName = computed(() => {
  const ext = activeFile.value.split('.').pop()
  switch (ext) {
    case 'vue': return 'Vue'
    case 'js': return 'JavaScript'
    case 'ts': return 'TypeScript'
    case 'jsx': return 'JSX'
    case 'tsx': return 'TSX'
    case 'html': return 'HTML'
    case 'css': return 'CSS'
    default: return 'Text'
  }
})

const lineCount = computed(() => {
  return currentCode.value.split('\n').length
})

const charCount = computed(() => {
  return currentCode.value.length
})

const previewWidth = computed(() => {
  switch (previewDevice.value) {
    case 'mobile': return '375px'
    case 'tablet': return '768px'
    default: return '100%'
  }
})

const previewHeight = computed(() => {
  switch (previewDevice.value) {
    case 'mobile': return '667px'
    case 'tablet': return '1024px'
    default: return '400px'
  }
})

// 代码模板
const codeTemplates = ref([
  {
    id: 1,
    name: 'Vue 3 计数器',
    description: '简单的计数器组件',
    framework: 'Vue 3',
    icon: 'Plus',
    code: `
<template>
  <div class="counter">
    <h2>计数器: {{ count }}</h2>
    <button @click="increment">+1</button>
    <button @click="decrement">-1</button>
    <button @click="reset">重置</button>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const count = ref(0)

const increment = () => {
  count.value++
}

const decrement = () => {
  count.value--
}

const reset = () => {
  count.value = 0
}
</script>

<style scoped>
.counter {
  text-align: center;
  padding: 20px;
}

button {
  margin: 0 5px;
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  background: #409eff;
  color: white;
  cursor: pointer;
}

button:hover {
  background: #66b1ff;
}
</style>`
  },
  {
    id: 2,
    name: '待办事项列表',
    description: '简单的待办事项应用',
    framework: 'Vue 3',
    icon: 'List',
    code: `
<template>
  <div class="todo-app">
    <h2>待办事项</h2>
    <div class="input-section">
      <input v-model="newTodo" @keyup.enter="addTodo" placeholder="添加新任务...">
      <button @click="addTodo">添加</button>
    </div>
    <ul class="todo-list">
      <li v-for="todo in todos" :key="todo.id" :class="{ completed: todo.completed }">
        <input type="checkbox" v-model="todo.completed">
        <span>{{ todo.text }}</span>
        <button @click="removeTodo(todo.id)">删除</button>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const newTodo = ref('')
const todos = ref([])

const addTodo = () => {
  if (newTodo.value.trim()) {
    todos.value.push({
      id: Date.now(),
      text: newTodo.value.trim(),
      completed: false
    })
    newTodo.value = ''
  }
}

const removeTodo = (id) => {
  todos.value = todos.value.filter(todo => todo.id !== id)
}
</script>

<style scoped>
.todo-app {
  max-width: 400px;
  margin: 0 auto;
  padding: 20px;
}

.input-section {
  display: flex;
  margin-bottom: 20px;
}

input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 5px;
}

button {
  margin-left: 10px;
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  background: #409eff;
  color: white;
  cursor: pointer;
}

todo-list {
  list-style: none;
  padding: 0;
}

todo-list li {
  display: flex;
  align-items: center;
  padding: 10px;
  border-bottom: 1px solid #eee;
}

todo-list li.completed span {
  text-decoration: line-through;
  color: #999;
}
</style>`
  }
])

// 方法
const onCodeChange = () => {
  // 代码变化时的处理
  consoleOutput.value += `代码已修改: ${new Date().toLocaleTimeString()}\n`
}

const copyCode = async () => {
  try {
    await navigator.clipboard.writeText(currentCode.value)
    ElMessage.success('代码已复制到剪贴板')
  } catch (err) {
    ElMessage.error('复制失败')
  }
}

const downloadCode = () => {
  const blob = new Blob([currentCode.value], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = activeFile.value
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('代码文件已下载')
}

const refreshCode = () => {
  ElMessage.info('代码已刷新')
}

const runCode = () => {
  // 生成预览HTML
  const html = `
    <!DOCTYPE html>
    <html>
    <head>
      <title>代码预览</title>
      <style>
        body { margin: 0; padding: 20px; font-family: Arial, sans-serif; }
      </style>
    </head>
    <body>
      <div id="app"></div>
      <script type="module">
        // 这里可以添加代码执行逻辑
        console.log('代码实验室预览模式');
      </script>
    </body>
    </html>
  `
  
  previewHtml.value = html
  hasPreview.value = true
  consoleOutput.value += `代码执行完成: ${new Date().toLocaleTimeString()}\n`
  ElMessage.success('代码运行成功')
}

const optimizeCode = () => {
  ElMessage.info('代码优化功能开发中...')
}

const analyzeCode = () => {
  // 模拟性能分析
  analysisResult.value = {
    bundleSize: 156,
    loadTime: 1200,
    performance: 75,
    accessibility: 92,
    suggestions: [
      { id: 1, type: 'warning', text: '建议压缩图片资源' },
      { id: 2, type: 'error', text: '存在未使用的CSS规则' },
      { id: 3, type: 'warning', text: '可以考虑使用懒加载' }
    ],
    dependencies: [
      { name: 'vue', version: '3.3.4', size: 34.2 },
      { name: 'element-plus', version: '2.3.8', size: 89.5 },
      { name: 'axios', version: '1.5.0', size: 12.3 }
    ]
  }
  
  ElMessage.success('性能分析完成')
}

const shareCode = () => {
  ElMessage.info('代码分享功能开发中...')
}

const fullscreenPreview = () => {
  ElMessage.info('全屏预览')
}

const refreshAnalysis = () => {
  ElMessage.info('刷新分析数据')
}

const clearConsole = () => {
  consoleOutput.value = '控制台已清空\n'
}

const copyConsole = async () => {
  try {
    await navigator.clipboard.writeText(consoleOutput.value)
    ElMessage.success('控制台输出已复制')
  } catch (err) {
    ElMessage.error('复制失败')
  }
}

const addNewFile = () => {
  const fileName = `NewFile${codeFiles.value.length}.vue`
  codeFiles.value.push({
    name: fileName,
    code: '// 新文件内容\n'
  })
  activeFile.value = fileName
  ElMessage.success(`已创建新文件: ${fileName}`)
}

const closeTab = (fileName: string) => {
  if (codeFiles.value.length > 1) {
    const index = codeFiles.value.findIndex(f => f.name === fileName)
    codeFiles.value.splice(index, 1)
    if (activeFile.value === fileName) {
      activeFile.value = codeFiles.value[0].name
    }
    ElMessage.success(`已关闭文件: ${fileName}`)
  } else {
    ElMessage.warning('至少保留一个文件')
  }
}

const applyTemplate = (template: any) => {
  const file = codeFiles.value.find(f => f.name === activeFile.value)
  if (file) {
    file.code = template.code
    showTemplates.value = false
    ElMessage.success(`已应用模板: ${template.name}`)
  }
}

const showSettings = () => {
  ElMessage.info('打开设置面板')
}

const showHelp = () => {
  ElMessage.info('打开帮助文档')
}

// 监听框架变化
watch(currentFramework, (newFramework) => {
  ElMessage.info(`切换到 ${newFramework.toUpperCase()} 框架`)
})
</script>

<style lang="scss" scoped>
.code-lab {
  min-height: 100vh;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 100%);
  padding: $spacing-xl;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-lg;
  margin-bottom: $spacing-xl;
  
  .header-content {
    .title {
      color: $text-primary;
      font-size: $font-size-xxl;
      margin: 0 0 $spacing-sm 0;
      display: flex;
      align-items: center;
      gap: $spacing-sm;
    }
    
    .subtitle {
      color: $text-secondary;
      margin: 0;
    }
  }
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: $spacing-xl;
  height: calc(100vh - 280px);
}

.editor-panel {
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-lg;
  border-bottom: 1px solid $border-light;
  
  h3 {
    color: $text-primary;
    margin: 0;
  }
  
  .editor-actions {
    display: flex;
    align-items: center;
    gap: $spacing-md;
  }
}

.code-editor {
  flex: 1;
  display: flex;
  flex-direction: column;
  
  .editor-tabs {
    display: flex;
    align-items: center;
    background: rgba(255, 255, 255, 0.05);
    border-bottom: 1px solid $border-light;
    
    .tab-item {
      display: flex;
      align-items: center;
      padding: $spacing-sm $spacing-md;
      border-right: 1px solid $border-light;
      cursor: pointer;
      color: $text-secondary;
      transition: all 0.3s ease;
      
      &.active {
        background: rgba($neon-blue, 0.1);
        color: $neon-blue;
      }
      
      .close-tab {
        margin-left: $spacing-sm;
        opacity: 0.5;
        
        &:hover {
          opacity: 1;
        }
      }
    }
    
    .add-tab {
      margin: 0 $spacing-sm;
      padding: $spacing-xs;
    }
  }
  
  .editor-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    
    .code-textarea {
      flex: 1;
      background: #1e1e1e;
      color: #d4d4d4;
      border: none;
      padding: $spacing-md;
      font-family: 'Courier New', monospace;
      font-size: $font-size-sm;
      resize: none;
      outline: none;
      
      &::placeholder {
        color: #666;
      }
    }
    
    .editor-status {
      display: flex;
      justify-content: space-between;
      padding: $spacing-sm $spacing-md;
      background: rgba(255, 255, 255, 0.05);
      color: $text-tertiary;
      font-size: $font-size-xs;
    }
  }
}

.code-actions {
  display: flex;
  gap: $spacing-md;
  padding: $spacing-lg;
  border-top: 1px solid $border-light;
}

.preview-panel {
  display: flex;
  flex-direction: column;
  gap: $spacing-lg;
}

.preview-section,
.analysis-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.preview-content,
.analysis-content {
  flex: 1;
  padding: $spacing-lg;
}

.preview-frame {
  border: 1px solid $border-light;
  border-radius: $border-radius-md;
  overflow: hidden;
  background: white;
  
  .empty-preview {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: $text-tertiary;
    
    .empty-hint {
      font-size: $font-size-sm;
      margin-top: $spacing-sm;
    }
  }
  
  .preview-iframe {
    width: 100%;
    height: 100%;
    border: none;
  }
}

.empty-analysis {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: $text-tertiary;
}

.analysis-metrics {
  .metric-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
  }
  
  .metric-item {
    text-align: center;
    padding: $spacing-md;
    background: rgba(255, 255, 255, 0.05);
    border-radius: $border-radius-md;
    
    .metric-value {
      font-size: $font-size-xl;
      font-weight: bold;
      color: $text-primary;
      
      &.good {
        color: $success-color;
      }
    }
    
    .metric-label {
      color: $text-tertiary;
      font-size: $font-size-xs;
      margin-top: $spacing-xs;
    }
  }
}

.suggestions-list {
  .suggestion-item {
    display: flex;
    align-items: center;
    padding: $spacing-sm 0;
    
    .suggestion-text {
      margin-left: $spacing-sm;
      color: $text-secondary;
      font-size: $font-size-sm;
    }
  }
}

.dependencies-list {
  .dependency-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-sm $spacing-md;
    margin-bottom: $spacing-sm;
    background: rgba(255, 255, 255, 0.05);
    border-radius: $border-radius-md;
    
    .dep-name {
      color: $text-primary;
      font-weight: 500;
    }
    
    .dep-version {
      color: $text-tertiary;
      font-size: $font-size-xs;
    }
    
    .dep-size {
      color: $text-secondary;
      font-size: $font-size-xs;
      
      &.large {
        color: $warning-color;
      }
    }
  }
}

.console-panel {
  margin-top: $spacing-xl;
  
  .console-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: $spacing-md $spacing-lg;
    border-bottom: 1px solid $border-light;
  }
  
  .console-content {
    padding: $spacing-lg;
    background: #1e1e1e;
    border-radius: 0 0 $border-radius-lg $border-radius-lg;
    
    .console-output {
      margin: 0;
      color: #00ff00;
      font-family: 'Courier New', monospace;
      font-size: $font-size-sm;
      line-height: 1.4;
      max-height: 150px;
      overflow-y: auto;
    }
  }
}

.templates-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: $spacing-md;
}

.template-card {
  display: flex;
  flex-direction: column;
  padding: $spacing-md;
  border: 1px solid $border-light;
  border-radius: $border-radius-md;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: $neon-blue;
    transform: translateY(-2px);
  }
  
  .template-icon {
    margin-bottom: $spacing-sm;
  }
  
  .template-info {
    flex: 1;
    
    h4 {
      color: $text-primary;
      margin: 0 0 $spacing-xs 0;
    }
    
    p {
      color: $text-tertiary;
      font-size: $font-size-sm;
      margin: 0;
    }
  }
  
  .template-framework {
    margin-top: $spacing-sm;
  }
}

@media (max-width: 1200px) {
  .main-content {
    grid-template-columns: 1fr;
    height: auto;
  }
  
  .templates-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .code-lab {
    padding: $spacing-md;
  }
  
  .header {
    flex-direction: column;
    gap: $spacing-md;
    text-align: center;
  }
  
  .metric-grid {
    grid-template-columns: 1fr !important;
  }
}
</style>