<template>
  <div class="profile">
    <!-- 顶部用户信息 -->
    <div class="profile-header high-tech-card">
      <div class="header-content">
        <!-- 用户头像和基本信息 -->
        <div class="user-info">
          <div class="avatar-section">
            <div class="avatar-wrapper">
              <el-avatar :size="120" :src="userInfo.avatar" :alt="userInfo.name">
                <el-icon :size="48"><User /></el-icon>
              </el-avatar>
              <div class="avatar-actions">
                <el-button :icon="Camera" circle @click="changeAvatar"></el-button>
                <el-button :icon="Edit" circle @click="editProfile"></el-button>
              </div>
            </div>
            
            <div class="user-details">
              <h1 class="user-name">{{ userInfo.name }}</h1>
              <p class="user-bio">{{ userInfo.bio || '这个人很懒，什么都没有留下' }}</p>
              
              <div class="user-stats">
                <div class="stat-item">
                  <span class="stat-value">{{ userStats.projects }}</span>
                  <span class="stat-label">项目</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ userStats.components }}</span>
                  <span class="stat-label">组件</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ userStats.followers }}</span>
                  <span class="stat-label">关注者</span>
                </div>
                <div class="stat-item">
                  <span class="stat-value">{{ userStats.following }}</span>
                  <span class="stat-label">关注中</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 用户标签 -->
          <div class="user-tags">
            <el-tag 
              v-for="tag in userInfo.tags" 
              :key="tag"
              type="info"
              size="small">
              {{ tag }}
            </el-tag>
            <el-button :icon="Plus" text @click="addTag">添加标签</el-button>
          </div>
        </div>
        
        <!-- 用户操作按钮 -->
        <div class="user-actions">
          <el-button :icon="Message" @click="sendMessage">发消息</el-button>
          <el-button 
            :icon="userInfo.isFollowing ? 'StarFilled' : 'Star'"
            :type="userInfo.isFollowing ? 'primary' : 'default'"
            @click="toggleFollow">
            {{ userInfo.isFollowing ? '已关注' : '关注' }}
          </el-button>
          <el-button :icon="Share" @click="shareProfile">分享</el-button>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="profile-content">
      <!-- 左侧导航 -->
      <div class="profile-nav high-tech-card">
        <el-menu
          :default-active="activeTab"
          class="profile-menu"
          @select="handleMenuSelect">
          
          <el-menu-item index="overview">
            <el-icon><DataBoard /></el-icon>
            <span>个人总览</span>
          </el-menu-item>
          
          <el-menu-item index="projects">
            <el-icon><FolderOpened /></el-icon>
            <span>我的项目</span>
          </el-menu-item>
          
          <el-menu-item index="components">
            <el-icon><Grid /></el-icon>
            <span>我的组件</span>
          </el-menu-item>
          
          <el-menu-item index="favorites">
            <el-icon><Star /></el-icon>
            <span>收藏内容</span>
          </el-menu-item>
          
          <el-menu-item index="activity">
            <el-icon><Clock /></el-icon>
            <span>活动记录</span>
          </el-menu-item>
          
          <el-menu-item index="settings">
            <el-icon><Setting /></el-icon>
            <span>账户设置</span>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 右侧内容区域 -->
      <div class="profile-main">
        <!-- 个人总览 -->
        <div v-if="activeTab === 'overview'" class="overview-section">
          <!-- 数据统计卡片 -->
          <div class="stats-cards">
            <div class="stat-card high-tech-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#409eff"><FolderOpened /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalProjects }}</div>
                <div class="stat-label">总项目数</div>
              </div>
            </div>
            
            <div class="stat-card high-tech-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#67c23a"><Grid /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalComponents }}</div>
                <div class="stat-label">总组件数</div>
              </div>
            </div>
            
            <div class="stat-card high-tech-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#e6a23c"><Download /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalDownloads }}</div>
                <div class="stat-label">总下载量</div>
              </div>
            </div>
            
            <div class="stat-card high-tech-card">
              <div class="stat-icon">
                <el-icon :size="32" color="#f56c6c"><Star /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalLikes }}</div>
                <div class="stat-label">总点赞数</div>
              </div>
            </div>
          </div>

          <!-- 最近项目 -->
          <div class="recent-projects high-tech-card">
            <div class="section-header">
              <h3>最近项目</h3>
              <el-button :icon="Plus" text @click="createNewProject">新建项目</el-button>
            </div>
            
            <div class="projects-grid">
              <div 
                v-for="project in recentProjects" 
                :key="project.id"
                class="project-card"
                @click="openProject(project)">
                
                <div class="project-cover">
                  <img :src="project.cover" :alt="project.name" />
                  <div class="project-actions">
                    <el-button :icon="Edit" circle size="small"></el-button>
                    <el-button :icon="Share" circle size="small"></el-button>
                  </div>
                </div>
                
                <div class="project-info">
                  <h4 class="project-name">{{ project.name }}</h4>
                  <p class="project-desc">{{ project.description }}</p>
                  
                  <div class="project-meta">
                    <span class="project-time">{{ project.updateTime }}</span>
                    <div class="project-stats">
                      <span class="stat">
                        <el-icon><View /></el-icon>
                        {{ project.views }}
                      </span>
                      <span class="stat">
                        <el-icon><Star /></el-icon>
                        {{ project.likes }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 活跃度图表 -->
          <div class="activity-chart high-tech-card">
            <div class="section-header">
              <h3>活跃度统计</h3>
              <el-select v-model="activityRange" size="small">
                <el-option label="最近7天" value="7d"></el-option>
                <el-option label="最近30天" value="30d"></el-option>
                <el-option label="最近90天" value="90d"></el-option>
              </el-select>
            </div>
            
            <div class="chart-container">
              <!-- 这里可以放置图表组件 -->
              <div class="chart-placeholder">
                <el-icon :size="48" color="#666"><DataAnalysis /></el-icon>
                <p>活跃度图表</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 我的项目 -->
        <div v-else-if="activeTab === 'projects'" class="projects-section">
          <div class="section-header">
            <h2>我的项目</h2>
            <div class="section-actions">
              <el-input
                v-model="projectSearch"
                placeholder="搜索项目..."
                :prefix-icon="Search"
                style="width: 200px;">
              </el-input>
              <el-button :icon="Plus" type="primary" @click="createNewProject">
                新建项目
              </el-button>
            </div>
          </div>
          
          <div class="projects-tabs">
            <el-tabs v-model="projectTab">
              <el-tab-pane label="全部项目" name="all">
                <ProjectList :projects="allProjects" />
              </el-tab-pane>
              <el-tab-pane label="公开项目" name="public">
                <ProjectList :projects="publicProjects" />
              </el-tab-pane>
              <el-tab-pane label="私密项目" name="private">
                <ProjectList :projects="privateProjects" />
              </el-tab-pane>
              <el-tab-pane label="协作项目" name="collaboration">
                <ProjectList :projects="collaborationProjects" />
              </el-tab-pane>
            </el-tabs>
          </div>
        </div>

        <!-- 我的组件 -->
        <div v-else-if="activeTab === 'components'" class="components-section">
          <div class="section-header">
            <h2>我的组件</h2>
            <div class="section-actions">
              <el-input
                v-model="componentSearch"
                placeholder="搜索组件..."
                :prefix-icon="Search"
                style="width: 200px;">
              </el-input>
              <el-button :icon="Plus" type="primary" @click="createNewComponent">
                新建组件
              </el-button>
            </div>
          </div>
          
          <div class="components-tabs">
            <el-tabs v-model="componentTab">
              <el-tab-pane label="全部组件" name="all">
                <ComponentList :components="allComponents" />
              </el-tab-pane>
              <el-tab-pane label="公开组件" name="public">
                <ComponentList :components="publicComponents" />
              </el-tab-pane>
              <el-tab-pane label="私密组件" name="private">
                <ComponentList :components="privateComponents" />
              </el-tab-pane>
              <el-tab-pane label="热门组件" name="popular">
                <ComponentList :components="popularComponents" />
              </el-tab-pane>
            </el-tabs>
          </div>
        </div>

        <!-- 收藏内容 -->
        <div v-else-if="activeTab === 'favorites'" class="favorites-section">
          <div class="section-header">
            <h2>收藏内容</h2>
            <el-input
              v-model="favoriteSearch"
              placeholder="搜索收藏..."
              :prefix-icon="Search"
              style="width: 200px;">
            </el-input>
          </div>
          
          <div class="favorites-tabs">
            <el-tabs v-model="favoriteTab">
              <el-tab-pane label="项目收藏" name="projects">
                <ProjectList :projects="favoriteProjects" />
              </el-tab-pane>
              <el-tab-pane label="组件收藏" name="components">
                <ComponentList :components="favoriteComponents" />
              </el-tab-pane>
              <el-tab-pane label="用户收藏" name="users">
                <UserList :users="favoriteUsers" />
              </el-tab-pane>
            </el-tabs>
          </div>
        </div>

        <!-- 活动记录 -->
        <div v-else-if="activeTab === 'activity'" class="activity-section">
          <div class="section-header">
            <h2>活动记录</h2>
            <el-select v-model="activityFilter" placeholder="筛选活动类型">
              <el-option label="全部活动" value="all"></el-option>
              <el-option label="项目相关" value="projects"></el-option>
              <el-option label="组件相关" value="components"></el-option>
              <el-option label="社交互动" value="social"></el-option>
            </el-select>
          </div>
          
          <div class="activity-timeline">
            <el-timeline>
              <el-timeline-item
                v-for="activity in activities"
                :key="activity.id"
                :timestamp="activity.time"
                :type="activity.type">
                
                <div class="activity-item">
                  <div class="activity-icon">
                    <el-icon :size="20">
                      <component :is="activity.icon" />
                    </el-icon>
                  </div>
                  
                  <div class="activity-content">
                    <p class="activity-text">{{ activity.text }}</p>
                    <div class="activity-meta">
                      <span class="activity-target">{{ activity.target }}</span>
                      <span class="activity-detail">{{ activity.detail }}</span>
                    </div>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>

        <!-- 账户设置 -->
        <div v-else-if="activeTab === 'settings'" class="settings-section">
          <div class="section-header">
            <h2>账户设置</h2>
          </div>
          
          <el-tabs v-model="settingsTab">
            <el-tab-pane label="基本信息" name="basic">
              <ProfileSettings :user-info="userInfo" @update="updateProfile" />
            </el-tab-pane>
            
            <el-tab-pane label="安全设置" name="security">
              <SecuritySettings />
            </el-tab-pane>
            
            <el-tab-pane label="通知设置" name="notifications">
              <NotificationSettings />
            </el-tab-pane>
            
            <el-tab-pane label="隐私设置" name="privacy">
              <PrivacySettings />
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>

    <!-- 编辑个人资料模态框 -->
    <el-dialog v-model="showEditDialog" title="编辑个人资料" width="600px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.name" placeholder="请输入用户名"></el-input>
        </el-form-item>
        
        <el-form-item label="个人简介">
          <el-input
            v-model="editForm.bio"
            type="textarea"
            :rows="3"
            placeholder="请输入个人简介">
          </el-input>
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱地址"></el-input>
        </el-form-item>
        
        <el-form-item label="电话">
          <el-input v-model="editForm.phone" placeholder="请输入电话号码"></el-input>
        </el-form-item>
        
        <el-form-item label="位置">
          <el-input v-model="editForm.location" placeholder="请输入所在位置"></el-input>
        </el-form-item>
        
        <el-form-item label="个人网站">
          <el-input v-model="editForm.website" placeholder="请输入个人网站"></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User, Camera, Edit, Plus, Message, Star, StarFilled, Share,
  DataBoard, FolderOpened, Grid, Clock, Setting, Search,
  View, Download, DataAnalysis
} from '@element-plus/icons-vue'

