<template>
  <div class="ai-creative">
    <!-- 顶部模式切换 -->
    <div class="mode-switcher">
      <div class="switcher-container">
        <div 
          class="mode-tab"
          :class="{ active: activeMode === 'text' }"
          @click="activeMode = 'text'">
          <el-icon><ChatLineRound /></el-icon>
          <span>文字生成</span>
        </div>
        <div 
          class="mode-tab"
          :class="{ active: activeMode === 'image' }"
          @click="activeMode = 'image'">
          <el-icon><Picture /></el-icon>
          <span>图片转UI</span>
        </div>
      </div>
    </div>

    <!-- 主工作区 -->
    <div class="creative-workspace">
      <!-- 输入区域 -->
      <div class="input-section">
        <!-- 文字输入模式 -->
        <div v-if="activeMode === 'text'" class="text-input-mode">
          <div class="input-header">
            <h3>用文字描述您想要的界面</h3>
            <p>AI将根据您的描述生成精美的UI界面</p>
          </div>
          
          <div class="text-input-area">
            <el-input
              v-model="textInput"
              type="textarea"
              :rows="6"
              placeholder="例如：创建一个现代化的电商首页，包含导航栏、轮播图、商品列表和底部信息..."
              maxlength="500"
              show-word-limit>
            </el-input>
            
            <div class="input-controls">
              <div class="style-controls">
                <span>风格偏好：</span>
                <el-select v-model="selectedStyle" placeholder="选择风格">
                  <el-option label="现代简约" value="modern"></el-option>
                  <el-option label="企业商务" value="business"></el-option>
                  <el-option label="科技感" value="tech"></el-option>
                  <el-option label="温馨可爱" value="cute"></el-option>
                </el-select>
                
                <el-slider
                  v-model="creativityLevel"
                  :min="0"
                  :max="100"
                  :format-tooltip="(value) => `${value}%创意性`"
                  show-stops>
                </el-slider>
              </div>
              
              <el-button 
                class="generate-btn high-tech-btn"
                :loading="generating"
                @click="generateFromText">
                <el-icon><Star /></el-icon>
                {{ generating ? '生成中...' : '开始生成' }}
              </el-button>
            </div>
          </div>
        </div>

        <!-- 图片输入模式 -->
        <div v-else class="image-input-mode">
          <div class="input-header">
            <h3>上传图片转换为可编辑界面</h3>
            <p>支持JPG、PNG、Sketch、Figma导出等格式</p>
          </div>
          
          <div class="image-upload-area">
            <el-upload
              class="upload-demo"
              drag
              action="#"
              :auto-upload="false"
              :on-change="handleImageUpload"
              :show-file-list="false">
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                拖拽图片到此处或 <em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持 jpg/png/sketch 格式文件，且不超过10MB
                </div>
              </template>
            </el-upload>
            
            <div v-if="uploadedImage" class="uploaded-preview">
              <div class="preview-container">
                <img :src="uploadedImage" alt="上传的图片" class="preview-image" />
                <div class="preview-overlay">
                  <el-button class="analyze-btn" @click="analyzeImage">
                    <el-icon><Search /></el-icon>
                    分析图片
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 预览区域 -->
      <div class="preview-section">
        <div class="preview-header">
          <h3>生成结果预览</h3>
          <div class="preview-controls">
            <el-button size="small" @click="regenerate">
              <el-icon><Refresh /></el-icon>
              重新生成
            </el-button>
            <el-button size="small" @click="exportToStudio">
              <el-icon><Edit /></el-icon>
              导入工作室
            </el-button>
          </div>
        </div>
        
        <div class="preview-content">
          <!-- 生成结果展示 -->
          <div v-if="generationResult" class="generation-result">
            <div class="result-quality">
              <span class="quality-label">生成质量：</span>
              <el-rate
                v-model="generationQuality"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value} 分">
              </el-rate>
            </div>
            
            <div class="result-preview">
              <!-- 这里应该显示生成的UI预览 -->
              <div class="preview-placeholder">
                <el-icon size="64"><Picture /></el-icon>
                <p>生成的UI界面预览</p>
              </div>
            </div>
            
            <div class="result-details">
              <h4>识别结果：</h4>
              <div class="recognized-elements">
                <el-tag 
                  v-for="element in recognizedElements" 
                  :key="element"
                  class="element-tag">
                  {{ element }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <!-- 空状态 -->
          <div v-else class="empty-state">
            <div class="empty-content">
              <el-icon size="80" class="empty-icon"><Star /></el-icon>
              <h3>等待生成</h3>
              <p>输入描述或上传图片后，AI将为您生成精美的UI界面</p>
            </div>
          </div>
        </div>
        
        <!-- 历史记录 -->
        <div class="history-section">
          <h4>生成历史</h4>
          <div class="history-list">
            <div 
              v-for="item in generationHistory" 
              :key="item.id"
              class="history-item"
              @click="loadHistory(item)">
              <div class="history-preview"></div>
              <div class="history-info">
                <p class="history-desc">{{ item.description }}</p>
                <span class="history-time">{{ item.time }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- AI对话助手 -->
    <div class="ai-assistant-panel" :class="{ open: assistantOpen }">
      <div class="assistant-header" @click="assistantOpen = !assistantOpen">
        <h3>AI设计助手</h3>
        <el-icon><ArrowRight /></el-icon>
      </div>
      
      <div v-if="assistantOpen" class="assistant-content">
        <div class="assistant-messages">
          <div 
            v-for="message in assistantMessages" 
            :key="message.id"
            class="message"
            :class="{ 'user-message': message.role === 'user', 'ai-message': message.role === 'ai' }">
            <p>{{ message.content }}</p>
          </div>
        </div>
        
        <div class="assistant-input">
          <el-input
            v-model="assistantInput"
            placeholder="向AI助手提问..."
            @keyup.enter="sendToAssistant">
            <template #append>
              <el-button @click="sendToAssistant">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ChatLineRound, Picture, UploadFilled,
  Search, Refresh, Edit, ArrowRight
} from '@element-plus/icons-vue'

const router = useRouter()

// 模式状态
const activeMode = ref<'text' | 'image'>('text')

// 文字生成相关
const textInput = ref('')
const selectedStyle = ref('modern')
const creativityLevel = ref(50)
const generating = ref(false)

// 图片生成相关
const uploadedImage = ref('')

// 生成结果
const generationResult = ref(false)
const generationQuality = ref(4.5)
const recognizedElements = ref(['导航栏', '轮播图', '商品卡片', '底部信息'])

// AI助手相关
const assistantOpen = ref(false)
const assistantInput = ref('')
const assistantMessages = ref([
  { id: 1, role: 'ai', content: '您好！我是您的AI设计助手，我可以帮您通过文字描述或图片生成精美的UI界面。请告诉我您的需求吧！' }
])

// 生成历史
const generationHistory = ref([
  { id: 1, description: '电商平台首页设计', time: '2小时前' },
  { id: 2, description: '数据仪表盘界面', time: '1天前' }
])

// 方法
const generateFromText = async () => {
  if (!textInput.value.trim()) {
    ElMessage.warning('请输入描述内容')
    return
  }
  
  generating.value = true
  
  // 模拟AI生成过程
  try {
    await new Promise(resolve => setTimeout(resolve, 3000))
    
    generationResult.value = true
    ElMessage.success('生成完成！')
    
    // 添加到历史记录
    generationHistory.value.unshift({
      id: Date.now(),
      description: textInput.value.substring(0, 30) + '...',
      time: '刚刚'
    })
  } catch (error) {
    ElMessage.error('生成失败，请重试')
  } finally {
    generating.value = false
  }
}

const handleImageUpload = (file: any) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    uploadedImage.value = e.target?.result as string
  }
  reader.readAsDataURL(file.raw)
}

