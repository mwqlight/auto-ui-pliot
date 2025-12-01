<template>
  <div class="component-market">
    <!-- 顶部搜索和筛选 -->
    <div class="market-header">
      <div class="header-content">
        <div class="header-top">
          <h1 class="market-title">组件市场</h1>
          <div class="header-actions">
            <el-button class="collaboration-btn" @click="showCollaborationPanel">
              <el-icon><User /></el-icon>
              协作管理
            </el-button>
            <el-button class="upload-btn high-tech-btn" @click="showUploadDialog">
              <el-icon><Upload /></el-icon>
              上传组件
            </el-button>
          </div>
        </div>
        
        <p class="market-subtitle">发现和下载高质量的UI组件，支持团队协作开发</p>
        
        <div class="search-filters">
          <!-- 搜索框 -->
          <div class="search-box">
            <el-input
              v-model="searchQuery"
              placeholder="搜索组件..."
              prefix-icon="Search"
              clearable>
            </el-input>
          </div>
          
          <!-- 筛选器 -->
          <div class="filter-controls">
            <el-select v-model="selectedCategory" placeholder="全部分类" clearable>
              <el-option label="布局组件" value="layout"></el-option>
              <el-option label="表单组件" value="form"></el-option>
              <el-option label="数据展示" value="data"></el-option>
              <el-option label="导航组件" value="navigation"></el-option>
              <el-option label="反馈组件" value="feedback"></el-option>
            </el-select>
            
            <el-select v-model="selectedFramework" placeholder="全框架" clearable>
              <el-option label="Vue 3" value="vue3"></el-option>
              <el-option label="React" value="react"></el-option>
              <el-option label="Angular" value="angular"></el-option>
            </el-select>
            
            <el-select v-model="sortBy" placeholder="排序方式">
              <el-option label="最新发布" value="latest"></el-option>
              <el-option label="最多下载" value="popular"></el-option>
              <el-option label="最高评分" value="rating"></el-option>
            </el-select>
            
            <el-select v-model="collaborationFilter" placeholder="协作状态" clearable>
              <el-option label="我的组件" value="my"></el-option>
              <el-option label="团队组件" value="team"></el-option>
              <el-option label="公开组件" value="public"></el-option>
            </el-select>
          </div>
        </div>
      </div>
    </div>

    <!-- 组件网格 -->
    <div class="market-content">
      <div class="components-grid">
        <div 
          v-for="component in filteredComponents" 
          :key="component.id"
          class="component-card"
          @click="viewComponentDetail(component)">
          
          <!-- 组件预览图 -->
          <div class="component-preview">
            <div class="preview-image">
              <div class="image-placeholder" :style="{ background: component.gradient }">
                <el-icon size="48" :color="component.iconColor">
                  <component :is="component.icon" />
                </el-icon>
              </div>
            </div>
            
            <!-- 组件标签 -->
            <div class="component-tags">
              <el-tag size="small" class="category-tag">{{ getCategoryLabel(component.category) }}</el-tag>
              <el-tag size="small" class="framework-tag">{{ component.framework }}</el-tag>
            </div>
            
            <!-- 组件信息 -->
            <div class="component-info">
              <h3 class="component-name">{{ component.name }}</h3>
              <p class="component-desc">{{ component.description }}</p>
              
              <!-- 组件统计 -->
              <div class="component-stats">
                <div class="stat">
                  <el-icon><Download /></el-icon>
                  <span>{{ component.downloads }}次下载</span>
                </div>
                <div class="stat">
                  <el-icon><Star /></el-icon>
                  <span>{{ component.rating }}</span>
                </div>
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="component-actions">
              <el-button 
                class="preview-btn" 
                size="small"
                @click.stop="previewComponent(component)">
                <el-icon><View /></el-icon>
                预览
              </el-button>
              <el-button 
                class="download-btn high-tech-btn" 
                size="small"
                @click.stop="downloadComponent(component)">
                <el-icon><Download /></el-icon>
                下载
              </el-button>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-if="filteredComponents.length === 0" class="empty-state">
        <div class="empty-content">
          <el-icon size="80" class="empty-icon"><Box /></el-icon>
          <h3>未找到匹配的组件</h3>
          <p>尝试调整搜索条件或筛选器</p>
          <el-button class="reset-btn" @click="resetFilters">重置筛选</el-button>
        </div>
      </div>
    </div>

    <!-- 组件详情模态框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="selectedComponent?.name"
      width="80%"
      custom-class="component-detail-dialog">
      
      <div v-if="selectedComponent" class="component-detail">
        <!-- 详情头部 -->
        <div class="detail-header">
          <div class="detail-preview">
            <div class="large-preview" :style="{ background: selectedComponent.gradient }">
              <el-icon size="64" :color="selectedComponent.iconColor">
                <component :is="selectedComponent.icon" />
              </el-icon>
            </div>
          </div>
          
          <div class="detail-info">
            <h2>{{ selectedComponent.name }}</h2>
            <p class="detail-desc">{{ selectedComponent.description }}</p>
            
            <div class="detail-meta">
              <div class="meta-item">
                <span class="meta-label">作者：</span>
                <span class="meta-value">{{ selectedComponent.author }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">版本：</span>
                <span class="meta-value">{{ selectedComponent.version }}</span>
              </div>
              <div class="meta-item">
                <span class="meta-label">更新时间：</span>
                <span class="meta-value">{{ selectedComponent.updateTime }}</span>
              </div>
            </div>
            
            <div class="detail-tags">
              <el-tag>{{ getCategoryLabel(selectedComponent.category) }}</el-tag>
              <el-tag type="success">{{ selectedComponent.framework }}</el-tag>
              <el-tag type="warning" v-if="selectedComponent.free">免费</el-tag>
              <el-tag type="danger" v-else>付费</el-tag>
            </div>
            
            <div class="detail-stats">
              <div class="stat-item">
                <span class="stat-number">{{ selectedComponent.downloads }}</span>
                <span class="stat-label">下载量</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ selectedComponent.rating }}</span>
                <span class="stat-label">评分</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ selectedComponent.comments }}</span>
                <span class="stat-label">评论</span>
              </div>
            </div>
            
            <div class="detail-actions">
              <el-button class="preview-large-btn" @click="previewInStudio(selectedComponent)">
                <el-icon><Star /></el-icon>
                在工作室预览
              </el-button>
              <el-button class="download-large-btn high-tech-btn" @click="downloadComponent(selectedComponent)">
                <el-icon><Download /></el-icon>
                下载组件
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 详情内容 -->
        <div class="detail-content">
          <el-tabs v-model="activeDetailTab">
            <el-tab-pane label="组件预览" name="preview">
              <div class="preview-section">
                <div class="preview-container">
                  <!-- 这里应该显示组件的实际预览 -->
                  <div class="preview-placeholder">
                    <el-icon size="48"><View /></el-icon>
                    <p>组件预览区域</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="使用说明" name="usage">
              <div class="usage-section">
                <h4>安装方式</h4>
                <pre class="code-block"><code>{{ selectedComponent.installCode }}</code></pre>
                
                <h4>基本用法</h4>
                <pre class="code-block"><code>{{ selectedComponent.usageCode }}</code></pre>
                
                <h4>API文档</h4>
                <div class="api-table">
                  <el-table :data="selectedComponent.apiDocs" style="width: 100%">
                    <el-table-column prop="name" label="属性名" width="150"></el-table-column>
                    <el-table-column prop="type" label="类型" width="120"></el-table-column>
                    <el-table-column prop="default" label="默认值" width="120"></el-table-column>
                    <el-table-column prop="description" label="说明"></el-table-column>
                  </el-table>
                </div>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="用户评价" name="reviews">
              <div class="reviews-section">
                <div class="review-summary">
                  <div class="rating-overview">
                    <span class="rating-score">{{ selectedComponent.rating }}</span>
                    <el-rate v-model="selectedComponent.rating" disabled></el-rate>
                    <span class="rating-count">基于 {{ selectedComponent.comments }} 条评价</span>
                  </div>
                </div>
                
                <div class="review-list">
                  <div 
                    v-for="review in selectedComponent.reviews" 
                    :key="review.id"
                    class="review-item">
                    <div class="review-header">
                      <span class="reviewer">{{ review.user }}</span>
                      <el-rate v-model="review.rating" disabled size="small"></el-rate>
                      <span class="review-time">{{ review.time }}</span>
                    </div>
                    <p class="review-content">{{ review.content }}</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-dialog>

    <!-- 预览模态框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="组件预览"
      width="90%"
      fullscreen
      custom-class="component-preview-dialog">
      
      <div v-if="previewComponentData" class="preview-fullscreen">
        <div class="preview-toolbar">
          <h3>{{ previewComponentData.name }} - 实时预览</h3>
          <div class="toolbar-actions">
            <el-button @click="closePreview">
              <el-icon><Close /></el-icon>
              关闭
            </el-button>
            <el-button class="high-tech-btn" @click="useInStudio(previewComponentData)">
              <el-icon><Edit /></el-icon>
              使用此组件
            </el-button>
          </div>
        </div>
        
        <div class="preview-content">
          <!-- 这里应该显示组件的完整预览 -->
          <div class="full-preview-placeholder">
            <el-icon size="120" color="$neon-blue"><Star /></el-icon>
            <h3>组件实时预览区域</h3>
            <p>这里将显示组件的完整功能和交互效果</p>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 协作管理面板 -->
    <el-drawer
      v-model="collaborationPanelVisible"
      title="协作管理"
      size="400px"
      direction="rtl"
    >
      <div class="collaboration-panel">
        <!-- 在线协作者 -->
        <div class="section">
          <h3>在线协作者</h3>
          <div class="collaborator-list">
            <div 
              v-for="collaborator in onlineCollaborators" 
              :key="collaborator.id"
              class="collaborator-item"
            >
              <el-avatar :size="32" :src="collaborator.avatar" />
              <div class="collaborator-info">
                <span class="username">{{ collaborator.username }}</span>
                <span class="role">{{ collaborator.role }}</span>
              </div>
              <div class="status" :class="{ online: collaborator.online }"></div>
            </div>
          </div>
        </div>

        <!-- 我的协作项目 -->
        <div class="section">
          <h3>我的协作项目</h3>
          <div class="collaboration-list">
            <div 
              v-for="collaboration in myCollaborations" 
              :key="collaboration.id"
              class="collaboration-item"
            >
              <div class="project-info">
                <h4>{{ collaboration.projectName }}</h4>
                <span class="role">{{ collaboration.role }}</span>
              </div>
              <el-button size="small" @click="router.push(`/studio/${collaboration.projectId}`)">
                进入项目
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- 上传组件对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传组件"
      width="600px"
    >
      <el-form label-width="100px">
        <el-form-item label="组件名称">
          <el-input placeholder="请输入组件名称" />
        </el-form-item>
        <el-form-item label="组件描述">
          <el-input type="textarea" :rows="3" placeholder="请输入组件描述" />
        </el-form-item>
        <el-form-item label="组件分类">
          <el-select placeholder="请选择分类" style="width: 100%">
            <el-option label="基础组件" value="basic" />
            <el-option label="布局组件" value="layout" />
            <el-option label="表单组件" value="form" />
            <el-option label="数据展示" value="data" />
            <el-option label="导航组件" value="navigation" />
            <el-option label="业务组件" value="business" />
          </el-select>
        </el-form-item>
        <el-form-item label="支持框架">
          <el-checkbox-group>
            <el-checkbox label="Vue3" />
            <el-checkbox label="React" />
            <el-checkbox label="Angular" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="组件文件">
          <el-upload
            action="#"
            drag
            :auto-upload="false"
            :show-file-list="false"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将组件文件拖到此处，或<em>点击上传</em>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary">上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Download, Star, View, Box,
  Edit, Close, Grid, Collection, TrendCharts,
  Menu, Document, ChatDotRound, Bell, User, Upload, UploadFilled
} from '@element-plus/icons-vue'
import collaborationApi from '@/api/modules/collaboration'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

