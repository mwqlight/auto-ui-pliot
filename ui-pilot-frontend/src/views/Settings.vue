<template>
  <div class="settings">
    <!-- 设置头部 -->
    <div class="settings-header">
      <div class="header-content">
        <h1 class="settings-title">系统设置</h1>
        <p class="settings-subtitle">个性化配置您的UI生成平台</p>
      </div>
    </div>

    <!-- 设置内容 -->
    <div class="settings-content">
      <div class="settings-layout">
        <!-- 左侧导航 -->
        <div class="settings-nav">
          <div class="nav-section">
            <h3 class="section-title">常规设置</h3>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'general' }"
              @click="activeTab = 'general'">
              <el-icon><Setting /></el-icon>
              <span>基本设置</span>
            </div>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'appearance' }"
              @click="activeTab = 'appearance'">
              <el-icon><Brush /></el-icon>
              <span>外观主题</span>
            </div>
          </div>
          
          <div class="nav-section">
            <h3 class="section-title">AI配置</h3>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'ai' }"
              @click="activeTab = 'ai'">
              <el-icon><Star /></el-icon>
              <span>AI模型设置</span>
            </div>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'api' }"
              @click="activeTab = 'api'">
              <el-icon><Connection /></el-icon>
              <span>API配置</span>
            </div>
          </div>
          
          <div class="nav-section">
            <h3 class="section-title">开发工具</h3>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'export' }"
              @click="activeTab = 'export'">
              <el-icon><Download /></el-icon>
              <span>导出设置</span>
            </div>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'shortcuts' }"
              @click="activeTab = 'shortcuts'">
              <el-icon><Keyboard /></el-icon>
              <span>快捷键</span>
            </div>
          </div>
          
          <div class="nav-section">
            <h3 class="section-title">账户</h3>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'account' }"
              @click="activeTab = 'account'">
              <el-icon><User /></el-icon>
              <span>账户信息</span>
            </div>
            <div 
              class="nav-item"
              :class="{ active: activeTab === 'security' }"
              @click="activeTab = 'security'">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </div>
          </div>
        </div>

        <!-- 右侧设置面板 -->
        <div class="settings-panel">
          <!-- 基本设置 -->
          <div v-if="activeTab === 'general'" class="panel-section">
            <h2 class="panel-title">基本设置</h2>
            
            <div class="setting-group">
              <h3 class="group-title">语言和区域</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">界面语言</span>
                  <span class="setting-desc">选择您偏好的界面显示语言</span>
                </div>
                <el-select v-model="settings.language" placeholder="选择语言">
                  <el-option label="简体中文" value="zh-CN"></el-option>
                  <el-option label="English" value="en-US"></el-option>
                  <el-option label="日本語" value="ja-JP"></el-option>
                </el-select>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">时区设置</span>
                  <span class="setting-desc">设置系统时区</span>
                </div>
                <el-select v-model="settings.timezone" placeholder="选择时区">
                  <el-option label="北京时间 (UTC+8)" value="Asia/Shanghai"></el-option>
                  <el-option label="美国东部时间 (UTC-5)" value="America/New_York"></el-option>
                  <el-option label="格林威治时间 (UTC+0)" value="UTC"></el-option>
                </el-select>
              </div>
            </div>
            
            <div class="setting-group">
              <h3 class="group-title">工作区设置</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">自动保存</span>
                  <span class="setting-desc">启用后系统将自动保存您的设计</span>
                </div>
                <el-switch v-model="settings.autoSave"></el-switch>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">保存间隔</span>
                  <span class="setting-desc">自动保存的时间间隔（分钟）</span>
                </div>
                <el-slider
                  v-model="settings.saveInterval"
                  :min="1"
                  :max="30"
                  :step="1"
                  :format-tooltip="(value) => `${value}分钟`"
                  :disabled="!settings.autoSave">
                </el-slider>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">默认工作区</span>
                  <span class="setting-desc">设置启动时默认打开的工作区</span>
                </div>
                <el-select v-model="settings.defaultWorkspace" placeholder="选择工作区">
                  <el-option label="驾驶舱总览" value="dashboard"></el-option>
                  <el-option label="拖拽设计工作室" value="studio"></el-option>
                  <el-option label="AI创意思维台" value="ai-creative"></el-option>
                </el-select>
              </div>
            </div>
          </div>

          <!-- 外观主题 -->
          <div v-else-if="activeTab === 'appearance'" class="panel-section">
            <h2 class="panel-title">外观主题</h2>
            
            <div class="setting-group">
              <h3 class="group-title">主题模式</h3>
              <div class="theme-selector">
                <div 
                  class="theme-option"
                  :class="{ active: settings.theme === 'light' }"
                  @click="settings.theme = 'light'">
                  <div class="theme-preview light">
                    <div class="preview-header"></div>
                    <div class="preview-content"></div>
                  </div>
                  <span class="theme-name">浅色主题</span>
                </div>
                
                <div 
                  class="theme-option"
                  :class="{ active: settings.theme === 'dark' }"
                  @click="settings.theme = 'dark'">
                  <div class="theme-preview dark">
                    <div class="preview-header"></div>
                    <div class="preview-content"></div>
                  </div>
                  <span class="theme-name">深色主题</span>
                </div>
                
                <div 
                  class="theme-option"
                  :class="{ active: settings.theme === 'auto' }"
                  @click="settings.theme = 'auto'">
                  <div class="theme-preview auto">
                    <div class="preview-header"></div>
                    <div class="preview-content"></div>
                  </div>
                  <span class="theme-name">跟随系统</span>
                </div>
              </div>
            </div>
            
            <div class="setting-group">
              <h3 class="group-title">色彩偏好</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">主色调</span>
                  <span class="setting-desc">设置系统的主色调</span>
                </div>
                <el-color-picker v-model="settings.primaryColor"></el-color-picker>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">霓虹效果强度</span>
                  <span class="setting-desc">调整霓虹发光效果的强度</span>
                </div>
                <el-slider
                  v-model="settings.neonIntensity"
                  :min="0"
                  :max="100"
                  :format-tooltip="(value) => `${value}%`">
                </el-slider>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">动画效果</span>
                  <span class="setting-desc">启用或禁用界面动画效果</span>
                </div>
                <el-switch v-model="settings.animations"></el-switch>
              </div>
            </div>
            
            <div class="setting-group">
              <h3 class="group-title">字体设置</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">字体大小</span>
                  <span class="setting-desc">调整界面字体大小</span>
                </div>
                <el-slider
                  v-model="settings.fontSize"
                  :min="12"
                  :max="20"
                  :format-tooltip="(value) => `${value}px`">
                </el-slider>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">字体族</span>
                  <span class="setting-desc">选择界面字体</span>
                </div>
                <el-select v-model="settings.fontFamily" placeholder="选择字体">
                  <el-option label="系统默认" value="system-ui"></el-option>
                  <el-option label="思源黑体" value="'Source Han Sans', sans-serif"></el-option>
                  <el-option label="苹方" value="-apple-system, BlinkMacSystemFont"></el-option>
                </el-select>
              </div>
            </div>
          </div>

          <!-- AI模型设置 -->
          <div v-else-if="activeTab === 'ai'" class="panel-section">
            <h2 class="panel-title">AI模型设置</h2>
            
            <div class="setting-group">
              <h3 class="group-title">模型选择</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">文字生成模型</span>
                  <span class="setting-desc">选择用于文字描述生成UI的AI模型</span>
                </div>
                <el-select v-model="settings.textModel" placeholder="选择模型">
                  <el-option label="GPT-4 Turbo" value="gpt-4-turbo"></el-option>
                  <el-option label="Claude 3" value="claude-3"></el-option>
                  <el-option label="本地模型" value="local"></el-option>
                </el-select>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">图片识别模型</span>
                  <span class="setting-desc">选择用于图片转UI的AI模型</span>
                </div>
                <el-select v-model="settings.imageModel" placeholder="选择模型">
                  <el-option label="DALL-E 3" value="dalle-3"></el-option>
                  <el-option label="Midjourney" value="midjourney"></el-option>
                  <el-option label="Stable Diffusion" value="stable-diffusion"></el-option>
                </el-select>
              </div>
            </div>
            
            <div class="setting-group">
              <h3 class="group-title">生成参数</h3>
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">创意度</span>
                  <span class="setting-desc">设置AI生成时的创意程度</span>
                </div>
                <el-slider
                  v-model="settings.creativity"
                  :min="0"
                  :max="100"
                  :format-tooltip="(value) => `${value}%`">
                </el-slider>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">生成质量</span>
                  <span class="setting-desc">设置生成结果的质量级别</span>
                </div>
                <el-select v-model="settings.quality" placeholder="选择质量">
                  <el-option label="快速（低质量）" value="fast"></el-option>
                  <el-option label="标准（中等质量）" value="standard"></el-option>
                  <el-option label="高质量（较慢）" value="high"></el-option>
                </el-select>
              </div>
              
              <div class="setting-item">
                <div class="setting-info">
                  <span class="setting-label">最大生成时间</span>
                  <span class="setting-desc">设置单次生成的最大等待时间</span>
                </div>
                <el-slider
                  v-model="settings.maxGenerationTime"
                  :min="30"
                  :max="300"
                  :format-tooltip="(value) => `${value}秒`">
                </el-slider>
              </div>
            </div>
          </div>

          <!-- 其他设置面板的占位内容 -->
          <div v-else class="panel-section">
            <h2 class="panel-title">{{ getTabTitle(activeTab) }}</h2>
            <div class="coming-soon">
              <el-icon size="64" class="coming-icon"><Clock /></el-icon>
              <h3>功能开发中</h3>
              <p>该功能正在积极开发中，敬请期待！</p>
            </div>
          </div>

          <!-- 保存按钮 -->
          <div class="panel-actions">
            <el-button @click="resetSettings">重置</el-button>
            <el-button class="save-btn high-tech-btn" @click="saveSettings">
              <el-icon><Check /></el-icon>
              保存设置
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Setting, Brush, Connection, Download,
  Keyboard, User, Lock, Check, Clock
} from '@element-plus/icons-vue'