const analyzeImage = async () => {
  if (!uploadedImage.value) {
    ElMessage.warning('请先上传图片')
    return
  }
  
  generating.value = true
  
  try {
    await new Promise(resolve => setTimeout(resolve, 2000))
    generationResult.value = true
    ElMessage.success('图片分析完成！')
  } catch (error) {
    ElMessage.error('分析失败，请重试')
  } finally {
    generating.value = false
  }
}

const regenerate = () => {
  if (activeMode.value === 'text') {
    generateFromText()
  } else {
    analyzeImage()
  }
}

const exportToStudio = () => {
  ElMessage.success('已导入到拖拽设计工作室')
  router.push('/studio')
}

const loadHistory = (item: any) => {
  textInput.value = item.description + '（历史记录加载）'
  ElMessage.info(`已加载历史记录：${item.description}`)
}

const sendToAssistant = () => {
  if (!assistantInput.value.trim()) return
  
  const userMessage = {
    id: Date.now(),
    role: 'user',
    content: assistantInput.value
  }
  
  assistantMessages.value.push(userMessage)
  
  // 模拟AI回复
  setTimeout(() => {
    const aiMessage = {
      id: Date.now() + 1,
      role: 'ai',
      content: `我理解您想要：${assistantInput.value}。让我为您提供一些设计建议...`
    }
    assistantMessages.value.push(aiMessage)
  }, 1000)
  
  assistantInput.value = ''
}
</script>

