<template>
  <div class="user-center">
    <Header />
    <div class="user-center-layout">
      <!-- 左侧导航 -->
      <aside class="sidebar" :class="{ 'sidebar-collapsed': isMobile && !sidebarOpen }">
        <div class="sidebar-header">
          <div class="user-avatar-section">
            <div class="avatar-wrapper">
              <el-avatar :size="72" :src="userStore.avatarBlobUrl" class="main-avatar">
                {{ userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="avatar-badge" v-if="userInfo?.totalGames >= 100">🏆</div>
              <el-upload
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
                accept="image/*"
              >
                <el-button class="change-avatar-btn" size="small" circle>
                  <el-icon><Camera /></el-icon>
                </el-button>
              </el-upload>
            </div>
            <h3 class="user-nickname">{{ userInfo?.nickname || '用户' }}</h3>
            <p class="user-username">@{{ userInfo?.username }}</p>
          </div>
        </div>
        
        <nav class="sidebar-nav">
          <div 
            class="nav-item" 
            :class="{ active: activeSection === 'profile' }"
            @click="setActiveSection('profile')"
          >
            <el-icon><User /></el-icon>
            <span>个人资料</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeSection === 'settings' }"
            @click="setActiveSection('settings')"
          >
            <el-icon><Setting /></el-icon>
            <span>账户设置</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeSection === 'security' }"
            @click="setActiveSection('security')"
          >
            <el-icon><Lock /></el-icon>
            <span>安全中心</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeSection === 'history' }"
            @click="setActiveSection('history')"
          >
            <el-icon><Clock /></el-icon>
            <span>游戏历史</span>
          </div>
        </nav>
      </aside>

      <!-- 移动端导航切换按钮 -->
      <button class="mobile-nav-toggle" @click="sidebarOpen = !sidebarOpen" v-if="isMobile">
        <el-icon><Menu /></el-icon>
      </button>

      <!-- 右侧内容区 -->
      <main class="main-content">
        <!-- 个人资料模块 -->
        <section v-if="activeSection === 'profile'" class="content-section">
          <div class="section-header">
            <h2><el-icon><User /></el-icon> 个人资料</h2>
          </div>
          
          <!-- 统计数据卡片 -->
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-icon games">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userInfo?.totalGames || 0 }}</div>
                <div class="stat-label">游戏总场次</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon score">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userInfo?.highestScore || 0 }}</div>
                <div class="stat-label">历史最高分</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon accuracy">
                <el-icon><Operation /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ userInfo?.averageAccuracy || 0 }}%</div>
                <div class="stat-label">平均命中率</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon rank">
                <el-icon><Medal /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">#{{ userInfo?.rank || '-' }}</div>
                <div class="stat-label">排行榜排名</div>
              </div>
            </div>
          </div>

          <!-- 个人信息详情 -->
          <div class="info-card">
            <div class="info-header">
              <h3>基本信息</h3>
              <el-button type="primary" text @click="showEditDialog = true">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
            </div>
            <div class="info-grid">
              <div class="info-item">
                <div class="info-label">昵称</div>
                <div class="info-value">{{ userInfo?.nickname || '-' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">用户名</div>
                <div class="info-value">{{ userInfo?.username || '-' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">邮箱</div>
                <div class="info-value">{{ userInfo?.email || '未设置' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">手机号</div>
                <div class="info-value">{{ userInfo?.phone ? maskPhone(userInfo.phone) : '未绑定' }}</div>
              </div>
              <div class="info-item">
                <div class="info-label">注册时间</div>
                <div class="info-value">{{ formatDate(userInfo?.createdAt) || '-' }}</div>
              </div>
            </div>
          </div>
        </section>

        <!-- 账户设置模块 -->
        <section v-if="activeSection === 'settings'" class="content-section">
          <div class="section-header">
            <h2><el-icon><Setting /></el-icon> 账户设置</h2>
          </div>
          
          <div class="settings-card">
            <div class="settings-section">
              <h3 class="settings-title">基本信息</h3>
              <el-form :model="editForm" label-position="top" class="settings-form">
                <el-form-item label="昵称">
                  <el-input 
                    v-model="editForm.nickname" 
                    placeholder="请输入昵称"
                    :prefix-icon="User"
                  />
                </el-form-item>
                <el-form-item label="邮箱地址">
                  <el-input 
                    v-model="editForm.email" 
                    placeholder="请输入邮箱"
                    :prefix-icon="Message"
                  />
                </el-form-item>
                <el-form-item label="手机号码">
                  <el-input 
                    v-model="editForm.phone" 
                    placeholder="请输入手机号"
                    :prefix-icon="Phone"
                  />
                </el-form-item>
              </el-form>
              <div class="settings-actions">
                <el-button @click="resetEditForm">重置</el-button>
                <el-button type="primary" @click="saveUserInfo" :loading="saving">
                  <el-icon><Check /></el-icon> 保存更改
                </el-button>
              </div>
            </div>
          </div>

          <div class="settings-card danger-zone">
            <h3 class="settings-title">危险操作</h3>
            <div class="danger-item">
              <div class="danger-info">
                <h4>注销账户</h4>
                <p>删除您的账户和所有相关数据，此操作不可撤销</p>
              </div>
              <el-button type="danger" plain @click="showDeleteDialog = true">注销账户</el-button>
            </div>
          </div>
        </section>

        <!-- 安全中心模块 -->
        <section v-if="activeSection === 'security'" class="content-section">
          <div class="section-header">
            <h2><el-icon><Lock /></el-icon> 安全中心</h2>
          </div>
          
          <div class="security-card">
            <div class="security-item">
              <div class="security-icon">
                <el-icon><Key /></el-icon>
              </div>
              <div class="security-info">
                <h4>登录密码</h4>
                <p>定期更换密码可以保护账户安全</p>
              </div>
              <el-button type="primary" @click="showPasswordDialog = true">修改密码</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon">
                <el-icon><Iphone /></el-icon>
              </div>
              <div class="security-info">
                <h4>手机绑定</h4>
                <p>{{ userInfo?.phone ? '已绑定: ' + maskPhone(userInfo.phone) : '未绑定手机号' }}</p>
              </div>
              <el-button>{{ userInfo?.phone ? '更换' : '绑定' }}</el-button>
            </div>
            
            <div class="security-item">
              <div class="security-icon">
                <el-icon><Message /></el-icon>
              </div>
              <div class="security-info">
                <h4>邮箱绑定</h4>
                <p>{{ userInfo?.email ? '已绑定: ' + userInfo.email : '未绑定邮箱' }}</p>
              </div>
              <el-button>{{ userInfo?.email ? '更换' : '绑定' }}</el-button>
            </div>
          </div>

          <div class="settings-card">
            <h3 class="settings-title">登录记录</h3>
            <div class="login-history">
              <div class="login-item">
                <div class="login-device">
                  <el-icon><Monitor /></el-icon>
                  <span>当前设备</span>
                </div>
                <div class="login-time">{{ formatDate(new Date()) }}</div>
                <el-tag type="success" size="small">在线</el-tag>
              </div>
            </div>
          </div>
        </section>

        <!-- 游戏历史模块 -->
        <section v-if="activeSection === 'history'" class="content-section">
          <div class="section-header">
            <h2><el-icon><Clock /></el-icon> 游戏历史</h2>
          </div>
          
          <div class="history-summary">
            <div class="summary-item">
              <span class="summary-value">{{ totalCount }}</span>
              <span class="summary-label">总场次</span>
            </div>
            <div class="summary-divider"></div>
            <div class="summary-item">
              <span class="summary-value">{{ userInfo?.highestScore || 0 }}</span>
              <span class="summary-label">最高分</span>
            </div>
            <div class="summary-divider"></div>
            <div class="summary-item">
              <span class="summary-value">{{ userInfo?.averageAccuracy || 0 }}%</span>
              <span class="summary-label">平均命中率</span>
            </div>
          </div>

          <div class="history-card" v-loading="historyLoading">
            <el-table :data="gameHistory" style="width: 100%" stripe>
              <el-table-column type="index" label="#" width="60" />
              <el-table-column prop="score" label="分数" sortable width="100">
                <template #default="{ row }">
                  <span class="score-highlight">{{ row.score }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="hitCount" label="命中" width="80" />
              <el-table-column prop="missCount" label="未中" width="80" />
              <el-table-column prop="accuracy" label="命中率" width="120">
                <template #default="{ row }">
                  <el-progress 
                    :percentage="row.accuracy" 
                    :stroke-width="6"
                    :color="getAccuracyColor(row.accuracy)"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="difficulty" label="难度" width="90">
                <template #default="{ row }">
                  <el-tag :type="getDifficultyType(row.difficulty)" size="small">
                    {{ getDifficultyText(row.difficulty) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长" width="80">
                <template #default="{ row }">{{ row.duration }}s</template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" min-width="150">
                <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
              </el-table-column>
            </el-table>

            <div class="empty-state" v-if="!historyLoading && gameHistory.length === 0">
              <el-empty description="暂无游戏记录，快去游戏吧！">
                <el-button type="primary" @click="$router.push('/game')">开始游戏</el-button>
              </el-empty>
            </div>
          </div>

          <div class="pagination" v-if="gameHistory.length > 0">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="totalCount"
              :page-sizes="[10, 20, 50]"
              :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
              :small="isMobile"
              @size-change="loadGameHistory"
              @current-change="loadGameHistory"
            />
          </div>
        </section>
      </main>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog 
      v-model="showEditDialog" 
      title="编辑资料" 
      width="500px"
      :fullscreen="isMobile"
      class="edit-dialog"
    >
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog 
      v-model="showPasswordDialog" 
      title="修改密码" 
      width="450px"
      :fullscreen="isMobile"
      class="password-dialog"
    >
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword" :loading="changingPassword">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 注销账户确认对话框 -->
    <el-dialog 
      v-model="showDeleteDialog" 
      title="注销账户" 
      width="450px"
      :fullscreen="isMobile"
      class="delete-dialog"
    >
      <div class="delete-warning">
        <el-icon class="warning-icon" :size="48"><WarningFilled /></el-icon>
        <h3>请确认您要注销账户</h3>
        <p>注销账户后，您的以下数据将被永久删除：</p>
        <ul class="delete-list">
          <li>所有游戏记录和成绩</li>
          <li>排行榜数据</li>
          <li>个人资料和设置</li>
          <li>账户信息</li>
        </ul>
        <p class="delete-tip">此操作<strong>不可撤销</strong>，请谨慎操作！</p>
      </div>
      <template #footer>
        <el-button @click="showDeleteDialog = false">取消</el-button>
        <el-button type="danger" @click="handleDeleteUser" :loading="deleting">确认注销</el-button>
      </template>
    </el-dialog>

    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getUserInfo, updateUserInfo, updatePassword as updatePasswordApi, deleteUser } from '../api/auth'
import { getGameHistory, getGameHistoryCount } from '../api/game'
import { uploadAvatar } from '../api/upload'
import { ElMessageBox } from 'element-plus'
import message from '../utils/message'
import { 
  User, Setting, Lock, Clock, Edit, Camera, Trophy, Star, Medal, 
  Check, Key, Iphone, Message, Monitor, Phone, Menu, Operation, WarningFilled
} from '@element-plus/icons-vue'
import Header from '../components/ui/Header.vue'
import Footer from '../components/ui/Footer.vue'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref(null)
const gameHistory = ref([])
const historyLoading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)
const showEditDialog = ref(false)
const showPasswordDialog = ref(false)
const showDeleteDialog = ref(false)
const activeSection = ref('profile')
const isMobile = ref(false)
const sidebarOpen = ref(false)
const saving = ref(false)
const changingPassword = ref(false)
const deleting = ref(false)

const editForm = ref({
  nickname: '',
  email: '',
  phone: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 检测是否为移动端
function checkMobile() {
  isMobile.value = window.innerWidth <= 768
}

// 设置当前活动区域
function setActiveSection(section) {
  activeSection.value = section
  if (isMobile.value) {
    sidebarOpen.value = false
  }
  if (section === 'history') {
    loadGameHistory()
    loadGameHistoryCount()
  }
}

// 手机号掩码
function maskPhone(phone) {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

function getDifficultyType(difficulty) {
  const types = { 1: 'success', 2: 'warning', 3: 'danger' }
  return types[difficulty] || 'info'
}

function getDifficultyText(difficulty) {
  const texts = { 1: '简单', 2: '中等', 3: '困难' }
  return texts[difficulty] || '未知'
}

function getAccuracyColor(accuracy) {
  if (accuracy >= 80) return '#67c23a'
  if (accuracy >= 60) return '#e6a23c'
  return '#f56c6c'
}

function formatDate(date) {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

async function loadUserInfo() {
  try {
    const info = await getUserInfo()
    userInfo.value = info
    editForm.value = {
      nickname: info.nickname,
      email: info.email,
      phone: info.phone
    }
  } catch (error) {
    console.error('加载用户信息失败', error)
  }
}

async function loadGameHistory() {
  historyLoading.value = true
  try {
    const data = await getGameHistory(currentPage.value, pageSize.value)
    gameHistory.value = data
  } catch (error) {
    console.error('加载游戏历史失败', error)
  } finally {
    historyLoading.value = false
  }
}

async function loadGameHistoryCount() {
  try {
    const count = await getGameHistoryCount()
    totalCount.value = count
  } catch (error) {
    console.error('加载游戏记录数失败', error)
  }
}

function resetEditForm() {
  editForm.value = {
    nickname: userInfo.value?.nickname || '',
    email: userInfo.value?.email || '',
    phone: userInfo.value?.phone || ''
  }
}

async function saveUserInfo() {
  saving.value = true
  try {
    await updateUserInfo(editForm.value)
    message.success('资料更新成功')
    showEditDialog.value = false
    await loadUserInfo()
  } catch (error) {
    message.error(error.message || '更新失败')
  } finally {
    saving.value = false
  }
}

async function changePassword() {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    message.error('两次输入的密码不一致')
    return
  }

  changingPassword.value = true
  try {
    await updatePasswordApi(passwordForm.value.oldPassword, passwordForm.value.newPassword)
    message.success('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (error) {
    message.error(error.message || '修改失败')
  } finally {
    changingPassword.value = false
  }
}

// 上传前验证
function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    message.error('只能上传图片文件！')
    return false
  }
  if (!isLt2M) {
    message.error('图片大小不能超过 2MB！')
    return false
  }
  return true
}

// 自定义上传方法
async function handleAvatarUpload({ file }) {
  try {
    const avatarUrl = await uploadAvatar(file)
    // 只更新头像字段
    await updateUserInfo({ avatar: avatarUrl })
    message.success('🎉 头像上传成功！')
    // 重新加载用户信息
    await loadUserInfo()
    // 同步更新 store 中的用户信息
    await userStore.fetchUserInfo()
  } catch (error) {
    message.error(error.message || '头像上传失败')
  }
}

// 注销用户账户
async function handleDeleteUser() {
  deleting.value = true
  try {
    await deleteUser()
    message.success('账户已注销成功')
    showDeleteDialog.value = false
    
    // 使用 userStore.logout() 清除用户状态和token
    await userStore.logout()
    
    // 跳转到首页
    setTimeout(() => {
      router.push('/')
    }, 500)
  } catch (error) {
    message.error(error.message || '注销失败，请重试')
  } finally {
    deleting.value = false
  }
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  loadUserInfo()
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})
</script>

<style scoped>
.user-center {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  width: 100%;
  overflow-x: hidden;
}

.user-center-layout {
  flex: 1;
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 20px;
  width: 100%;
  box-sizing: border-box;
  gap: 30px;
}

/* 侧边栏样式 */
.sidebar {
  width: 280px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 30px 20px;
  height: fit-content;
  position: sticky;
  top: 90px;
  transition: all 0.3s ease;
}

.sidebar-header {
  margin-bottom: 30px;
}

.user-avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 15px;
}

.main-avatar {
  border: 4px solid #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.avatar-wrapper .change-avatar-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  background: #667eea;
  border: 3px solid white;
  color: white;
  width: 28px;
  height: 28px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-wrapper .change-avatar-btn:hover {
  background: #764ba2;
  transform: scale(1.1);
}

.avatar-badge {
  position: absolute;
  bottom: -5px;
  right: -5px;
  font-size: 20px;
  background: white;
  border-radius: 50%;
  padding: 3px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.user-nickname {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.user-username {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.sidebar-nav .nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #666;
  font-size: 15px;
}

.sidebar-nav .nav-item:hover {
  background: #f5f7fa;
  color: #667eea;
}

.sidebar-nav .nav-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.sidebar-nav .nav-item .el-icon {
  font-size: 20px;
}

/* 主内容区 */
.main-content {
  flex: 1;
  min-width: 0;
}

.content-section {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.section-header {
  margin-bottom: 25px;
}

.section-header h2 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.section-header h2 .el-icon {
  color: #667eea;
}

/* 统计数据网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.games {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-icon.score {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
}

.stat-icon.accuracy {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.stat-icon.rank {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-card .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

/* 信息卡片 */
.info-card {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.info-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
}

.info-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 6px;
}

.info-value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

/* 设置卡片 */
.settings-card {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 25px;
}

.settings-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 25px 0;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.settings-form {
  max-width: 500px;
}

.settings-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

.settings-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.danger-zone {
  border: 1px solid #fecaca;
}

.danger-zone .settings-title {
  color: #f56c6c;
}

.danger-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #fef2f2;
  border-radius: 12px;
}

.danger-info h4 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.danger-info p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

/* 安全中心卡片 */
.security-card {
  background: white;
  border-radius: 20px;
  padding: 10px 0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 25px;
}

.security-item {
  display: flex;
  align-items: center;
  padding: 25px 30px;
  gap: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.security-item:last-child {
  border-bottom: none;
}

.security-icon {
  width: 50px;
  height: 50px;
  border-radius: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.security-info {
  flex: 1;
}

.security-info h4 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.security-info p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

/* 登录历史 */
.login-history {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.login-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  background: #f8f9fa;
  border-radius: 12px;
  gap: 15px;
}

.login-device {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  color: #333;
  font-weight: 500;
}

.login-device .el-icon {
  font-size: 20px;
  color: #667eea;
}

.login-time {
  color: #999;
  font-size: 14px;
}

/* 注销对话框样式 */
.delete-warning {
  text-align: center;
  padding: 20px 0;
}

.warning-icon {
  color: #f56c6c;
  margin-bottom: 20px;
}

.delete-warning h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 15px 0;
}

.delete-warning p {
  font-size: 15px;
  color: #666;
  margin: 15px 0;
  line-height: 1.6;
}

.delete-list {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  text-align: left;
}

.delete-list li {
  padding: 10px 20px;
  margin: 8px 0;
  background: #fef2f2;
  border-left: 3px solid #f56c6c;
  border-radius: 4px;
  color: #333;
  font-size: 14px;
}

.delete-tip {
  font-size: 14px;
  color: #f56c6c;
  background: #fef2f2;
  padding: 12px 20px;
  border-radius: 8px;
  margin-top: 20px;
}

.delete-tip strong {
  font-weight: 700;
  color: #e02020;
}

/* 游戏历史 */
.history-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 16px;
  padding: 25px;
  margin-bottom: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  gap: 40px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.summary-value {
  font-size: 32px;
  font-weight: 700;
  color: #667eea;
}

.summary-label {
  font-size: 14px;
  color: #999;
}

.summary-divider {
  width: 1px;
  height: 40px;
  background: #e0e0e0;
}

.history-card {
  background: white;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  min-height: 400px;
}

.score-highlight {
  font-weight: 700;
  font-size: 16px;
  color: #667eea;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
}

.pagination {
  margin-top: 25px;
  display: flex;
  justify-content: center;
}

/* 移动端导航切换按钮 */
.mobile-nav-toggle {
  display: none;
  position: fixed;
  bottom: 100px;
  right: 20px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.4);
  cursor: pointer;
  z-index: 100;
  font-size: 24px;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .user-center-layout {
    flex-direction: column;
    padding: 20px 15px;
  }

  .sidebar {
    position: fixed;
    top: 60px;
    left: 0;
    right: 0;
    bottom: 0;
    width: 100%;
    height: calc(100vh - 60px);
    border-radius: 0;
    z-index: 99;
    transform: translateX(-100%);
    opacity: 0;
    visibility: hidden;
  }

  .sidebar:not(.sidebar-collapsed) {
    transform: translateX(0);
    opacity: 1;
    visibility: visible;
  }

  .mobile-nav-toggle {
    display: flex;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-card {
    padding: 16px;
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }

  .stat-card .stat-value {
    font-size: 24px;
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    font-size: 20px;
  }

  .profile-header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .history-summary {
    flex-direction: row;
    gap: 15px;
    padding: 20px 15px;
  }

  .summary-value {
    font-size: 24px;
  }

  .summary-divider {
    display: none;
  }

  .security-item {
    flex-direction: column;
    text-align: center;
    gap: 15px;
    padding: 20px;
  }

  .settings-form {
    max-width: 100%;
  }

  .danger-item {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr 1fr;
  }

  .history-summary {
    flex-wrap: wrap;
  }

  .summary-item {
    width: 30%;
  }
}
</style>