// 搜索和筛选状态
const searchQuery = ref('')
const selectedCategory = ref('')
const selectedFramework = ref('')
const sortBy = ref('latest')
const collaborationFilter = ref('')

// 协作状态
const collaborationPanelVisible = ref(false)
const uploadDialogVisible = ref(false)
const myCollaborations = ref<any[]>([])
const onlineCollaborators = ref<any[]>([])

// 初始化协作数据
onMounted(async () => {
  await loadMyCollaborations()
})

// 模态框状态
const detailDialogVisible = ref(false)
const previewDialogVisible = ref(false)
const activeDetailTab = ref('preview')

// 选中的组件
const selectedComponent = ref<any>(null)
const previewComponentData = ref<any>(null)

// 模拟组件数据
const components = ref([
  {
    id: 1,
    name: '高级数据表格',
    description: '支持排序、筛选、分页的现代化表格组件',
    category: 'data',
    framework: 'Vue 3',
    icon: TrendCharts,
    iconColor: '#00e5ff',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    downloads: 1250,
    rating: 4.8,
    author: 'UI Pilot Team',
    version: '1.2.0',
    updateTime: '2024-01-15',
    free: true,
    comments: 89,
    installCode: 'npm install @uipilot/data-table',
    usageCode: '<DataTable :data="tableData" :columns="columns" />',
    apiDocs: [
      { name: 'data', type: 'Array', default: '[]', description: '表格数据' },
      { name: 'columns', type: 'Array', default: '[]', description: '列配置' },
      { name: 'pagination', type: 'Boolean', default: 'true', description: '是否分页' }
    ],
    reviews: [
      { id: 1, user: '开发者A', rating: 5, time: '2天前', content: '非常好用的表格组件，功能齐全！' },
      { id: 2, user: '设计师B', rating: 4, time: '1周前', content: '样式很现代化，集成简单。' }
    ]
  },
  {
    id: 2,
    name: '导航菜单',
    description: '响应式导航菜单，支持多级嵌套和路由',
    category: 'navigation',
    framework: 'Vue 3',
    icon: Menu,
    iconColor: '#ff6b6b',
    gradient: 'linear-gradient(135deg, #ff6b6b 0%, #ffa726 100%)',
    downloads: 890,
    rating: 4.6,
    author: 'Navigation Pro',
    version: '2.1.0',
    updateTime: '2024-01-10',
    free: false,
    comments: 45
  },
  {
    id: 3,
    name: '表单构建器',
    description: '可视化表单设计器，支持动态表单生成',
    category: 'form',
    framework: 'React',
    icon: Document,
    iconColor: '#4ecdc4',
    gradient: 'linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%)',
    downloads: 2100,
    rating: 4.9,
    author: 'Form Master',
    version: '3.0.0',
    updateTime: '2024-01-08',
    free: true,
    comments: 156
  },
  {
    id: 4,
    name: '卡片布局',
    description: '现代化的卡片式布局组件，支持多种样式',
    category: 'layout',
    framework: 'Vue 3',
    icon: Collection,
    iconColor: '#a78bfa',
    gradient: 'linear-gradient(135deg, #a78bfa 0%, #7e22ce 100%)',
    downloads: 750,
    rating: 4.5,
    author: 'Layout Expert',
    version: '1.0.0',
    updateTime: '2024-01-12',
    free: true,
    comments: 32
  },
  {
    id: 5,
    name: '消息通知',
    description: '全局消息通知系统，支持多种类型',
    category: 'feedback',
    framework: 'Vue 3',
    icon: Bell,
    iconColor: '#fbbf24',
    gradient: 'linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%)',
    downloads: 1100,
    rating: 4.7,
    author: 'Notification Pro',
    version: '2.2.0',
    updateTime: '2024-01-05',
    free: true,
    comments: 67
  },
  {
    id: 6,
    name: '聊天组件',
    description: '实时聊天界面，支持表情和文件传输',
    category: 'data',
    framework: 'Angular',
    icon: ChatDotRound,
    iconColor: '#10b981',
    gradient: 'linear-gradient(135deg, #10b981 0%, #047857 100%)',
    downloads: 680,
    rating: 4.4,
    author: 'Chat Expert',
    version: '1.5.0',
    updateTime: '2024-01-03',
    free: false,
    comments: 28
  }
])