<style lang="scss" scoped>
.ai-creative {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 100%);
}

.mode-switcher {
  padding: $spacing-lg;
  background: rgba(26, 27, 59, 0.8);
  border-bottom: 1px solid $border-light;
  
  .switcher-container {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    gap: $spacing-md;
  }
  
  .mode-tab {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: $spacing-sm;
    padding: $spacing-md $spacing-lg;
    background: rgba(255, 255, 255, 0.05);
    border: 1px solid $border-light;
    border-radius: $border-radius;
    cursor: pointer;
    transition: all $transition-normal;
    
    &:hover {
      background: rgba(255, 255, 255, 0.1);
      border-color: $neon-blue;
    }
    
    &.active {
      background: $gradient-primary;
      border-color: transparent;
      color: white;
      
      .el-icon {
        color: white;
      }
    }
    
    .el-icon {
      font-size: 20px;
      color: $neon-blue;
    }
    
    span {
      font-weight: 600;
      font-size: $font-size-md;
    }
  }
}

.creative-workspace {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: $spacing-lg;
  padding: $spacing-lg;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.input-section {
  background: rgba(26, 27, 59, 0.8);
  border-radius: $border-radius-lg;
  padding: $spacing-xl;
  backdrop-filter: blur(10px);
  border: 1px solid $border-light;
  
  .input-header {
    margin-bottom: $spacing-xl;
    
    h3 {
      color: $text-primary;
      margin-bottom: $spacing-sm;
      font-size: $font-size-xl;
    }
    
    p {
      color: $text-tertiary;
      margin: 0;
    }
  }
  
  .text-input-area {
    :deep(.el-textarea) {
      .el-textarea__inner {
        background: rgba(255, 255, 255, 0.05);
        border: 1px solid $border-light;
        color: $text-primary;
        font-size: $font-size-md;
        
        &:focus {
          border-color: $neon-blue;
          box-shadow: 0 0 0 1px $neon-blue;
        }
        
        &::placeholder {
          color: $text-muted;
        }
      }
    }
    
    .input-controls {
      margin-top: $spacing-lg;
      
      .style-controls {
        margin-bottom: $spacing-lg;
        
        span {
          color: $text-secondary;
          margin-right: $spacing-md;
        }
        
        .el-select {
          width: 200px;
          margin-right: $spacing-lg;
        }
        
        .el-slider {
          flex: 1;
          margin-top: $spacing-md;
        }
      }
      
      .generate-btn {
        width: 100%;
        height: 48px;
        font-size: $font-size-md;
        font-weight: 600;
      }
    }
  }
  
  .image-input-area {
    .upload-demo {
      :deep(.el-upload) {
        width: 100%;
        
        .el-upload-dragger {
          width: 100%;
          background: rgba(255, 255, 255, 0.05);
          border: 2px dashed $border-medium;
          
          &:hover {
            border-color: $neon-blue;
          }
          
          .el-icon {
            color: $neon-blue;
            font-size: 48px;
            margin-bottom: $spacing-md;
          }
          
          .el-upload__text {
            color: $text-secondary;
            
            em {
              color: $neon-blue;
            }
          }
          
          .el-upload__tip {
            color: $text-muted;
          }
        }
      }
    }
    
    .uploaded-preview {
      margin-top: $spacing-lg;
      
      .preview-container {
        position: relative;
        border-radius: $border-radius;
        overflow: hidden;
        
        .preview-image {
          width: 100%;
          height: 200px;
          object-fit: cover;
        }
        
        .preview-overlay {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background: rgba(0, 0, 0, 0.7);
          display: flex;
          align-items: center;
          justify-content: center;
          opacity: 0;
          transition: opacity $transition-normal;
          
          &:hover {
            opacity: 1;
          }
          
          .analyze-btn {
            background: $gradient-primary;
            border: none;
            color: white;
            
            &:hover {
              box-shadow: $shadow-glow-blue;
            }
          }
        }
      }
    }
  }
}

.preview-section {
  background: rgba(26, 27, 59, 0.8);
  border-radius: $border-radius-lg;
  padding: $spacing-xl;
  backdrop-filter: blur(10px);
  border: 1px solid $border-light;
  display: flex;
  flex-direction: column;
  
  .preview-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: $spacing-lg;
    
    h3 {
      color: $text-primary;
      margin: 0;
    }
  }
  
  .preview-content {
    flex: 1;
    
    .generation-result {
      .result-quality {
        display: flex;
        align-items: center;
        margin-bottom: $spacing-lg;
        
        .quality-label {
          color: $text-secondary;
          margin-right: $spacing-md;
        }
      }
      
      .result-preview {
        background: rgba(255, 255, 255, 0.05);
        border-radius: $border-radius;
        height: 200px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: $spacing-lg;
        
        .preview-placeholder {
          text-align: center;
          color: $text-tertiary;
          
          .el-icon {
            color: $neon-blue;
            margin-bottom: $spacing-sm;
          }
        }
      }
      
      .result-details {
        h4 {
          color: $text-secondary;
          margin-bottom: $spacing-md;
        }
        
        .recognized-elements {
          .element-tag {
            margin-right: $spacing-sm;
            margin-bottom: $spacing-sm;
            background: rgba(0, 229, 255, 0.2);
            color: $neon-blue;
            border: none;
          }
        }
      }
    }
    
    .empty-state {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .empty-content {
        text-align: center;
        
        .empty-icon {
          color: $neon-purple;
          margin-bottom: $spacing-md;
        }
        
        h3 {
          color: $text-primary;
          margin-bottom: $spacing-sm;
        }
        
        p {
          color: $text-tertiary;
          margin: 0;
        }
      }
    }
  }
  
  .history-section {
    margin-top: $spacing-xl;
    
    h4 {
      color: $text-secondary;
      margin-bottom: $spacing-md;
    }
    
    .history-list {
      .history-item {
        display: flex;
        align-items: center;
        padding: $spacing-sm;
        margin-bottom: $spacing-sm;
        background: rgba(255, 255, 255, 0.05);
        border-radius: $border-radius;
        cursor: pointer;
        transition: background $transition-fast;
        
        &:hover {
          background: rgba(255, 255, 255, 0.1);
        }
        
        .history-preview {
          width: 40px;
          height: 40px;
          background: $gradient-primary;
          border-radius: $border-radius-sm;
          margin-right: $spacing-md;
        }
        
        .history-info {
          flex: 1;
          
          .history-desc {
            color: $text-secondary;
            margin: 0 0 $spacing-xs 0;
            font-size: $font-size-sm;
          }
          
          .history-time {
            color: $text-muted;
            font-size: $font-size-xs;
          }
        }
      }
    }
  }
}