// 当前激活的标签页
const activeTab = ref('general')

// 设置数据
const settings = reactive({
  // 基本设置
  language: 'zh-CN',
  timezone: 'Asia/Shanghai',
  autoSave: true,
  saveInterval: 5,
  defaultWorkspace: 'dashboard',
  
  // 外观主题
  theme: 'dark',
  primaryColor: '#00e5ff',
  neonIntensity: 80,
  animations: true,
  fontSize: 14,
  fontFamily: 'system-ui',
  
  // AI设置
  textModel: 'gpt-4-turbo',
  imageModel: 'dalle-3',
  creativity: 70,
  quality: 'standard',
  maxGenerationTime: 120
})

// 默认设置（用于重置）
const defaultSettings = { ...settings }

// 方法
const getTabTitle = (tab: string) => {
  const titles: { [key: string]: string } = {
    general: '基本设置',
    appearance: '外观主题',
    ai: 'AI模型设置',
    api: 'API配置',
    export: '导出设置',
    shortcuts: '快捷键',
    account: '账户信息',
    security: '安全设置'
  }
  return titles[tab] || '设置'
}

const saveSettings = () => {
  // 模拟保存设置
  ElMessage.success('设置已保存成功！')
  
  // 这里应该调用API保存设置到后端
  console.log('保存设置:', settings)
}

