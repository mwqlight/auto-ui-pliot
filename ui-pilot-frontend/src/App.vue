<template>
  <div id="app" class="ui-pilot-app">
    <!-- 粒子背景 -->
    <div id="particles-js" class="particles-background"></div>
    
    <!-- 登录页面不使用布局 -->
    <router-view v-if="route.path === '/login'" />
    
    <!-- 其他页面使用主布局 -->
    <MainLayout v-else>
      <router-view />
    </MainLayout>
    
    <!-- AI助手悬浮按钮 -->
    <div class="ai-assistant" @click="toggleAssistant">
      <el-icon size="24">
        <ChatDotRound />
      </el-icon>
    </div>
    
    <!-- AI助手对话框 -->
    <el-dialog 
      v-model="assistantVisible" 
      title="AI设计助手" 
      width="400px"
      class="ai-dialog"
      :show-close="false">
      <div class="ai-content">
        <div class="ai-message">
          <p>您好！我是您的AI设计助手，我可以帮您：</p>
          <ul>
            <li>通过文字描述生成界面</li>
            <li>分析图片转换为可编辑UI</li>
            <li>提供设计建议和优化方案</li>
          </ul>
        </div>
        <div class="ai-input">
          <el-input 
            v-model="aiInput" 
            placeholder="告诉我您想要的设计..."
            @keyup.enter="sendMessage">
            <template #append>
              <el-button @click="sendMessage">发送</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { ChatDotRound } from '@element-plus/icons-vue'
import MainLayout from '@/components/layout/MainLayout.vue'

const route = useRoute()
const assistantVisible = ref(false)
const aiInput = ref('')

const toggleAssistant = () => {
  assistantVisible.value = !assistantVisible.value
}

const sendMessage = () => {
  if (aiInput.value.trim()) {
    // TODO: 调用AI服务
    console.log('发送消息:', aiInput.value)
    aiInput.value = ''
  }
}
</script>

<style lang="scss" scoped>
.ui-pilot-app {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #0a0b18 0%, #1a1b3b 100%);
}

.particles-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.ai-assistant {
  position: fixed;
  right: 30px;
  bottom: 30px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #00e5ff 0%, #d400ff 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 1000;
  box-shadow: 0 0 20px rgba(0, 229, 255, 0.5);
  transition: all 0.3s ease;
  
  &:hover {
    transform: scale(1.1);
    box-shadow: 0 0 30px rgba(212, 0, 255, 0.7);
  }
  
  .el-icon {
    color: white;
  }
}

.ai-dialog {
  :deep(.el-dialog) {
    background: rgba(26, 27, 59, 0.95);
    backdrop-filter: blur(10px);
    border: 1px solid rgba(0, 229, 255, 0.3);
    border-radius: 12px;
    
    .el-dialog__header {
      background: linear-gradient(90deg, #00e5ff 0%, #d400ff 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      font-weight: bold;
    }
    
    .el-dialog__body {
      padding: 20px;
    }
  }
}

.ai-content {
  .ai-message {
    margin-bottom: 20px;
    
    p {
      color: #e0e0e0;
      margin-bottom: 10px;
    }
    
    ul {
      color: #b0b0b0;
      padding-left: 20px;
      
      li {
        margin-bottom: 5px;
      }
    }
  }
  
  .ai-input {
    :deep(.el-input-group__append) {
      background: linear-gradient(135deg, #00e5ff 0%, #d400ff 100%);
      border: none;
      
      .el-button {
        color: white;
        border: none;
      }
    }
  }
}
</style>