// 计算属性：过滤组件
const filteredComponents = computed(() => {
  let filtered = components.value
  
  // 搜索过滤
  if (searchQuery.value) {
    filtered = filtered.filter(comp => 
      comp.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      comp.description.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
  }
  
  // 分类过滤
  if (selectedCategory.value) {
    filtered = filtered.filter(comp => comp.category === selectedCategory.value)
  }
  
  // 框架过滤
  if (selectedFramework.value) {
    filtered = filtered.filter(comp => comp.framework.toLowerCase() === selectedFramework.value)
  }
  
  // 协作状态过滤
  if (collaborationFilter.value) {
    switch (collaborationFilter.value) {
      case 'my':
        filtered = filtered.filter(comp => comp.author === authStore.user?.username)
        break
      case 'team':
        filtered = filtered.filter(comp => 
          myCollaborations.value.some(collab => collab.projectId === comp.id)
        )
        break
      case 'public':
        filtered = filtered.filter(comp => comp.free)
        break
    }
  }
  
  // 排序
  if (sortBy.value === 'latest') {
    filtered.sort((a, b) => new Date(b.updateTime).getTime() - new Date(a.updateTime).getTime())
  } else if (sortBy.value === 'popular') {
    filtered.sort((a, b) => b.downloads - a.downloads)
  } else if (sortBy.value === 'rating') {
    filtered.sort((a, b) => b.rating - a.rating)
  }
  
  return filtered
})

// 方法
const getCategoryLabel = (category: string) => {
  const labels: { [key: string]: string } = {
    layout: '布局组件',
    form: '表单组件',
    data: '数据展示',
    navigation: '导航组件',
    feedback: '反馈组件'
  }
  return labels[category] || category
}

const viewComponentDetail = (component: any) => {
  selectedComponent.value = component
  detailDialogVisible.value = true
  activeDetailTab.value = 'preview'
}

const previewComponent = (component: any) => {
  previewComponentData.value = component
  previewDialogVisible.value = true
}

const closePreview = () => {
  previewDialogVisible.value = false
  previewComponentData.value = null
}

const downloadComponent = (component: any) => {
  ElMessage.success(`开始下载 ${component.name}`)
  // 模拟下载过程
  setTimeout(() => {
    ElMessage.success(`${component.name} 下载完成！`)
  }, 2000)
}

const previewInStudio = (component: any) => {
  ElMessage.info(`将在工作室中预览 ${component.name}`)
  router.push('/studio')
}

const useInStudio = (component: any) => {
  ElMessage.success(`${component.name} 已添加到工作室`)
  closePreview()
  router.push('/studio')
}

const resetFilters = () => {
  searchQuery.value = ''
  selectedCategory.value = ''
  selectedFramework.value = ''
  sortBy.value = 'latest'
  collaborationFilter.value = ''
}

// 协作相关方法
const showCollaborationPanel = async () => {
  collaborationPanelVisible.value = true
  await loadOnlineCollaborators()
}

const showUploadDialog = () => {
  if (!authStore.isAuthenticated) {
    ElMessage.warning('请先登录后再上传组件')
    router.push('/login')
    return
  }
  uploadDialogVisible.value = true
}

const loadMyCollaborations = async () => {
  try {
    if (authStore.isAuthenticated) {
      const response = await collaborationApi.getMyCollaborations()
      myCollaborations.value = response.data
    }
  } catch (error) {
    console.error('加载协作项目失败:', error)
  }
}

const loadOnlineCollaborators = async () => {
  try {
    // 模拟在线协作者数据
    onlineCollaborators.value = [
      { id: 1, username: '设计师A', role: 'editor', online: true, avatar: '' },
      { id: 2, username: '开发者B', role: 'viewer', online: true, avatar: '' },
      { id: 3, username: '产品经理C', role: 'owner', online: false, avatar: '' }
    ]
  } catch (error) {
    console.error('加载在线协作者失败:', error)
  }
}

const inviteCollaborator = async (component: any) => {
  try {
    const { value: email } = await ElMessageBox.prompt('请输入被邀请用户的邮箱', '邀请协作', {
      confirmButtonText: '发送邀请',
      cancelButtonText: '取消',
      inputPattern: /\S+@\S+\.\S+/,
      inputErrorMessage: '请输入有效的邮箱地址'
    })

    await collaborationApi.invite({
      projectId: component.id,
      email: email,
      role: 'editor',
      message: `邀请您协作开发组件：${component.name}`
    })

    ElMessage.success('邀请已发送')
  } catch (error) {
    console.error('发送邀请失败:', error)
  }
}

const shareComponent = (component: any) => {
  const shareUrl = `${window.location.origin}/component/${component.id}`
  navigator.clipboard.writeText(shareUrl)
  ElMessage.success('分享链接已复制到剪贴板')
}
</script>

<style lang="scss" scoped>
.component-market {
  min-height: 100vh;
  background: linear-gradient(135deg, $primary-bg 0%, $secondary-bg 100%);
}

.market-header {
  background: rgba(26, 27, 59, 0.8);
  padding: $spacing-xl 0;
  border-bottom: 1px solid $border-light;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 $spacing-lg;
  }
  
  .market-title {
    color: $text-primary;
    font-size: $font-size-xxl;
    margin-bottom: $spacing-sm;
    background: $gradient-text;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
  }
  
  .market-subtitle {
    color: $text-tertiary;
    font-size: $font-size-md;
    margin-bottom: $spacing-xl;
  }
  
  .search-filters {
    display: grid;
    grid-template-columns: 1fr 2fr;
    gap: $spacing-lg;
    align-items: end;
    
    .search-box {
      :deep(.el-input) {
        .el-input__inner {
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid $border-light;
          color: $text-primary;
          
          &:focus {
            border-color: $neon-blue;
          }
        }
        
        .el-input__prefix {
          color: $neon-blue;
        }
      }
    }
    
    .filter-controls {
      display: flex;
      gap: $spacing-md;
      justify-content: flex-end;
      
      :deep(.el-select) {
        .el-input__inner {
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid $border-light;
          color: $text-primary;
          
          &:focus {
            border-color: $neon-blue;
          }
        }
      }
    }
  }
}

