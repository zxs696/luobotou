<template>
  <div class="game">
    <Header />
    <div class="game-container">
      <!-- 游戏标题区 -->
      <div class="game-header">
        <div class="title-wrapper">
          <div class="title-icon">🐹</div>
          <h1 class="game-title">打地鼠挑战</h1>
        </div>
        <button class="settings-btn" @click="openSettings">
          <el-icon><Setting /></el-icon>
        </button>
      </div>

      <!-- 游戏控制面板 -->
      <div class="game-control-panel">
        <div class="control-left">
          <Timer :timeLeft="gameStore.timeLeft" :totalTime="gameStore.initialTime" />
          <div class="difficulty-badge" :class="`difficulty-${configStore.difficulty}`">
            <span class="badge-label">难度</span>
            <span class="badge-value">{{ getDifficultyText(configStore.difficulty) }}</span>
          </div>
        </div>
        
        <div class="control-center">
          <button 
            class="game-btn pause" 
            @click="pauseGame" 
            :disabled="!gameStore.isPlaying || gameStore.isPaused"
            v-if="gameStore.isPlaying && !gameStore.isPaused"
          >
            <span class="btn-icon">⏸</span>
            <span>暂停</span>
          </button>
          <button 
            class="game-btn resume" 
            @click="resumeGame" 
            :disabled="!gameStore.isPaused"
            v-if="gameStore.isPaused"
          >
            <span class="btn-icon">▶</span>
            <span>继续</span>
          </button>
          <button 
            class="game-btn stop" 
            @click="endGame" 
            :disabled="!gameStore.isPlaying"
            v-if="gameStore.isPlaying"
          >
            <span class="btn-icon">⏹</span>
            <span>结束</span>
          </button>
        </div>
        
        <div class="control-right">
          <ScoreBoard
            :score="gameStore.score"
            :hitCount="gameStore.hitCount"
            :combo="gameStore.combo"
            :maxCombo="gameStore.maxCombo"
          />
        </div>
      </div>

      <!-- 游戏区域 -->
      <div class="game-area-wrapper">
        <div class="game-area">
          <GameBoard
            v-if="gameStore.isPlaying"
            :isPaused="gameStore.isPaused"
            @hit="handleHit"
            @miss="handleMiss"
          />
          <div v-else class="game-start-screen">
            <div class="start-content">
              <h2 class="start-title">
                <span class="title-emoji">🐹</span>
                {{ gameStore.score > 0 ? '游戏结束' : '点击开始' }}
              </h2>
              
              <div class="result-stats" v-if="gameStore.score > 0">
                <div class="stat-item">
                  <div class="stat-label">得分</div>
                  <div class="stat-value">{{ gameStore.score }}</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">命中率</div>
                  <div class="stat-value">{{ getAccuracy() }}%</div>
                </div>
                <div class="stat-item">
                  <div class="stat-label">最高连击</div>
                  <div class="stat-value">{{ gameStore.maxCombo }}</div>
                </div>
              </div>
              
              <button class="start-game-btn" @click="startGame">
                {{ gameStore.score > 0 ? '再来一局' : '开始游戏' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <teleport to="body">
      <div v-if="showSettings" class="settings-overlay" @click.self="closeSettings">
        <div class="settings-dialog" @click.stop>
          <div class="settings-header">
            <h3>游戏设置</h3>
            <button class="close-btn" @click="closeSettings">×</button>
          </div>
          <div class="settings-content">
            <div class="form-group">
              <label>难度</label>
              <select v-model="configStore.difficulty" @change="handleDifficultyChange">
                <option value="1">简单</option>
                <option value="2">中等</option>
                <option value="3">困难</option>
              </select>
            </div>
            <div class="form-group">
              <label>游戏时长</label>
              <input 
                type="number" 
                v-model="configStore.gameDuration" 
                :min="30" 
                :max="300" 
                :step="10"
              />
              <span class="unit">秒</span>
            </div>
            <div class="form-group">
              <label>击打音效</label>
              <input 
                type="checkbox" 
                v-model="configStore.soundEnabled"
              />
            </div>
            <div class="form-group">
              <label>背景音乐</label>
              <input 
                type="checkbox" 
                v-model="configStore.musicEnabled"
              />
            </div>
          </div>
          <div class="settings-footer">
            <button class="btn btn-secondary" @click="closeSettings">关闭</button>
            <button class="btn btn-primary" @click="saveSettings">保存</button>
          </div>
        </div>
      </div>
    </teleport>

    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useGameStore } from '../stores/game'
import { useConfigStore } from '../stores/config'
import { useUserStore } from '../stores/user'
import { submitScore, updateGameConfig, getGameConfig } from '../api/game'
import { ElMessageBox } from 'element-plus'
import message from '../utils/message'
import { Setting } from '@element-plus/icons-vue'
import Header from '../components/ui/Header.vue'
import Footer from '../components/ui/Footer.vue'
import Timer from '../components/game/Timer.vue'
import ScoreBoard from '../components/game/ScoreBoard.vue'
import GameBoard from '../components/game/GameBoard.vue'

const gameStore = useGameStore()
const configStore = useConfigStore()
const userStore = useUserStore()
const showSettings = ref(false)
let timerInterval = null

function getDifficultyText(difficulty) {
  const texts = { 1: '简单', 2: '中等', 3: '困难' }
  return texts[difficulty] || '中等'
}

function getAccuracy() {
  const total = gameStore.hitCount + gameStore.missCount
  if (total === 0) return 0
  return Math.round((gameStore.hitCount / total) * 100)
}

function closeSettings() {
  showSettings.value = false
}

function openSettings() {
  showSettings.value = true
}

function startGame() {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
  
  gameStore.startGame()
  gameStore.setDifficulty(configStore.difficulty)
  gameStore.setInitialTime(configStore.gameDuration)

  timerInterval = setInterval(() => {
    if (!gameStore.isPaused) {
      gameStore.updateTime()
      if (gameStore.timeLeft === 0) {
        endGame(false)
      }
    }
  }, 1000)
}

function pauseGame() {
  gameStore.pauseGame()
}

function resumeGame() {
  gameStore.resumeGame()
}

async function endGame(manual = true) {
  clearInterval(timerInterval)
  timerInterval = null
  
  const finalScore = gameStore.score
  const finalHitCount = gameStore.hitCount
  const finalMissCount = gameStore.missCount
  const finalMaxCombo = gameStore.maxCombo
  const actualDuration = gameStore.getActualDuration()
  
  gameStore.endGame()
  
  if (userStore.isLoggedIn && finalScore > 0) {
    try {
      if (manual) {
        await ElMessageBox.confirm(
          '是否保存本次游戏记录？',
          '游戏结束',
          {
            confirmButtonText: '保存',
            cancelButtonText: '不保存',
            type: 'info',
            distinguishCancelAndClose: true
          }
        )
      }
      
      await submitScore({
        score: finalScore,
        hitCount: finalHitCount,
        missCount: finalMissCount,
        duration: actualDuration,
        difficulty: configStore.difficulty,
        gameMode: 'classic',
        startedAt: gameStore.actualStartTime,
        endedAt: gameStore.actualEndTime
      })
      message.success('分数已提交')
    } catch (action) {
      if (action === 'cancel') {
        message.info('已取消保存')
      } else {
        console.error('提交分数失败', action)
      }
    }
  }
}

function handleHit() {
  gameStore.addHit()
}

function handleMiss() {
  gameStore.addMiss()
}

function handleDifficultyChange() {
  const configs = {
    1: { moleDuration: 3000, moleInterval: 2000 },
    2: { moleDuration: 2000, moleInterval: 1500 },
    3: { moleDuration: 1000, moleInterval: 800 }
  }
  configStore.updateConfig(configs[configStore.difficulty])
}

async function saveSettings() {
  if (userStore.isLoggedIn) {
    try {
      await updateGameConfig({
        difficulty: configStore.difficulty,
        moleDuration: configStore.moleDuration,
        moleInterval: configStore.moleInterval,
        gameDuration: configStore.gameDuration,
        hitsoundEnabled: configStore.soundEnabled ? 1 : 0,
        bgmEnabled: configStore.musicEnabled ? 1 : 0
      })
      message.success('设置已保存')
    } catch (error) {
      console.error('保存设置失败', error)
    }
  }
  closeSettings()
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    try {
      const config = await getGameConfig(configStore.difficulty)
      configStore.updateConfig(config)
    } catch (error) {
      console.error('加载配置失败', error)
    }
  }
})