// 当前激活的标签页
const activeTab = ref('overview')

// 用户信息
const userInfo = reactive({
  id: '1',
  name: '设计师小明',
  avatar: '',
  bio: '专注于UI/UX设计，热爱前端开发',
  email: 'designer@example.com',
  phone: '+86 138****5678',
  location: '北京',
  website: 'https://portfolio.example.com',
  tags: ['UI设计', '前端开发', 'Vue.js', 'React'],
  isFollowing: false,
  joinDate: '2023-01-15'
})

// 用户统计数据
const userStats = reactive({
  projects: 12,
  components: 45,
  followers: 128,
  following: 56
})

// 总览统计数据
const overviewStats = reactive({
  totalProjects: 12,
  totalComponents: 45,
  totalDownloads: 2345,
  totalLikes: 567
})

// 最近项目
const recentProjects = ref([
  {
    id: 1,
    name: '电商后台管理系统',
    description: '基于Vue3的电商后台管理系统设计',
    cover: '',
    updateTime: '2小时前',
    views: 234,
    likes: 45
  },
  {
    id: 2,
    name: '移动端音乐App',
    description: '现代化的音乐播放应用界面设计',
    cover: '',
    updateTime: '1天前',
    views: 156,
    likes: 32
  },
  {
    id: 3,
    name: '数据可视化平台',
    description: '企业级数据可视化分析平台',
    cover: '',
    updateTime: '3天前',
    views: 89,
    likes: 12
  }
])

