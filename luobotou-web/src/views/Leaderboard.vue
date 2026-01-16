<template>
  <div class="leaderboard">
    <Header />
    <div class="leaderboard-container">
      <h1>🏆 排行榜</h1>

      <div class="difficulty-tabs">
        <el-radio-group v-model="currentDifficulty" @change="loadLeaderboard">
          <el-radio-button :value="1">简单</el-radio-button>
          <el-radio-button :value="2">中等</el-radio-button>
          <el-radio-button :value="3">困难</el-radio-button>
        </el-radio-group>
      </div>

      <div class="user-rank" v-if="userStore.isLoggedIn">
        <el-card>
          <div class="rank-info">
            <div class="rank-number">
              <span>我的排名</span>
              <span class="rank-value">{{ userRank || '-' }}</span>
            </div>
            <div class="rank-stats">
              <span>最高分: {{ userHighestScore || 0 }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 使用固定高度容器包裹表格，防止内容变化导致页面抖动 -->
      <div class="table-wrapper">
        <transition name="table-fade" mode="out-in">
          <el-table 
            :key="currentDifficulty" 
            :data="leaderboardData" 
            style="width: 100%" 
            v-loading="loading" 
            stripe
            class="leaderboard-table"
          >
            <el-table-column type="index" label="排名" width="100">
              <template #default="{ $index }">
                <div class="rank-badge" :class="getRankClass($index)">
                  {{ $index + 1 }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="nickname" label="玩家" width="200">
              <template #default="{ row }">
                <div class="player-info">
                  <el-avatar :size="40" :src="row.avatar">
                    {{ row.nickname?.charAt(0) }}
                  </el-avatar>
                  <div class="player-name">{{ row.nickname }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="score" label="分数" sortable width="150">
              <template #default="{ row }">
                <span class="score-value">{{ row.score }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="hitCount" label="命中次数" width="120" />
            <el-table-column prop="difficulty" label="难度" width="100">
              <template #default="{ row }">
                <el-tag :type="getDifficultyType(row.difficulty)">
                  {{ getDifficultyText(row.difficulty) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="gameDate" label="游戏时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.gameDate) }}
              </template>
            </el-table-column>
          </el-table>
        </transition>

        <div class="empty-state" v-if="!loading && leaderboardData.length === 0">
          <el-empty description="暂无数据" />
        </div>
      </div>
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { getLeaderboard, getUserRank } from '../api/leaderboard'
import { getUserInfo } from '../api/auth'
import Header from '../components/ui/Header.vue'
import Footer from '../components/ui/Footer.vue'

const userStore = useUserStore()
const currentDifficulty = ref(1) // 默认显示简单难度
const leaderboardData = ref([])
const loading = ref(false)
const userRank = ref(null)
const userHighestScore = ref(0)

function getRankClass(index) {
  if (index === 0) return 'rank-1'
  if (index === 1) return 'rank-2'
  if (index === 2) return 'rank-3'
  return ''
}

function getDifficultyType(difficulty) {
  const types = { 1: 'success', 2: 'warning', 3: 'danger' }
  return types[difficulty] || 'info'
}

function getDifficultyText(difficulty) {
  const texts = { 1: '简单', 2: '中等', 3: '困难' }
  return texts[difficulty] || '未知'
}

function formatDate(date) {
  return new Date(date).toLocaleString('zh-CN')
}

async function loadLeaderboard() {
  loading.value = true
  try {
    const data = await getLeaderboard(currentDifficulty.value, 50)
    leaderboardData.value = data
  } catch (error) {
    console.error('加载排行榜失败', error)
  } finally {
    loading.value = false
  }
}

async function loadUserRank() {
  if (!userStore.isLoggedIn) return

  try {
    const rank = await getUserRank(userStore.userInfo.id, currentDifficulty.value)
    userRank.value = rank

    const info = await getUserInfo()
    userHighestScore.value = info.highestScore
  } catch (error) {
    console.error('加载用户排名失败', error)
  }
}

onMounted(() => {
  loadLeaderboard()
  loadUserRank()
})
</script>

<style scoped>
.leaderboard {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  width: 100%;
  overflow-x: hidden;
}

.leaderboard-container {
  flex: 1;
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
  /* 确保容器宽度稳定 */
  width: 100%;
  box-sizing: border-box;
}

.leaderboard-container h1 {
  text-align: center;
  color: #333;
  font-size: 48px;
  margin-bottom: 30px;
}

.difficulty-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
  /* 防止闪烁 */
  transform: translateZ(0);
}

.user-rank {
  margin-bottom: 20px;
  /* 防止内容变化导致抖动 */
  transform: translateZ(0);
}

.rank-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rank-number {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
}

.rank-value {
  font-size: 32px;
  color: #ffd700;
}

.rank-stats {
  color: #666;
}

/* 固定高度容器，防止表格内容变化导致页面抖动 */
.table-wrapper {
  min-height: 600px;
  background: white;
  border-radius: 15px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  /* 确保宽度稳定 */
  width: 100%;
  box-sizing: border-box;
  position: relative;
  /* 开启硬件加速 */
  transform: translateZ(0);
}

.leaderboard-table {
  /* 防止表格内容变化导致布局偏移 */
  transform: translateZ(0);
}

/* 表格切换过渡动画 */
.table-fade-enter-active,
.table-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.table-fade-enter-from {
  opacity: 0;
  transform: scale(0.98);
}

.table-fade-leave-to {
  opacity: 0;
  transform: scale(0.98);
}

.player-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.player-name {
  font-weight: bold;
  color: #333;
}

.score-value {
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
}

.rank-badge {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  background: #e0e0e0;
  color: #666;
  /* 防止动画抖动 */
  transform: translateZ(0);
}

.rank-1 {
  background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
  color: white;
  box-shadow: 0 4px 10px rgba(255, 215, 0, 0.5);
}

.rank-2 {
  background: linear-gradient(135deg, #c0c0c0 0%, #e0e0e0 100%);
  color: white;
  box-shadow: 0 4px 10px rgba(192, 192, 192, 0.5);
}

.rank-3 {
  background: linear-gradient(135deg, #cd7f32 0%, #e6a86c 100%);
  color: white;
  box-shadow: 0 4px 10px rgba(205, 127, 50, 0.5);
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
  /* 绝对定位，不影响容器高度 */
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
}

@media (max-width: 768px) {
  .leaderboard-container h1 {
    font-size: 36px;
  }

  .rank-info {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }

  .table-wrapper {
    min-height: 500px;
  }
}
</style>