onUnmounted(() => {
  clearInterval(timerInterval)
})
</script>

<style scoped>
.game {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

/* 背景动态效果 */
.game::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(102, 126, 234, 0.1) 0%, transparent 70%);
  animation: rotate 30s linear infinite;
}

@keyframes rotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.game-container {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  width: 100%;
  position: relative;
  z-index: 1;
}

/* 游戏标题 */
.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 0 20px;
}

.title-wrapper {
  display: flex;
  align-items: center;
  gap: 15px;
}

.title-icon {
  font-size: 48px;
  animation: bounce 2s ease-in-out infinite;
}

.game-title {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 2px;
  text-shadow: 0 0 30px rgba(102, 126, 234, 0.5);
}

.settings-btn {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.settings-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: rotate(90deg) scale(1.1);
}

/* 控制面板 */
.game-control-panel {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 20px;
  margin-bottom: 30px;
  align-items: center;
}

.control-left,
.control-right {
  display: flex;
  gap: 15px;
  align-items: center;
}

.control-right {
  justify-content: flex-end;
}

.difficulty-badge {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.difficulty-badge:hover {
  transform: scale(1.05);
  background: rgba(255, 255, 255, 0.15);
}

.badge-label {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.7);
  text-transform: uppercase;
  letter-spacing: 1.5px;
  font-weight: 600;
  margin-bottom: 2px;
}