.market-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: $spacing-xl $spacing-lg;
}

.components-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: $spacing-lg;
  margin-bottom: $spacing-xl;
}

.component-card {
  background: rgba(26, 27, 59, 0.8);
  border-radius: $border-radius-lg;
  border: 1px solid $border-light;
  cursor: pointer;
  transition: all $transition-normal;
  backdrop-filter: blur(10px);
  
  &:hover {
    transform: translateY(-4px);
    border-color: $neon-blue;
    box-shadow: $shadow-glow-blue;
  }
  
  .component-preview {
    padding: $spacing-lg;
  }
  
  .preview-image {
    margin-bottom: $spacing-md;
    
    .image-placeholder {
      height: 120px;
      border-radius: $border-radius;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;
      
      &::after {
        content: '';
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
        animation: shimmer 2s infinite;
      }
    }
  }
  
  .component-tags {
    display: flex;
    gap: $spacing-sm;
    margin-bottom: $spacing-md;
    
    .category-tag {
      background: rgba(0, 229, 255, 0.2);
      color: $neon-blue;
      border: none;
    }
    
    .framework-tag {
      background: rgba(255, 107, 107, 0.2);
      color: #ff6b6b;
      border: none;
    }
  }
  
  .component-info {
    margin-bottom: $spacing-lg;
    
    .component-name {
      color: $text-primary;
      font-size: $font-size-lg;
      margin-bottom: $spacing-sm;
      font-weight: 600;
    }
    
    .component-desc {
      color: $text-tertiary;
      font-size: $font-size-sm;
      line-height: 1.5;
      margin-bottom: $spacing-md;
    }
    
    .component-stats {
      display: flex;
      gap: $spacing-lg;
      
      .stat {
        display: flex;
        align-items: center;
        gap: $spacing-xs;
        color: $text-muted;
        font-size: $font-size-xs;
        
        .el-icon {
          font-size: 14px;
        }
      }
    }
  }
  
  .component-actions {
    display: flex;
    gap: $spacing-sm;
    
    .preview-btn {
      flex: 1;
      background: rgba(255, 255, 255, 0.05);
      border: 1px solid $border-light;
      color: $text-secondary;
      
      &:hover {
        border-color: $neon-blue;
        color: $neon-blue;
      }
    }
    
    .download-btn {
      flex: 1;
    }
  }
}