.ai-assistant-panel {
  position: fixed;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 300px;
  background: rgba(26, 27, 59, 0.95);
  border: 1px solid $border-light;
  border-radius: $border-radius-lg 0 0 $border-radius-lg;
  transition: transform $transition-normal;
  
  &.open {
    transform: translateX(0) translateY(-50%);
  }
  
  &:not(.open) {
    transform: translateX(290px) translateY(-50%);
  }
  
  .assistant-header {
    padding: $spacing-md;
    background: $gradient-primary;
    border-radius: $border-radius-lg 0 0 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    cursor: pointer;
    
    h3 {
      color: white;
      margin: 0;
      font-size: $font-size-md;
    }
    
    .el-icon {
      color: white;
      transition: transform $transition-normal;
    }
  }
  
  .assistant-content {
    height: 400px;
    display: flex;
    flex-direction: column;
    
    .assistant-messages {
      flex: 1;
      padding: $spacing-md;
      overflow-y: auto;
      
      .message {
        margin-bottom: $spacing-md;
        
        p {
          margin: 0;
          padding: $spacing-sm $spacing-md;
          border-radius: $border-radius;
          font-size: $font-size-sm;
          line-height: 1.4;
        }
        
        &.user-message p {
          background: rgba(0, 229, 255, 0.2);
          color: $neon-blue;
          margin-left: 40px;
        }
        
        &.ai-message p {
          background: rgba(255, 255, 255, 0.1);
          color: $text-secondary;
          margin-right: 40px;
        }
      }
    }
    
    .assistant-input {
      padding: $spacing-md;
      border-top: 1px solid $border-light;
    }
  }
}

@media (max-width: $breakpoint-md) {
  .creative-workspace {
    grid-template-columns: 1fr;
    gap: $spacing-md;
    padding: $spacing-md;
  }
  
  .ai-assistant-panel {
    display: none;
  }
}
</style>