.badge-value {
  font-size: 22px;
  font-weight: 800;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  font-family: 'Courier New', monospace;
}

.difficulty-1 .badge-value { color: #10b981; }
.difficulty-2 .badge-value { color: #fbbf24; }
.difficulty-3 .badge-value { color: #ef4444; }

/* 游戏按钮 */
.control-center {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.game-btn {
  padding: 14px 32px;
  border-radius: 15px;
  border: none;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
}

.game-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.game-btn:hover::before {
  left: 100%;
}

.game-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.game-btn.primary:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 15px 40px rgba(102, 126, 234, 0.6);
}

.game-btn.pause {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
  box-shadow: 0 10px 30px rgba(251, 191, 36, 0.4);
}

.game-btn.resume {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 10px 30px rgba(16, 185, 129, 0.4);
}

.game-btn.stop {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 10px 30px rgba(239, 68, 68, 0.4);
}

.game-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

.btn-icon {
  font-size: 18px;
}

/* 游戏区域包裹器 */
.game-area-wrapper {
  display: flex;
  justify-content: center;
  width: 100%;
}

/* 游戏区域 */
.game-area {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 30px;
  padding: 50px 30px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

/* 开始界面 */
.game-start-screen {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.start-content {
  text-align: center;
  color: white;
}

.start-icon,
.result-icon {
  font-size: 120px;
  margin-bottom: 30px;
  animation: float 3s ease-in-out infinite;
  filter: drop-shadow(0 10px 30px rgba(102, 126, 234, 0.5));
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

.start-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
}

.title-emoji {
  font-size: 48px;
  filter: drop-shadow(0 4px 12px rgba(102, 126, 234, 0.4));
  /* 确保 emoji 可见 */
  color: #fbbf24;
  text-shadow: 0 0 10px rgba(251, 191, 36, 0.8);
}

/* 结果统计 */
.result-stats {
  display: flex;
  gap: 30px;
  margin-bottom: 40px;
  justify-content: center;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 1.5px;
  font-weight: 500;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 开始游戏按钮 */
.start-game-btn {
  padding: 18px 48px;
  font-size: 20px;
  font-weight: 600;
  border-radius: 50px;
  border: none;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  position: relative;
  overflow: hidden;
}

.start-game-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.start-game-btn:hover::before {
  left: 100%;
}

.start-game-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.6);
}

.start-game-btn:active {
  transform: translateY(-1px);
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

/* 设置对话框样式 */
.settings-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(5px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.settings-dialog {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 25px;
  width: 90%;
  max-width: 450px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.3);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.settings-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-bottom: none;
}

.settings-header h3 {
  margin: 0;
  font-size: 22px;
  color: white;
  font-weight: 700;
  letter-spacing: 1px;
}

.close-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: rotate(90deg);
}

.settings-content {
  padding: 30px;
}

.form-group {
  margin-bottom: 25px;
}

.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 15px;
  transition: all 0.3s ease;
  background: white;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.form-group input[type="checkbox"] {
  width: auto;
  margin-right: 10px;
  width: 20px;
  height: 20px;
  cursor: pointer;
}

.unit {
  margin-left: 10px;
  color: #666;
  font-weight: 500;
}

.settings-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 30px;
  background-color: #f8f9fa;
  border-top: 1px solid #e0e0e0;
}

.btn {
  padding: 12px 28px;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background-color: #e0e0e0;
  color: #606266;
}

.btn-secondary:hover {
  background-color: #d0d0d0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .game-control-panel {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .control-left,
  .control-center,
  .control-right {
    justify-content: center;
  }

  .result-stats {
    flex-direction: column;
  }

  .stat-card {
    width: 100%;
    max-width: 300px;
  }
}

@media (max-width: 768px) {
  .game-title {
    font-size: 32px;
  }

  .title-icon {
    font-size: 36px;
  }

  .game-area {
    padding: 20px;
    max-width: 550px;
  }

  .game-btn {
    padding: 12px 24px;
    font-size: 14px;
  }

  .start-title {
    font-size: 36px;
  }

  .start-icon,
  .result-icon {
    font-size: 80px;
  }

  .start-game-btn {
    padding: 16px 40px;
    font-size: 18px;
  }

  .stat-value {
    font-size: 24px;
  }

  .difficulty-badge {
    padding: 10px 20px;
  }
}
</style>
