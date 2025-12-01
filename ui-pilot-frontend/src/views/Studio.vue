<template>
  <div class="studio">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button class="tool-btn" @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div class="project-info">
          <h3 class="project-name">{{ currentProject?.name || '未命名项目' }}</h3>
          <span class="project-status">已保存</span>
        </div>
      </div>
      
      <div class="toolbar-center">
        <el-button-group>
          <el-button class="tool-btn" :type="viewMode === 'desktop' ? 'primary' : ''" @click="setViewMode('desktop')">
            <el-icon><Monitor /></el-icon>
            桌面
          </el-button>
          <el-button class="tool-btn" :type="viewMode === 'tablet' ? 'primary' : ''" @click="setViewMode('tablet')">
            <el-icon><Ipad /></el-icon>
            平板
          </el-button>
          <el-button class="tool-btn" :type="viewMode === 'mobile' ? 'primary' : ''" @click="setViewMode('mobile')">
            <el-icon><Iphone /></el-icon>
            手机
          </el-button>
        </el-button-group>
        
        <div class="zoom-controls">
          <el-button class="tool-btn" @click="zoomOut">
            <el-icon><Minus /></el-icon>
          </el-button>
          <span class="zoom-level">{{ Math.round(zoom * 100) }}%</span>
          <el-button class="tool-btn" @click="zoomIn">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
      </div>
      
      <div class="toolbar-right">
        <el-button class="tool-btn" @click="handleSave">
          <el-icon><DocumentAdd /></el-icon>
          保存
        </el-button>
        <el-button class="tool-btn" @click="handlePreview">
          <el-icon><View /></el-icon>
          预览
        </el-button>
        <el-button class="tool-btn primary" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出代码
        </el-button>
        <el-button class="tool-btn" @click="toggleCollaboration">
          <el-icon><User /></el-icon>
          协作
        </el-button>
      </div>
    </div>
    
    <!-- 主工作区 -->
    <div class="workspace">
      <!-- 左侧组件面板 -->
      <div class="component-panel">
        <div class="panel-header">
          <h3>组件库</h3>
          <el-input
            v-model="componentSearch"
            placeholder="搜索组件..."
            prefix-icon="Search"
            size="small">
          </el-input>
        </div>
        
        <div class="component-categories">
          <el-tabs v-model="activeCategory" class="category-tabs">
            <el-tab-pane v-for="category in categories" :key="category.id" :label="category.name">
              <div class="component-list">
                <div 
                  v-for="component in getComponentsByCategory(category.id)" 
                  :key="component.id"
                  class="component-item"
                  draggable="true"
                  @dragstart="handleDragStart($event, component)">
                  <div class="component-icon">
                    <component :is="component.icon" />
                  </div>
                  <span class="component-name">{{ component.name }}</span>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      
      <!-- 中央画布 -->
      <div class="canvas-area">
        <div class="canvas-container" :style="getCanvasStyle">
          <div class="canvas-grid"></div>
          <div 
            id="design-canvas" 
            class="design-canvas"
            @drop="handleDrop"
            @dragover="handleDragOver">
            <!-- 动态生成的组件将在这里渲染 -->
            <div 
              v-for="element in canvasElements" 
              :key="element.id"
              class="canvas-element"
              :style="getElementStyle(element)"
              @mousedown="selectElement(element)">
              <component-preview :element="element" />
            </div>
          </div>
        </div>
        
        <!-- 画布控制栏 -->
        <div class="canvas-controls">
          <div class="controls-left">
            <span>画布大小: {{ getCanvasSize }}</span>
          </div>
          <div class="controls-right">
            <el-button size="small" @click="showGrid = !showGrid">
              {{ showGrid ? '隐藏网格' : '显示网格' }}
            </el-button>
            <el-button size="small" @click="snapToGrid = !snapToGrid">
              {{ snapToGrid ? '关闭吸附' : '开启吸附' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 右侧属性面板 -->
      <div class="property-panel">
        <div class="panel-header">
          <h3>属性配置</h3>
        </div>
        
        <div v-if="selectedElement" class="property-content">
          <!-- 基本属性 -->
          <div class="property-section">
            <h4>基本属性</h4>
            <el-form label-width="80px">
              <el-form-item label="位置X">
                <el-input-number 
                  v-model="selectedElement.x" 
                  :min="0" 
                  :max="canvasWidth" />
              </el-form-item>
              <el-form-item label="位置Y">
                <el-input-number 
                  v-model="selectedElement.y" 
                  :min="0" 
                  :max="canvasHeight" />
              </el-form-item>
              <el-form-item label="宽度">
                <el-input-number 
                  v-model="selectedElement.width" 
                  :min="1" />
              </el-form-item>
              <el-form-item label="高度">
                <el-input-number 
                  v-model="selectedElement.height" 
                  :min="1" />
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 样式属性 -->
          <div class="property-section">
            <h4>样式</h4>
            <el-form label-width="80px">
              <el-form-item label="背景色">
                <el-color-picker v-model="selectedElement.style.backgroundColor" />
              </el-form-item>
              <el-form-item label="文字颜色">
                <el-color-picker v-model="selectedElement.style.color" />
              </el-form-item>
              <el-form-item label="字体大小">
                <el-input-number v-model="selectedElement.style.fontSize" :min="8" />
              </el-form-item>
              <el-form-item label="边框">
                <el-input v-model="selectedElement.style.border" placeholder="1px solid #ccc" />
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 交互属性 -->
          <div class="property-section">
            <h4>交互</h4>
            <el-form label-width="80px">
              <el-form-item label="点击事件">
                <el-select v-model="selectedElement.events.click" placeholder="选择事件">
                  <el-option label="无" value=""></el-option>
                  <el-option label="跳转链接" value="navigate"></el-option>
                  <el-option label="显示弹窗" value="modal"></el-option>
                  <el-option label="提交表单" value="submit"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
          </div>
        </div>
        
        <div v-else class="no-selection">
          <p>请选择画布上的元素进行配置</p>
        </div>
      </div>
    </div>
    
    <!-- 底部状态栏 -->
    <div class="status-bar">
      <div class="status-left">
        <span>缩放: {{ Math.round(zoom * 100) }}%</span>
        <span>选中: {{ selectedElement ? selectedElement.name : '无' }}</span>
      </div>
      <div class="status-center">
        <span>坐标: ({{ mouseX }}, {{ mouseY }})</span>
      </div>
      <div class="status-right">
        <span>协作用户: {{ collaborators.length }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft, Monitor, Ipad, Iphone,
  Minus, Plus, DocumentAdd, View,
  Download, User, Search
} from '@element-plus/icons-vue'

const router = useRouter()

// 画布状态
const viewMode = ref<'desktop' | 'tablet' | 'mobile'>('desktop')
const zoom = ref(1)
const showGrid = ref(true)
const snapToGrid = ref(true)
const mouseX = ref(0)
const mouseY = ref(0)

// 画布尺寸
const canvasSizes = {
  desktop: { width: 1200, height: 800 },
  tablet: { width: 768, height: 1024 },
  mobile: { width: 375, height: 667 }
}

// 组件数据
const componentSearch = ref('')
const activeCategory = ref('basic')
const categories = ref([
  { id: 'basic', name: '基础' },
  { id: 'layout', name: '布局' },
  { id: 'form', name: '表单' },
  { id: 'data', name: '数据' },
  { id: 'navigation', name: '导航' }
])

const components = ref([
  { id: 'button', name: '按钮', category: 'basic', icon: 'el-icon-star' },
  { id: 'input', name: '输入框', category: 'form', icon: 'el-icon-edit' },
  { id: 'card', name: '卡片', category: 'layout', icon: 'el-icon-document' },
  { id: 'table', name: '表格', category: 'data', icon: 'el-icon-grid' },
  { id: 'menu', name: '菜单', category: 'navigation', icon: 'el-icon-menu' }
])

// 画布元素
const canvasElements = ref<any[]>([])
const selectedElement = ref<any>(null)

// 项目数据
const currentProject = ref({
  id: 1,
  name: '我的设计项目',
  description: '这是一个示例项目'
})

// 协作用户
const collaborators = ref([])

// 计算属性
const canvasSize = computed(() => canvasSizes[viewMode.value])
const canvasWidth = computed(() => canvasSize.value.width)
const canvasHeight = computed(() => canvasSize.value.height)

const getCanvasStyle = computed(() => ({
  width: `${canvasWidth.value}px`,
  height: `${canvasHeight.value}px`,
  transform: `scale(${zoom.value})`
}))

const getCanvasSize = computed(() => {
  const { width, height } = canvasSize.value
  return `${width} × ${height}`
})

// 方法
const getComponentsByCategory = (categoryId: string) => {
  return components.value.filter(comp => 
    comp.category === categoryId && 
    comp.name.toLowerCase().includes(componentSearch.value.toLowerCase())
  )
}

const handleDragStart = (event: DragEvent, component: any) => {
  event.dataTransfer?.setData('component', JSON.stringify(component))
}

const handleDragOver = (event: DragEvent) => {
  event.preventDefault()
}

const handleDrop = (event: DragEvent) => {
  event.preventDefault()
  const componentData = event.dataTransfer?.getData('component')
  if (componentData) {
    const component = JSON.parse(componentData)
    addElementToCanvas(component, event.offsetX, event.offsetY)
  }
}

const addElementToCanvas = (component: any, x: number, y: number) => {
  const element = {
    id: Date.now(),
    name: component.name,
    type: component.id,
    x: snapToGrid.value ? Math.round(x / 10) * 10 : x,
    y: snapToGrid.value ? Math.round(y / 10) * 10 : y,
    width: 100,
    height: 40,
    style: {
      backgroundColor: '#409EFF',
      color: '#ffffff',
      fontSize: 14,
      border: 'none'
    },
    events: {
      click: ''
    }
  }
  
  canvasElements.value.push(element)
  selectElement(element)
}

const selectElement = (element: any) => {
  selectedElement.value = element
}

const getElementStyle = (element: any) => ({
  left: `${element.x}px`,
  top: `${element.y}px`,
  width: `${element.width}px`,
  height: `${element.height}px`,
  ...element.style
})

const setViewMode = (mode: 'desktop' | 'tablet' | 'mobile') => {
  viewMode.value = mode
}

const zoomIn = () => {
  if (zoom.value < 2) {
    zoom.value += 0.1
  }
}

const zoomOut = () => {
  if (zoom.value > 0.5) {
    zoom.value -= 0.1
  }
}

const handleBack = () => {
  router.push('/')
}

const handleSave = () => {
  ElMessage.success('保存成功')
}

const handlePreview = () => {
  ElMessage.info('预览功能开发中')
}

const handleExport = () => {
  router.push('/code-lab')
}

const toggleCollaboration = () => {
  ElMessage.info('协作功能开发中')
}

onMounted(() => {
  // 初始化画布事件监听
  const canvas = document.getElementById('design-canvas')
  if (canvas) {
    canvas.addEventListener('mousemove', (event) => {
      mouseX.value = event.offsetX
      mouseY.value = event.offsetY
    })
  }
})
</script>

<style lang="scss" scoped>
.studio {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: $primary-bg;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-md $spacing-lg;
  background: rgba(26, 27, 59, 0.8);
  border-bottom: 1px solid $border-light;
  backdrop-filter: blur(10px);
  
  .toolbar-left, .toolbar-right {
    display: flex;
    align-items: center;
    gap: $spacing-md;
  }
  
  .toolbar-center {
    display: flex;
    align-items: center;
    gap: $spacing-lg;
  }
  
  .project-info {
    .project-name {
      color: $text-primary;
      margin: 0;
      font-size: $font-size-lg;
    }
    
    .project-status {
      color: $neon-green;
      font-size: $font-size-sm;
    }
  }
  
  .zoom-controls {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    
    .zoom-level {
      color: $text-secondary;
      min-width: 60px;
      text-align: center;
    }
  }
  
  .tool-btn {
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid $border-light;
    color: $text-secondary;
    
    &:hover {
      background: rgba(255, 255, 255, 0.1);
      border-color: $neon-blue;
      color: $neon-blue;
    }
    
    &.primary {
      background: $gradient-primary;
      border: none;
      color: white;
      
      &:hover {
        box-shadow: $shadow-glow-blue;
      }
    }
  }
}

.workspace {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.component-panel {
  width: 280px;
  background: rgba(26, 27, 59, 0.8);
  border-right: 1px solid $border-light;
  display: flex;
  flex-direction: column;
  
  .panel-header {
    padding: $spacing-md;
    border-bottom: 1px solid $border-light;
    
    h3 {
      color: $text-primary;
      margin-bottom: $spacing-md;
    }
    
    :deep(.el-input) {
      .el-input__wrapper {
        background: rgba(255, 255, 255, 0.05);
        border: 1px solid $border-light;
        
        &:hover {
          border-color: $neon-blue;
        }
      }
    }
  }
  
  .component-categories {
    flex: 1;
    overflow: hidden;
    
    :deep(.category-tabs) {
      height: 100%;
      display: flex;
      flex-direction: column;
      
      .el-tabs__header {
        margin: 0;
        
        .el-tabs__nav-wrap::after {
          background-color: $border-light;
        }
        
        .el-tabs__item {
          color: $text-secondary;
          
          &.is-active {
            color: $neon-blue;
          }
        }
      }
      
      .el-tabs__content {
        flex: 1;
        overflow: auto;
      }
    }
    
    .component-list {
      padding: $spacing-md;
      
      .component-item {
        display: flex;
        align-items: center;
        padding: $spacing-sm;
        margin-bottom: $spacing-xs;
        border-radius: $border-radius;
        cursor: grab;
        transition: all $transition-fast;
        
        &:hover {
          background: rgba(0, 229, 255, 0.1);
          border: 1px solid $neon-blue;
        }
        
        .component-icon {
          width: 24px;
          height: 24px;
          margin-right: $spacing-sm;
          display: flex;
          align-items: center;
          justify-content: center;
          
          .el-icon {
            color: $neon-blue;
          }
        }
        
        .component-name {
          color: $text-secondary;
          font-size: $font-size-sm;
        }
      }
    }
  }
}

.canvas-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: 
    radial-gradient(circle at 20% 80%, rgba(0, 229, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(212, 0, 255, 0.1) 0%, transparent 50%);
  
  .canvas-container {
    position: relative;
    background: white;
    border-radius: $border-radius;
    box-shadow: $shadow-card;
    overflow: hidden;
    
    .canvas-grid {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background-image: 
        linear-gradient(rgba(0, 0, 0, 0.1) 1px, transparent 1px),
        linear-gradient(90deg, rgba(0, 0, 0, 0.1) 1px, transparent 1px);
      background-size: 10px 10px;
      pointer-events: none;
    }
    
    .design-canvas {
      width: 100%;
      height: 100%;
      position: relative;
      cursor: crosshair;
      
      .canvas-element {
        position: absolute;
        border: 2px dashed transparent;
        cursor: move;
        
        &:hover {
          border-color: $neon-blue;
        }
        
        &.selected {
          border-color: $neon-purple;
          border-style: solid;
        }
      }
    }
  }
  
  .canvas-controls {
    width: 100%;
    max-width: 1200px;
    display: flex;
    justify-content: space-between;
    padding: $spacing-md;
    background: rgba(26, 27, 59, 0.8);
    border-radius: 0 0 $border-radius $border-radius;
    
    span {
      color: $text-secondary;
      font-size: $font-size-sm;
    }
  }
}

.property-panel {
  width: 320px;
  background: rgba(26, 27, 59, 0.8);
  border-left: 1px solid $border-light;
  
  .panel-header {
    padding: $spacing-md;
    border-bottom: 1px solid $border-light;
    
    h3 {
      color: $text-primary;
      margin: 0;
    }
  }
  
  .property-content {
    padding: $spacing-md;
    overflow-y: auto;
    height: calc(100vh - 200px);
    
    .property-section {
      margin-bottom: $spacing-lg;
      
      h4 {
        color: $neon-blue;
        margin-bottom: $spacing-md;
        font-size: $font-size-md;
      }
      
      :deep(.el-form) {
        .el-form-item__label {
          color: $text-secondary;
        }
        
        .el-input-number, .el-input, .el-select {
          width: 100%;
        }
      }
    }
  }
  
  .no-selection {
    padding: $spacing-xl;
    text-align: center;
    color: $text-tertiary;
  }
}

.status-bar {
  display: flex;
  justify-content: space-between;
  padding: $spacing-sm $spacing-lg;
  background: rgba(26, 27, 59, 0.9);
  border-top: 1px solid $border-light;
  font-size: $font-size-sm;
  color: $text-tertiary;
}
</style>