const resetSettings = () => {
  Object.assign(settings, defaultSettings)
  ElMessage.info('设置已重置为默认值')
}
</script>

<style lang="scss" scoped>
.settings {
  min-height: 100vh;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 100%);
}

.settings-header {
  background: rgba(26, 27, 59, 0.8);
  padding: $spacing-xl 0;
  border-bottom: 1px solid $border-light;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 $spacing-lg;
  }
  
  .settings-title {
    color: $text-primary;
    font-size: $font-size-xxl;
    margin-bottom: $spacing-sm;
    background: $gradient-text;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  .settings-subtitle {
    color: $text-tertiary;
    font-size: $font-size-md;
    margin: 0;
  }
}

.settings-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: $spacing-xl $spacing-lg;
}

.settings-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: $spacing-xl;
  min-height: 600px;
}

.settings-nav {
  background: rgba(26, 27, 59, 0.8);
  border-radius: $border-radius-lg;
  border: 1px solid $border-light;
  padding: $spacing-lg;
  backdrop-filter: blur(10px);
  
  .nav-section {
    margin-bottom: $spacing-xl;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .section-title {
      color: $text-secondary;
      font-size: $font-size-sm;
      font-weight: 600;
      margin-bottom: $spacing-md;
      padding-left: $spacing-sm;
      text-transform: uppercase;
      letter-spacing: 1px;
    }
    
    .nav-item {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      padding: $spacing-md $spacing-sm;
      border-radius: $border-radius;
      cursor: pointer;
      transition: all $transition-fast;
      color: $text-tertiary;
      
      &:hover {
        background: rgba(255, 255, 255, 0.05);
        color: $text-secondary;
      }
      
      &.active {
        background: $gradient-primary;
        color: white;
        
        .el-icon {
          color: white;
        }
      }
      
      .el-icon {
        font-size: 18px;
        color: $neon-blue;
      }
      
      span {
        font-weight: 500;
      }
    }
  }
}

