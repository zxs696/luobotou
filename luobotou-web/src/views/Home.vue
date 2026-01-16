<template>
  <div class="home">
    <Header />
    <AuthModal ref="authModalRef" @success="handleAuthSuccess" />
    <div class="hero">
      <div class="hero-content">
        <h1 class="hero-title">🐹 鼠出没</h1>
        <p class="hero-subtitle">经典休闲游戏，挑战你的反应速度！</p>
        <div class="hero-buttons">
          <el-button type="primary" size="large" @click="startGame" v-if="userStore.isLoggedIn">
            开始游戏
          </el-button>
          <el-button type="primary" size="large" @click="openAuthModal" v-else>
            登录开始游戏
          </el-button>
          <el-button size="large" @click="$router.push('/leaderboard')">
            查看排行榜
          </el-button>
        </div>
      </div>
      <div class="hero-image">
        <img src="/src/assets/sy.png" alt="打地鼠" />
      </div>
    </div>

    <div class="features">
      <div class="feature-card">
        <div class="feature-icon">🎮</div>
        <h3>简单易玩</h3>
        <p>点击出现的地鼠获得分数，简单有趣</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon">⚡</div>
        <h3>多种难度</h3>
        <p>简单、中等、困难三种难度任你选择</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon">🏆</div>
        <h3>排行榜</h3>
        <p>与全村玩家一较高下，争夺榜首</p>
      </div>
    </div>

    <div class="leaderboard-preview">
      <h2>🏆 排行榜预览</h2>
      
      <div class="difficulty-tabs">
        <el-radio-group v-model="currentDifficulty" @change="loadLeaderboard" size="small">
          <el-radio-button :value="1">简单</el-radio-button>
          <el-radio-button :value="2">中等</el-radio-button>
          <el-radio-button :value="3">困难</el-radio-button>
        </el-radio-group>
      </div>
      
      <el-table :data="leaderboardData" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="nickname" label="玩家" width="150">
          <template #default="{ row }">
            <div class="player-info">
              <el-avatar :size="32" :src="row.avatar">
                {{ row.nickname?.charAt(0) }}
              </el-avatar>
              <span>{{ row.nickname }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分数" sortable />
        <el-table-column prop="hitCount" label="命中次数" />
        <el-table-column prop="difficulty" label="难度">
          <template #default="{ row }">
            <el-tag :type="getDifficultyType(row.difficulty)">
              {{ getDifficultyText(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="view-more">
        <el-button @click="$router.push('/leaderboard')">查看更多</el-button>
      </div>
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useAuthStore } from '../stores/auth'
import { getLeaderboard } from '../api/leaderboard'
import Header from '../components/ui/Header.vue'
import Footer from '../components/ui/Footer.vue'
import AuthModal from '../components/common/AuthModal.vue'

const router = useRouter()
const userStore = useUserStore()
const authStore = useAuthStore()
const authModalRef = ref(null)
const currentDifficulty = ref(1)
const leaderboardData = ref([])
const loading = ref(false)

function startGame() {
  router.push('/game')
}

function openAuthModal() {
  authStore.openAuthModal('login')
}

function handleAuthSuccess() {
  // Login successful, redirect to game
  router.push('/game')
}

function getDifficultyType(difficulty) {
  const types = { 1: 'success', 2: 'warning', 3: 'danger' }
  return types[difficulty] || 'info'
}

function getDifficultyText(difficulty) {
  const texts = { 1: '简单', 2: '中等', 3: '困难' }
  return texts[difficulty] || '未知'
}

async function loadLeaderboard() {
  loading.value = true
  try {
    const data = await getLeaderboard(currentDifficulty.value, 5)
    leaderboardData.value = data
  } catch (error) {
    console.error('加载排行榜失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadLeaderboard()
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  /* 防止内容水平偏移 */
  width: 100%;
  overflow-x: hidden;
}

.hero {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  background: url('/src/assets/home.jpg') no-repeat center center;
  background-size: cover;
  color: white;
  gap: 60px;
  flex-wrap: wrap;
  will-change: transform;
}

.hero-content {
  flex: 1;
  max-width: 500px;
  /* 防止内容闪烁 */
  transform: translateZ(0);
}

.hero-title {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.hero-subtitle {
  font-size: 20px;
  margin-bottom: 30px;
  opacity: 0.9;
}

.hero-buttons {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.hero-image {
  flex: 1;
  max-width: 400px;
  /* 防止图片加载导致的布局偏移 */
  transform: translateZ(0);
}

.hero-image img {
  width: 100%;
  /* 防止图片加载闪烁 */
  display: block;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 30px;
  max-width: 1200px;
  margin: 60px auto;
  padding: 0 20px;
  /* 确保宽度稳定 */
  width: 100%;
  box-sizing: border-box;
}

.feature-card {
  text-align: center;
  padding: 40px 20px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  /* 使用 transform 替代其他可能导致重排的属性 */
  transition: transform 0.3s ease;
  /* 开启硬件加速 */
  transform: translateZ(0);
  will-change: transform;
}

.feature-card:hover {
  transform: translateY(-10px) translateZ(0);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.feature-card h3 {
  margin-bottom: 10px;
  color: #333;
}

.feature-card p {
  color: #666;
}

.leaderboard-preview {
  max-width: 1000px;
  margin: 60px auto;
  padding: 40px 20px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  /* 确保宽度稳定 */
  width: 100%;
  box-sizing: border-box;
}

.leaderboard-preview h2 {
  text-align: center;
  margin-bottom: 20px;
  color: #333;
}

.difficulty-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.player-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.view-more {
  text-align: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .hero {
    flex-direction: column;
    text-align: center;
    padding: 40px 20px;
  }

  .hero-title {
    font-size: 36px;
  }

  .hero-subtitle {
    font-size: 16px;
  }

  .hero-buttons {
    justify-content: center;
  }

  .hero-image {
    max-width: 300px;
  }
}
</style>
