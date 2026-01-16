<template>
  <AuthModal ref="authModalRef" />
  <AboutModal ref="aboutModalRef" />
  <div class="header" :style="headerStyle">
    <div class="header-content">
      <div class="logo" @click="$router.push('/')">
        <span>🐹</span>
        <el-badge value="关于" class="about-badge" @click.stop="openAboutModal">
          <span class="logo-text">鼠出没</span>
        </el-badge>
      </div>
      <nav class="nav">
        <router-link to="/" class="nav-item">首页</router-link>
        <router-link to="/game" class="nav-item">游戏</router-link>
        <router-link to="/leaderboard" class="nav-item">排行榜</router-link>
        <router-link v-if="userStore.isLoggedIn" to="/user" class="nav-item">用户中心</router-link>
      </nav>
      <div class="user-actions">
        <button class="music-btn" @click="toggleGlobalMusic" :title="configStore.musicEnabled ? '关闭音乐' : '开启音乐'">
          <el-icon :size="20">
            <component :is="configStore.musicEnabled ? 'Headset' : 'MuteNotification'" />
          </el-icon>
        </button>
        <template v-if="userStore.isLoggedIn">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.avatarBlobUrl">
                {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="user">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" @click="openAuthModal">登录</el-button>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUserStore } from '../../stores/user'
import { useAuthStore } from '../../stores/auth'
import { useConfigStore } from '../../stores/config'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import message from '../../utils/message'
import { Headset, MuteNotification } from '@element-plus/icons-vue'
import { computed, ref } from 'vue'
import AuthModal from '../common/AuthModal.vue'
import AboutModal from '../common/AboutModal.vue'

const userStore = useUserStore()
const authStore = useAuthStore()
const configStore = useConfigStore()
const router = useRouter()
const route = useRoute()
const authModalRef = ref(null)
const aboutModalRef = ref(null)

const headerStyle = computed(() => {
  const path = route.path
  
  if (path === '/') {
    return {
      background: 'rgba(255, 255, 255, 0.8)',
      backdropFilter: 'blur(10px)'
    }
  } else if (path === '/game') {
    return {
      background: 'linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%)'
    }
  } else if (path === '/leaderboard' || path === '/user') {
    return {
      background: 'linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%)'
    }
  } else {
    return {
      background: 'linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%)'
    }
  }
})

const textColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'white'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#333'
  }
  return '#333'
})

const navItemColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'white'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#333'
  }
  return '#333'
})

const navItemHoverColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return '#ffd700'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#667eea'
  }
  return '#667eea'
})

const navItemActiveColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return '#ffd700'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#667eea'
  }
  return '#667eea'
})

const musicBtnBackground = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'rgba(255, 255, 255, 0.2)'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return 'rgba(102, 126, 234, 0.1)'
  }
  return 'rgba(102, 126, 234, 0.1)'
})

const musicBtnHoverBackground = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'rgba(255, 255, 255, 0.3)'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return 'rgba(102, 126, 234, 0.2)'
  }
  return 'rgba(102, 126, 234, 0.2)'
})

const musicBtnColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'white'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#667eea'
  }
  return '#667eea'
})

const userInfoColor = computed(() => {
  const path = route.path
  if (path === '/game') {
    return 'white'
  } else if (path === '/' || path === '/leaderboard' || path === '/user') {
    return '#333'
  }
  return '#333'
})

function toggleGlobalMusic() {
  configStore.toggleMusic()
}

function openAuthModal() {
  authStore.openAuthModal('login')
}

function openAboutModal() {
  aboutModalRef.value?.show()
}

function handleCommand(command) {
  if (command === 'user') {
    router.push('/user')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      lockScroll: false
    }).then(async () => {
      await userStore.logout()
      message.success('已退出登录，欢迎下次再来！')
      router.push('/')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.header {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  transform: translateZ(0);
  will-change: transform;
  transition: background 0.3s ease;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-size: 20px;
  font-weight: bold;
  color: v-bind(textColor);
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.logo-text {
  font-size: 18px;
}

.about-badge {
  cursor: pointer;
  position: relative;
}

.about-badge :deep(.el-badge__content) {
  font-size: 10px;
  padding: 0 4px;
  height: 14px;
  line-height: 14px;
  border-radius: 7px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  position: relative;
  top: auto;
  right: auto;
  transform: none;
  vertical-align: super;
  margin-left: 4px;
}

.nav {
  display: flex;
  gap: 30px;
  align-items: center;
}

.nav-item {
  color: v-bind(navItemColor);
  text-decoration: none;
  font-size: 16px;
  transition: color 0.3s ease, transform 0.3s ease;
  position: relative;
  transform: translateZ(0);
}

.nav-item:hover {
  color: v-bind(navItemHoverColor);
  transform: translateY(-1px) translateZ(0);
}

.nav-item.router-link-active {
  color: v-bind(navItemActiveColor);
}

.nav-item.router-link-active::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 0;
  right: 0;
  height: 2px;
  background: v-bind(navItemActiveColor);
  transform: translateZ(0);
}

.user-actions {
  display: flex;
  align-items: center;
  min-width: 100px;
  justify-content: flex-end;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: v-bind(userInfoColor);
  user-select: none;
  -webkit-tap-highlight-color: transparent;
}

.username {
  font-size: 14px;
}

.music-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: v-bind(musicBtnBackground);
  border: none;
  color: v-bind(musicBtnColor);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  margin-right: 15px;
}

.music-btn:hover {
  background: v-bind(musicBtnHoverBackground);
  transform: scale(1.1);
}

.music-btn:active {
  transform: scale(0.95);
}

@media (max-width: 768px) {
  .nav {
    display: none;
  }
  
  .user-actions {
    min-width: 80px;
  }
}
</style>
