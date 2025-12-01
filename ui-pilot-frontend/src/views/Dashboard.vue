<template>
  <div class="dashboard">
    <!-- 3D项目星系 -->
    <div class="project-galaxy">
      <div class="galaxy-container">
        <div class="central-star">
          <div class="star-core"></div>
          <div class="star-glow"></div>
        </div>
        
        <!-- 项目星球 -->
        <div 
          v-for="project in projects" 
          :key="project.id"
          class="project-planet"
          :style="getPlanetStyle(project)"
          @click="selectProject(project)">
          <div class="planet-core"></div>
          <div class="planet-ring"></div>
          <div class="project-info">
            <h4>{{ project.name }}</h4>
            <p>{{ project.description }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷操作区 -->
    <div class="quick-actions">
      <div class="action-grid">
        <div 
          v-for="action in quickActions" 
          :key="action.id"
          class="action-card high-tech-card transform-3d"
          @click="handleAction(action)">
          <div class="action-icon">
            <component :is="action.icon" />
          </div>
          <h3 class="action-title">{{ action.title }}</h3>
          <p class="action-desc">{{ action.description }}</p>
          <div class="action-glow"></div>
        </div>
      </div>
    </div>

    <!-- 数据可视化面板 -->
    <div class="data-panels">
      <div class="panel-grid">
        <!-- 项目统计 -->
        <div class="panel high-tech-card">
          <h3 class="panel-title">项目统计</h3>
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-value neon-text">{{ projectStats.total }}</div>
              <div class="stat-label">总项目数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value neon-text purple">{{ projectStats.active }}</div>
              <div class="stat-label">活跃项目</div>
            </div>
            <div class="stat-item">
              <div class="stat-value neon-text pink">{{ projectStats.recent }}</div>
              <div class="stat-label">最近更新</div>
            </div>
          </div>
        </div>

        <!-- 组件使用热力图 -->
        <div class="panel high-tech-card">
          <h3 class="panel-title">组件使用热力图</h3>
          <div class="heatmap">
            <div 
              v-for="(usage, component) in componentUsage" 
              :key="component"
              class="heatmap-cell"
              :style="{ opacity: usage / 100 }">
              {{ component }}
            </div>
          </div>
        </div>

        <!-- 协作活动流 -->
        <div class="panel high-tech-card">
          <h3 class="panel-title">协作活动</h3>
          <div class="activity-stream">
            <div 
              v-for="activity in activities" 
              :key="activity.id"
              class="activity-item">
              <div class="activity-avatar"></div>
              <div class="activity-content">
                <p>{{ activity.message }}</p>
                <span class="activity-time">{{ activity.time }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 资源推荐 -->
    <div class="resource-recommendations">
      <h2 class="section-title">个性化推荐</h2>
      <div class="resource-grid">
        <div 
          v-for="resource in recommendedResources" 
          :key="resource.id"
          class="resource-card high-tech-card">
          <div class="resource-thumb"></div>
          <div class="resource-info">
            <h4>{{ resource.name }}</h4>
            <p>{{ resource.description }}</p>
            <div class="resource-tags">
              <span v-for="tag in resource.tags" :key="tag" class="tag">{{ tag }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Picture,
  Edit,
  Code
} from '@element-plus/icons-vue'

const router = useRouter()

// 项目数据
const projects = ref([
  { id: 1, name: '电商平台', description: '响应式电商界面', size: 120, color: '#00e5ff', x: 200, y: 150 },
  { id: 2, name: '数据大屏', description: '实时数据可视化', size: 80, color: '#d400ff', x: 400, y: 300 },
  { id: 3, name: '管理后台', description: '企业级管理系统', size: 100, color: '#ff00c8', x: 150, y: 400 },
  { id: 4, name: '移动应用', description: '移动端UI设计', size: 60, color: '#00ff88', x: 500, y: 200 }
])

// 快捷操作
const quickActions = ref([
  {
    id: 1,
    title: '拖拽设计',
    description: '通过拖拽组件快速构建界面',
    icon: Edit,
    route: '/studio'
  },
  {
      id: 2,
      title: 'AI文字生成',
      description: '用文字描述生成精美界面',
      icon: Star,
      route: '/ai-creative'
    },
  {
    id: 3,
    title: '图片转UI',
    description: '上传图片智能转换为可编辑界面',
    icon: Picture,
    route: '/ai-creative'
  },
  {
    id: 4,
    title: '代码导出',
    description: '多框架代码一键导出',
    icon: Code,
    route: '/code-lab'
  }
])

// 统计数据
const projectStats = ref({
  total: 12,
  active: 8,
  recent: 4
})

// 组件使用情况
const componentUsage = ref({
  'Button': 85,
  'Card': 92,
  'Form': 78,
  'Table': 65,
  'Modal': 45,
  'Chart': 38
})

// 协作活动
const activities = ref([
  { id: 1, message: '张三更新了电商项目的主页设计', time: '2分钟前' },
  { id: 2, message: '李四评论了数据大屏项目', time: '15分钟前' },
  { id: 3, message: '王五创建了新的移动应用项目', time: '1小时前' }
])

// 推荐资源
const recommendedResources = ref([
  {
    id: 1,
    name: '电商组件库',
    description: '专为电商场景优化的组件集合',
    tags: ['电商', '组件', '推荐']
  },
  {
    id: 2,
    name: '数据可视化模板',
    description: '包含多种图表和仪表盘模板',
    tags: ['数据', '图表', '模板']
  }
])

// 方法
const getPlanetStyle = (project: any) => {
  return {
    width: `${project.size}px`,
    height: `${project.size}px`,
    left: `${project.x}px`,
    top: `${project.y}px`,
    background: `radial-gradient(circle, ${project.color} 0%, transparent 70%)`
  }
}

const selectProject = (project: any) => {
  console.log('选择项目:', project)
  router.push('/studio')
}

const handleAction = (action: any) => {
  router.push(action.route)
}

onMounted(() => {
  // 初始化3D效果和动画
  init3DEffects()
})

const init3DEffects = () => {
  // 初始化粒子系统和3D动画
  console.log('初始化3D效果')
}
</script>

<style lang="scss" scoped>
.dashboard {
  height: 100vh;
  padding: $spacing-xl;
  overflow-y: auto;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 50%, $tertiary-bg 100%);
}

.project-galaxy {
  height: 400px;
  position: relative;
  margin-bottom: $spacing-xl;
  
  .galaxy-container {
    position: relative;
    width: 100%;
    height: 100%;
  }
  
  .central-star {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    
    .star-core {
      width: 80px;
      height: 80px;
      background: $gradient-primary;
      border-radius: 50%;
      animation: pulse-glow 3s ease-in-out infinite;
    }
    
    .star-glow {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 200px;
      height: 200px;
      background: radial-gradient(circle, $neon-blue 0%, transparent 70%);
      opacity: 0.3;
      border-radius: 50%;
    }
  }
  
  .project-planet {
    position: absolute;
    border-radius: 50%;
    cursor: pointer;
    transition: all $transition-normal;
    
    &:hover {
      transform: scale(1.2);
      z-index: 10;
      
      .project-info {
        opacity: 1;
        transform: translateY(-100%) scale(1);
      }
    }
    
    .planet-core {
      width: 100%;
      height: 100%;
      border-radius: 50%;
      background: inherit;
      box-shadow: 0 0 20px currentColor;
    }
    
    .planet-ring {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%) rotate(45deg);
      width: 150%;
      height: 10%;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 50%;
    }
    
    .project-info {
      position: absolute;
      bottom: 100%;
      left: 50%;
      transform: translateX(-50%) scale(0.8);
      background: rgba(26, 27, 59, 0.95);
      padding: $spacing-sm;
      border-radius: $border-radius;
      opacity: 0;
      transition: all $transition-normal;
      white-space: nowrap;
      
      h4 {
        color: $neon-blue;
        margin-bottom: $spacing-xs;
      }
      
      p {
        color: $text-secondary;
        font-size: $font-size-sm;
      }
    }
  }
}