.empty-state {
  text-align: center;
  padding: $spacing-xxl 0;
  
  .empty-content {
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
      margin-bottom: $spacing-lg;
    }
    
    .reset-btn {
      background: $gradient-primary;
      border: none;
      color: white;
    }
  }
}

// 详情对话框样式
:deep(.component-detail-dialog) {
  .el-dialog {
    background: $primary-bg;
    border: 1px solid $border-light;
    border-radius: $border-radius-lg;
    
    .el-dialog__header {
      background: rgba(26, 27, 59, 0.8);
      border-bottom: 1px solid $border-light;
      margin: 0;
      padding: $spacing-lg;
      
      .el-dialog__title {
        color: $text-primary;
        font-size: $font-size-xl;
      }
    }
    
    .el-dialog__body {
      padding: 0;
      background: $primary-bg;
    }
  }
}

.component-detail {
  .detail-header {
    display: grid;
    grid-template-columns: 200px 1fr;
    gap: $spacing-xl;
    padding: $spacing-xl;
    background: rgba(26, 27, 59, 0.8);
    
    .detail-preview {
      .large-preview {
        height: 160px;
        border-radius: $border-radius-lg;
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
    
    .detail-info {
      h2 {
        color: $text-primary;
        font-size: $font-size-xxl;
        margin-bottom: $spacing-sm;
      }
      
      .detail-desc {
        color: $text-tertiary;
        font-size: $font-size-md;
        margin-bottom: $spacing-lg;
      }
      
      .detail-meta {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: $spacing-md;
        margin-bottom: $spacing-lg;
        
        .meta-item {
          .meta-label {
            color: $text-secondary;
          }
          
          .meta-value {
            color: $text-primary;
            font-weight: 600;
          }
        }
      }
      
      .detail-tags {
        display: flex;
        gap: $spacing-sm;
        margin-bottom: $spacing-lg;
      }
      
      .detail-stats {
        display: flex;
        gap: $spacing-xl;
        margin-bottom: $spacing-lg;
        
        .stat-item {
          text-align: center;
          
          .stat-number {
            display: block;
            font-size: $font-size-xxl;
            font-weight: 700;
            color: $neon-blue;
          }
          
          .stat-label {
            color: $text-tertiary;
            font-size: $font-size-sm;
          }
        }
      }
      
      .detail-actions {
        display: flex;
        gap: $spacing-md;
        
        .preview-large-btn {
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid $border-light;
          color: $text-secondary;
          
          &:hover {
            border-color: $neon-blue;
            color: $neon-blue;
          }
        }
        
        .download-large-btn {
          flex: 1;
        }
      }
    }
  }
  
  .detail-content {
    padding: $spacing-xl;
    
    :deep(.el-tabs) {
      .el-tabs__header {
        background: rgba(26, 27, 59, 0.8);
        padding: 0 $spacing-xl;
        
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
        padding: $spacing-xl 0 0 0;
      }
    }
    
    .preview-section {
      .preview-container {
        background: rgba(255, 255, 255, 0.05);
        border-radius: $border-radius;
        height: 300px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .preview-placeholder {
          text-align: center;
          color: $text-tertiary;
          
          .el-icon {
            color: $neon-blue;
            margin-bottom: $spacing-sm;
          }
        }
      }
    }
    
    .usage-section {
      h4 {
        color: $text-primary;
        margin-bottom: $spacing-md;
      }
      
      .code-block {
        background: rgba(0, 0, 0, 0.3);
        border: 1px solid $border-medium;
        border-radius: $border-radius;
        padding: $spacing-md;
        margin-bottom: $spacing-lg;
        overflow-x: auto;
        
        code {
          color: $neon-green;
          font-family: 'Courier New', monospace;
        }
      }
      
      .api-table {
        :deep(.el-table) {
          background: transparent;
          
          .el-table__header {
            th {
              background: rgba(26, 27, 59, 0.8);
              color: $text-primary;
              border-bottom: 1px solid $border-light;
            }
          }
          
          .el-table__body {
            td {
              background: transparent;
              color: $text-secondary;
              border-bottom: 1px solid $border-light;
            }
          }
        }
      }
    }
    
    .reviews-section {
      .review-summary {
        margin-bottom: $spacing-xl;
        
        .rating-overview {
          display: flex;
          align-items: center;
          gap: $spacing-md;
          
          .rating-score {
            font-size: $font-size-xxl;
            font-weight: 700;
            color: $neon-blue;
          }
          
          .rating-count {
            color: $text-tertiary;
          }
        }
      }
      
      .review-list {
        .review-item {
          background: rgba(255, 255, 255, 0.05);
          border-radius: $border-radius;
          padding: $spacing-lg;
          margin-bottom: $spacing-md;
          
          .review-header {
            display: flex;
            align-items: center;
            gap: $spacing-md;
            margin-bottom: $spacing-sm;
            
            .reviewer {
              color: $text-primary;
              font-weight: 600;
            }
            
            .review-time {
              color: $text-muted;
              font-size: $font-size-xs;
              margin-left: auto;
            }
          }
          
          .review-content {
            color: $text-secondary;
            margin: 0;
            line-height: 1.6;
          }
        }
      }
    }
  }
}

// 预览对话框样式
:deep(.component-preview-dialog) {
  .el-dialog {
    background: $primary-bg;
    border: 1px solid $border-light;
    border-radius: $border-radius-lg;
    
    .el-dialog__header {
      display: none;
    }
    
    .el-dialog__body {
      padding: 0;
      background: $primary-bg;
    }
  }
}

.preview-fullscreen {
  height: 100vh;
  display: flex;
  flex-direction: column;
  
  .preview-toolbar {
    background: rgba(26, 27, 59, 0.8);
    padding: $spacing-lg;
    border-bottom: 1px solid $border-light;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      color: $text-primary;
      margin: 0;
    }
    
    .toolbar-actions {
      display: flex;
      gap: $spacing-md;
    }
  }
  
  .preview-content {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(0, 0, 0, 0.3);
    
    .full-preview-placeholder {
      text-align: center;
      color: $text-tertiary;
      
      .el-icon {
        margin-bottom: $spacing-md;
      }
      
      h3 {
        color: $text-primary;
        margin-bottom: $spacing-sm;
      }
    }
  }
}

@keyframes shimmer {
  0% { left: -100%; }
  100% { left: 100%; }
}

@media (max-width: $breakpoint-md) {
  .market-header {
    .search-filters {
      grid-template-columns: 1fr;
      gap: $spacing-md;
      
      .filter-controls {
        justify-content: flex-start;
        flex-wrap: wrap;
      }
    }
  }
  
  .components-grid {
    grid-template-columns: 1fr;
  }
  
  .component-detail {
    .detail-header {
      grid-template-columns: 1fr;
      gap: $spacing-lg;
    }
  }
}

/* 协作管理面板样式 */
.collaboration-panel {
  padding: 0 20px;
  
  .section {
    margin-bottom: 30px;
    
    h3 {
      margin-bottom: 15px;
      color: var(--el-text-color-primary);
      font-size: 16px;
      font-weight: 600;
    }
  }
  
  .collaborator-list {
    .collaborator-item {
      display: flex;
      align-items: center;
      padding: 10px;
      margin-bottom: 8px;
      border-radius: 8px;
      background: var(--el-fill-color-light);
      
      .collaborator-info {
        flex: 1;
        margin-left: 12px;
        
        .username {
          display: block;
          font-weight: 500;
          color: var(--el-text-color-primary);
        }
        
        .role {
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }
      }
      
      .status {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: var(--el-color-danger);
        
        &.online {
          background: var(--el-color-success);
        }
      }
    }
  }
  
  .collaboration-list {
    .collaboration-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px;
      margin-bottom: 8px;
      border-radius: 8px;
      background: var(--el-fill-color-light);
      
      .project-info {
        h4 {
          margin: 0 0 4px 0;
          font-size: 14px;
          color: var(--el-text-color-primary);
        }
        
        .role {
          font-size: 12px;
          color: var(--el-text-color-secondary);
        }
      }
    }
  }
}

/* 上传组件对话框样式 */
:deep(.el-upload) {
  width: 100%;
  
  .el-upload-dragger {
    width: 100%;
    height: 180px;
    border: 2px dashed var(--el-border-color);
    border-radius: 8px;
    
    &:hover {
      border-color: var(--el-color-primary);
    }
    
    .el-icon--upload {
      font-size: 48px;
      color: var(--el-text-color-placeholder);
      margin-bottom: 16px;
    }
    
    .el-upload__text {
      color: var(--el-text-color-secondary);
      
      em {
        color: var(--el-color-primary);
        font-style: normal;
      }
    }
  }
}
</style>