// 活动记录
const activities = ref([
  {
    id: 1,
    type: 'primary',
    icon: 'Plus',
    text: '创建了新项目',
    target: '电商后台管理系统',
    detail: '项目描述：基于Vue3的电商后台管理系统设计',
    time: '2024-01-15 14:30'
  },
  {
    id: 2,
    type: 'success',
    icon: 'Download',
    text: '组件被下载',
    target: '数据表格组件',
    detail: '下载次数：15次',
    time: '2024-01-15 10:20'
  },
  {
    id: 3,
    type: 'warning',
    icon: 'Star',
    text: '收到点赞',
    target: '移动端音乐App项目',
    detail: '来自用户：设计达人',
    time: '2024-01-14 16:45'
  }
])

// 搜索和筛选
const projectSearch = ref('')
const componentSearch = ref('')
const favoriteSearch = ref('')
const activityFilter = ref('all')
const activityRange = ref('7d')

// 标签页状态
const projectTab = ref('all')
const componentTab = ref('all')
const favoriteTab = ref('projects')
const settingsTab = ref('basic')

// 编辑模态框
const showEditDialog = ref(false)
const editForm = reactive({ ...userInfo })

// 计算属性
const allProjects = computed(() => {
  // 过滤逻辑
  return recentProjects.value
})