.quick-actions {
  margin-bottom: $spacing-xl;
  
  .action-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
    gap: $spacing-lg;
  }
  
  .action-card {
    padding: $spacing-lg;
    text-align: center;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    
    .action-icon {
      font-size: 48px;
      margin-bottom: $spacing-md;
      color: $neon-blue;
    }
    
    .action-title {
      font-size: $font-size-lg;
      margin-bottom: $spacing-sm;
      color: $text-primary;
    }
    
    .action-desc {
      color: $text-tertiary;
      line-height: 1.5;
    }
    
    .action-glow {
      position: absolute;
      top: 0;
      left: -100%;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, transparent, rgba(0, 229, 255, 0.1), transparent);
      transition: left 0.5s;
    }
    
    &:hover .action-glow {
      left: 100%;
    }
  }
}

.data-panels {
  margin-bottom: $spacing-xl;
  
  .panel-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
    gap: $spacing-lg;
  }
  
  .panel {
    padding: $spacing-lg;
    
    .panel-title {
      color: $neon-blue;
      margin-bottom: $spacing-md;
      font-size: $font-size-lg;
    }
  }
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-md;
    
    .stat-item {
      text-align: center;
      
      .stat-value {
        font-size: $font-size-xxxl;
        font-weight: bold;
        margin-bottom: $spacing-xs;
      }
      
      .stat-label {
        color: $text-tertiary;
        font-size: $font-size-sm;
      }
    }
  }
  
  .heatmap {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-sm;
    
    .heatmap-cell {
      padding: $spacing-sm;
      background: $neon-blue;
      border-radius: $border-radius-sm;
      text-align: center;
      font-size: $font-size-xs;
      color: $primary-bg;
      font-weight: bold;
    }
  }
  
  .activity-stream {
    .activity-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: $spacing-md;
      
      .activity-avatar {
        width: 32px;
        height: 32px;
        background: $gradient-primary;
        border-radius: 50%;
        margin-right: $spacing-sm;
      }
      
      .activity-content {
        flex: 1;
        
        p {
          color: $text-secondary;
          margin-bottom: $spacing-xs;
        }
        
        .activity-time {
          color: $text-muted;
          font-size: $font-size-xs;
        }
      }
    }
  }
}

.resource-recommendations {
  .section-title {
    color: $neon-purple;
    margin-bottom: $spacing-lg;
    font-size: $font-size-xl;
  }
  
  .resource-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: $spacing-lg;
  }
  
  .resource-card {
    padding: $spacing-md;
    
    .resource-thumb {
      height: 120px;
      background: $gradient-primary;
      border-radius: $border-radius;
      margin-bottom: $spacing-md;
    }
    
    .resource-info {
      h4 {
        color: $text-primary;
        margin-bottom: $spacing-sm;
      }
      
      p {
        color: $text-tertiary;
        font-size: $font-size-sm;
        margin-bottom: $spacing-md;
      }
    }
    
    .resource-tags {
      .tag {
        display: inline-block;
        padding: 2px 8px;
        background: rgba(0, 229, 255, 0.2);
        color: $neon-blue;
        border-radius: 12px;
        font-size: $font-size-xs;
        margin-right: $spacing-xs;
      }
    }
  }
}
</style>