.settings-panel {
  background: rgba(26, 27, 59, 0.8);
  border-radius: $border-radius-lg;
  border: 1px solid $border-light;
  backdrop-filter: blur(10px);
  display: flex;
  flex-direction: column;
}

.panel-section {
  flex: 1;
  padding: $spacing-xl;
  overflow-y: auto;
  
  .panel-title {
    color: $text-primary;
    font-size: $font-size-xl;
    margin-bottom: $spacing-xl;
    font-weight: 600;
  }
  
  .coming-soon {
    text-align: center;
    padding: $spacing-xxl 0;
    
    .coming-icon {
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

.setting-group {
  margin-bottom: $spacing-xxl;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .group-title {
    color: $text-primary;
    font-size: $font-size-lg;
    margin-bottom: $spacing-lg;
    font-weight: 600;
    padding-bottom: $spacing-sm;
    border-bottom: 1px solid $border-light;
  }
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-lg 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  
  &:last-child {
    border-bottom: none;
  }
  
  .setting-info {
    flex: 1;
    
    .setting-label {
      display: block;
      color: $text-primary;
      font-weight: 600;
      margin-bottom: $spacing-xs;
    }
    
    .setting-desc {
      display: block;
      color: $text-tertiary;
      font-size: $font-size-sm;
      line-height: 1.4;
    }
  }
  
  .el-select,
  .el-slider,
  .el-switch {
    width: 200px;
  }
  
  .el-color-picker {
    margin-left: auto;
  }
}

.theme-selector {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $spacing-lg;
  
  .theme-option {
    text-align: center;
    cursor: pointer;
    transition: all $transition-normal;
    
    &:hover {
      transform: translateY(-2px);
    }
    
    &.active {
      .theme-preview {
        border-color: $neon-blue;
        box-shadow: $shadow-glow-blue;
      }
      
      .theme-name {
        color: $neon-blue;
      }
    }
    
    .theme-preview {
      width: 100%;
      height: 80px;
      border: 2px solid $border-light;
      border-radius: $border-radius;
      margin-bottom: $spacing-sm;
      overflow: hidden;
      
      &.light {
        background: #ffffff;
        
        .preview-header {
          height: 20px;
          background: #f5f5f5;
        }
        
        .preview-content {
          height: 60px;
          background: #ffffff;
        }
      }
      
      &.dark {
        background: #1a1b3b;
        
        .preview-header {
          height: 20px;
          background: #2d2f5c;
        }
        
        .preview-content {
          height: 60px;
          background: #1a1b3b;
        }
      }
      
      &.auto {
        background: linear-gradient(45deg, #ffffff 50%, #1a1b3b 50%);
        
        .preview-header {
          height: 20px;
          background: linear-gradient(45deg, #f5f5f5 50%, #2d2f5c 50%);
        }
        
        .preview-content {
          height: 60px;
          background: linear-gradient(45deg, #ffffff 50%, #1a1b3b 50%);
        }
      }
    }
    
    .theme-name {
      color: $text-secondary;
      font-weight: 500;
      font-size: $font-size-sm;
    }
  }
}

.panel-actions {
  padding: $spacing-xl;
  border-top: 1px solid $border-light;
  display: flex;
  justify-content: flex-end;
  gap: $spacing-md;
  
  .save-btn {
    min-width: 120px;
  }
}

@media (max-width: $breakpoint-md) {
  .settings-layout {
    grid-template-columns: 1fr;
    gap: $spacing-lg;
  }
  
  .settings-nav {
    order: 2;
  }
  
  .settings-panel {
    order: 1;
  }
  
  .theme-selector {
    grid-template-columns: 1fr;
  }
  
  .setting-item {
    flex-direction: column;
    align-items: flex-start;
    gap: $spacing-md;
    
    .el-select,
    .el-slider,
    .el-switch {
      width: 100%;
    }
  }
}
</style>