const publicProjects = computed(() => {
  return recentProjects.value.filter(p => p.id % 2 === 0)
})

const privateProjects = computed(() => {
  return recentProjects.value.filter(p => p.id % 2 !== 0)
})

const collaborationProjects = computed(() => {
  return recentProjects.value.filter(p => p.id > 1)
})

const allComponents = computed(() => {
  return [] // 组件数据
})

const publicComponents = computed(() => {
  return []
})

const privateComponents = computed(() => {
  return []
})

const popularComponents = computed(() => {
  return []
})

const favoriteProjects = computed(() => {
  return recentProjects.value.slice(0, 2)
})

const favoriteComponents = computed(() => {
  return []
})

const favoriteUsers = computed(() => {
  return []
})

// 方法
const handleMenuSelect = (index: string) => {
  activeTab.value = index
}

const changeAvatar = () => {
  ElMessage.info('更换头像功能开发中...')
}

const editProfile = () => {
  Object.assign(editForm, userInfo)
  showEditDialog.value = true
}

const saveProfile = () => {
  Object.assign(userInfo, editForm)
  showEditDialog.value = false
  ElMessage.success('个人资料已更新')
}

const addTag = () => {
  ElMessage.info('添加标签功能开发中...')
}

const sendMessage = () => {
  ElMessage.info('发送消息功能开发中...')
}

