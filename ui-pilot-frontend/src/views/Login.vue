<template>
  <div class="login-page">
    <!-- 动态粒子背景 -->
    <div class="particles-container">
      <div 
        v-for="i in 50" 
        :key="i"
        class="particle"
        :style="getParticleStyle(i)">
      </div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="login-container">
      <div class="login-card high-tech-card hologram-effect">
        <!-- 品牌标识 -->
        <div class="brand-section">
          <div class="logo">
            <div class="logo-icon">
              <Star />
            </div>
            <h1 class="logo-text neon-text">UI Pilot</h1>
          </div>
          <p class="brand-desc">智能UI界面生成驾驶舱平台</p>
        </div>
        
        <!-- 登录表单 -->
        <div class="form-section">
          <h2 class="form-title">欢迎回来</h2>
          
          <el-form 
            ref="loginForm" 
            :model="form" 
            :rules="rules"
            class="login-form">
            
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="用户名或邮箱"
                size="large"
                prefix-icon="User">
              </el-input>
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                size="large"
                prefix-icon="Lock"
                show-password>
              </el-input>
            </el-form-item>
            
            <div class="form-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <a href="#" class="forgot-link">忘记密码？</a>
            </div>
            
            <el-button 
              type="primary" 
              class="login-btn high-tech-btn"
              size="large"
              :loading="loading"
              @click="handleLogin">
              登录
            </el-button>
          </el-form>
          
          <!-- 第三方登录 -->
          <div class="social-login">
            <div class="divider">
              <span>或使用第三方登录</span>
            </div>
            
            <div class="social-buttons">
              <el-button class="social-btn github">
                <el-icon><Star /></el-icon>
                GitHub
              </el-button>
              <el-button class="social-btn google">
                <el-icon><Star /></el-icon>
                Google
              </el-button>
              <el-button class="social-btn wechat">
                <el-icon><Star /></el-icon>
                微信
              </el-button>
            </div>
          </div>
          
          <!-- 注册链接 -->
          <div class="register-link">
            还没有账号？ <a href="#" class="register-text">立即注册</a>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 底部信息 -->
    <div class="footer-info">
      <p>© 2024 UI Pilot - 让设计更简单，让开发更高效</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, User, Lock } from '@element-plus/icons-vue'

const router = useRouter()

// 表单数据
const form = reactive({
  username: '',
  password: ''
})

const rememberMe = ref(false)
const loading = ref(false)

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名或邮箱', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ]
}

// 粒子样式
const getParticleStyle = (index: number) => {
  const size = Math.random() * 4 + 1
  const duration = Math.random() * 10 + 5
  const delay = Math.random() * 5
  
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${Math.random() * 100}%`,
    top: `${Math.random() * 100}%`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`,
    background: index % 3 === 0 ? '#00e5ff' : index % 3 === 1 ? '#d400ff' : '#ff00c8'
  }
}

// 登录处理
const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.error('请填写完整的登录信息')
    return
  }
  
  loading.value = true
  
  try {
    // 使用真实的认证API进行登录
    const { useAuthStore } = await import('@/store/auth')
    const authStore = useAuthStore()
    
    await authStore.login({
      username: form.username,
      password: form.password
    })
    
    ElMessage.success('登录成功')
    
    // 跳转到驾驶舱
    router.push('/')
  } catch (error) {
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0a0b18 0%, #1a1b3b 50%, #2a2b5c 100%);
  position: relative;
  overflow: hidden;
}

.particles-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.particle {
  position: absolute;
  border-radius: 50%;
  animation: float 6s ease-in-out infinite;
  opacity: 0.6;
  
  &::before {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 300%;
    height: 300%;
    background: radial-gradient(circle, currentColor 0%, transparent 70%);
    transform: translate(-50%, -50%);
    opacity: 0.3;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  33% {
    transform: translateY(-30px) rotate(120deg);
  }
  66% {
    transform: translateY(15px) rotate(240deg);
  }
}

.login-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  padding: $spacing-xl;
}