const toggleFollow = () => {
  userInfo.isFollowing = !userInfo.isFollowing
  ElMessage.success(userInfo.isFollowing ? '关注成功' : '已取消关注')
}

const shareProfile = () => {
  ElMessage.info('分享功能开发中...')
}

const createNewProject = () => {
  ElMessage.info('创建新项目功能开发中...')
}

const openProject = (project: any) => {
  ElMessage.info(`打开项目：${project.name}`)
}

const createNewComponent = () => {
  ElMessage.info('创建新组件功能开发中...')
}

const updateProfile = (newInfo: any) => {
  Object.assign(userInfo, newInfo)
  ElMessage.success('个人资料已更新')
}

// 组件导入（需要创建这些组件）
// import ProjectList from '@/components/profile/ProjectList.vue'
// import ComponentList from '@/components/profile/ComponentList.vue'
// import UserList from '@/components/profile/UserList.vue'
// import ProfileSettings from '@/components/profile/ProfileSettings.vue'
// import SecuritySettings from '@/components/profile/SecuritySettings.vue'
// import NotificationSettings from '@/components/profile/NotificationSettings.vue'
// import PrivacySettings from '@/components/profile/PrivacySettings.vue'

// 初始化
onMounted(() => {
  // 加载用户数据
  console.log('加载用户个人中心数据')
})
</script>

<style lang="scss" scoped>
.profile {
  min-height: 100vh;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 100%);
  padding: $spacing-xl;
}

.profile-header {
  margin-bottom: $spacing-xl;
  
  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    padding: $spacing-xl;
  }
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: $spacing-lg;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: $spacing-xl;
}

.avatar-wrapper {
  position: relative;
  
  .avatar-actions {
    position: absolute;
    bottom: -10px;
    right: -10px;
    display: flex;
    gap: $spacing-xs;
  }
}

.user-details {
  flex: 1;
  
  .user-name {
    color: $text-primary;
    font-size: $font-size-xxl;
    margin: 0 0 $spacing-sm 0;
  }
  
  .user-bio {
    color: $text-secondary;
    margin: 0 0 $spacing-lg 0;
    max-width: 400px;
  }
}

.user-stats {
  display: flex;
  gap: $spacing-xl;
  
  .stat-item {
    text-align: center;
    
    .stat-value {
      display: block;
      font-size: $font-size-xl;
      font-weight: bold;
      color: $text-primary;
    }
    
    .stat-label {
      color: $text-tertiary;
      font-size: $font-size-sm;
    }
  }
}

.user-tags {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  flex-wrap: wrap;
}

.user-actions {
  display: flex;
  gap: $spacing-md;
}

.profile-content {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: $spacing-xl;
}

.profile-nav {
  .profile-menu {
    border: none;
    
    :deep(.el-menu-item) {
      height: 50px;
      line-height: 50px;
      margin: $spacing-xs 0;
      border-radius: $border-radius-md;
      
      &.is-active {
        background: rgba($neon-blue, 0.1);
        color: $neon-blue;
      }
    }
  }
}

.profile-main {
  min-height: 600px;
}

.overview-section {
  display: flex;
  flex-direction: column;
  gap: $spacing-xl;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-lg;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: $spacing-lg;
  
  .stat-icon {
    margin-right: $spacing-md;
  }
  
  .stat-content {
    .stat-number {
      font-size: $font-size-xxl;
      font-weight: bold;
      color: $text-primary;
      line-height: 1;
    }
    
    .stat-label {
      color: $text-tertiary;
      font-size: $font-size-sm;
      margin-top: $spacing-xs;
    }
  }
}

.recent-projects,
.activity-chart {
  padding: $spacing-xl;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-lg;
  
  h3 {
    color: $text-primary;
    margin: 0;
  }
}

.projects-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: $spacing-lg;
}

.project-card {
  border: 1px solid $border-light;
  border-radius: $border-radius-lg;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  }
  
  .project-cover {
    position: relative;
    height: 160px;
    background: $secondary-bg;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .project-actions {
      position: absolute;
      top: $spacing-sm;
      right: $spacing-sm;
      display: none;
      gap: $spacing-xs;
    }
    
    &:hover .project-actions {
      display: flex;
    }
  }
  
  .project-info {
    padding: $spacing-md;
    
    .project-name {
      color: $text-primary;
      margin: 0 0 $spacing-xs 0;
      font-size: $font-size-md;
    }
    
    .project-desc {
      color: $text-secondary;
      margin: 0 0 $spacing-md 0;
      font-size: $font-size-sm;
      line-height: 1.4;
    }
    
    .project-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .project-time {
        color: $text-tertiary;
        font-size: $font-size-xs;
      }
      
      .project-stats {
        display: flex;
        gap: $spacing-md;
        
        .stat {
          display: flex;
          align-items: center;
          gap: $spacing-xs;
          color: $text-tertiary;
          font-size: $font-size-xs;
        }
      }
    }
  }
}

.chart-container {
  height: 200px;
  
  .chart-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    color: $text-tertiary;
  }
}

.activity-timeline {
  padding: $spacing-lg;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: $spacing-md;
  
  .activity-icon {
    flex-shrink: 0;
    width: 32px;
    height: 32px;
    border-radius: 50%;
    background: rgba($neon-blue, 0.1);
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .activity-content {
    flex: 1;
    
    .activity-text {
      color: $text-primary;
      margin: 0 0 $spacing-xs 0;
    }
    
    .activity-meta {
      display: flex;
      gap: $spacing-md;
      
      .activity-target {
        color: $neon-blue;
        font-size: $font-size-sm;
      }
      
      .activity-detail {
        color: $text-tertiary;
        font-size: $font-size-xs;
      }
    }
  }
}

.section-actions {
  display: flex;
  gap: $spacing-md;
  align-items: center;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .projects-grid {
    grid-template-columns: 1fr;
  }
  
  .profile-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .profile {
    padding: $spacing-md;
  }
  
  .profile-header .header-content {
    flex-direction: column;
    gap: $spacing-lg;
  }
  
  .avatar-section {
    flex-direction: column;
    text-align: center;
  }
  
  .user-stats {
    justify-content: center;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .section-actions {
    flex-direction: column;
    align-items: stretch;
  }
}

// 动画效果
.profile {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 加载状态
.loading {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  
  .loading-text {
    color: $text-tertiary;
    margin-left: $spacing-md;
  }
}

// 空状态
.empty-state {
  text-align: center;
  padding: $spacing-xxl $spacing-xl;
  color: $text-tertiary;
  
  .empty-icon {
    font-size: 48px;
    margin-bottom: $spacing-md;
  }
  
  .empty-text {
    margin-bottom: $spacing-lg;
  }
}

// 响应式设计增强
.high-tech-card {
  @media (max-width: 768px) {
    padding: $spacing-md !important;
  }
}

// 滚动条样式优化
:deep(.el-tabs__content) {
  max-height: 600px;
  overflow-y: auto;
  
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba(255, 255, 255, 0.1);
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.3);
    border-radius: 3px;
    
    &:hover {
      background: rgba(255, 255, 255, 0.5);
    }
  }
}

// 主题适配
@media (prefers-color-scheme: dark) {
  .profile {
    background: linear-gradient(135deg, #1a1a1a 0%, #2d2d2d 100%);
  }
  
  .project-card {
    border-color: #444;
    
    &:hover {
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
    }
  }
}

// 打印样式优化
@media print {
  .profile-header,
  .profile-nav,
  .user-actions {
    display: none;
  }
  
  .profile-content {
    grid-template-columns: 1fr;
  }
  
  .high-tech-card {
    box-shadow: none !important;
    border: 1px solid #ccc !important;
  }
}
</style>