.login-card {
  padding: $spacing-xl;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  
  .brand-section {
    text-align: center;
    margin-bottom: $spacing-xl;
    
    .logo {
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: $spacing-md;
      
      .logo-icon {
        width: 48px;
        height: 48px;
        background: $gradient-primary;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: $spacing-sm;
        
        .el-icon {
          font-size: 24px;
          color: white;
        }
      }
      
      .logo-text {
        font-size: $font-size-xxxl;
        font-weight: bold;
        margin: 0;
      }
    }
    
    .brand-desc {
      color: $text-secondary;
      font-size: $font-size-md;
      margin: 0;
    }
  }
  
  .form-section {
    .form-title {
      color: $text-primary;
      text-align: center;
      margin-bottom: $spacing-xl;
      font-size: $font-size-xl;
    }
    
    .login-form {
      :deep(.el-input) {
        .el-input__wrapper {
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid $border-light;
          border-radius: $border-radius;
          box-shadow: none;
          
          &:hover {
            border-color: $neon-blue;
          }
          
          &.is-focus {
            border-color: $neon-blue;
            box-shadow: 0 0 0 1px $neon-blue;
          }
        }
        
        .el-input__inner {
          color: $text-primary;
          
          &::placeholder {
            color: $text-muted;
          }
        }
        
        .el-input__prefix {
          .el-icon {
            color: $neon-blue;
          }
        }
      }
    }
    
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: $spacing-xl;
      
      :deep(.el-checkbox) {
        .el-checkbox__label {
          color: $text-secondary;
        }
        
        .el-checkbox__inner {
          border-color: $border-medium;
          
          &:hover {
            border-color: $neon-blue;
          }
        }
      }
      
      .forgot-link {
        color: $neon-blue;
        text-decoration: none;
        font-size: $font-size-sm;
        
        &:hover {
          color: $neon-purple;
        }
      }
    }
    
    .login-btn {
      width: 100%;
      height: 48px;
      font-size: $font-size-md;
      font-weight: 600;
      margin-bottom: $spacing-xl;
    }
    
    .social-login {
      .divider {
        display: flex;
        align-items: center;
        margin-bottom: $spacing-lg;
        
        &::before, &::after {
          content: '';
          flex: 1;
          height: 1px;
          background: $border-light;
        }
        
        span {
          padding: 0 $spacing-md;
          color: $text-tertiary;
          font-size: $font-size-sm;
        }
      }
      
      .social-buttons {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: $spacing-sm;
        
        .social-btn {
          height: 40px;
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid $border-light;
          color: $text-secondary;
          
          &:hover {
            background: rgba(255, 255, 255, 0.1);
            border-color: $neon-blue;
            color: $neon-blue;
          }
          
          &.github:hover {
            border-color: #333;
            color: #333;
          }
          
          &.google:hover {
            border-color: #db4437;
            color: #db4437;
          }
          
          &.wechat:hover {
            border-color: #07c160;
            color: #07c160;
          }
        }
      }
    }
    
    .register-link {
      text-align: center;
      margin-top: $spacing-xl;
      color: $text-tertiary;
      
      .register-text {
        color: $neon-purple;
        text-decoration: none;
        font-weight: 600;
        
        &:hover {
          color: $neon-pink;
        }
      }
    }
  }
}

.footer-info {
  position: absolute;
  bottom: $spacing-lg;
  left: 0;
  right: 0;
  text-align: center;
  color: $text-muted;
  font-size: $font-size-sm;
  z-index: 1;
}

// 响应式设计
@media (max-width: $breakpoint-sm) {
  .login-container {
    padding: $spacing-md;
    max-width: 100%;
  }
  
  .login-card {
    padding: $spacing-lg;
  }
  
  .social-buttons {
    grid-template-columns: 1fr !important;
  }
}
</style>