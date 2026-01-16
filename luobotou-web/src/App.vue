<script setup>
import { onMounted, onUnmounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useConfigStore } from './stores/config'
import { useGameStore } from './stores/game'
import { useUserStore } from './stores/user'

const route = useRoute()
const configStore = useConfigStore()
const gameStore = useGameStore()
const userStore = useUserStore()

let globalMusic = null
let gameMusic = null
let hasUserInteracted = false // 标记用户是否有过交互

// 初始化音频
function initAudio() {
  if (!globalMusic) {
    globalMusic = new Audio('/src/assets/global.mp3')
    globalMusic.loop = true
    globalMusic.volume = 0.3
  }
  if (!gameMusic) {
    gameMusic = new Audio('/src/assets/game.mp3')
    gameMusic.loop = true
    gameMusic.volume = 0.3
  }
}

// 播放全局音乐
function playGlobalMusic() {
  if (!configStore.musicEnabled) return
  
  initAudio()
  
  if (globalMusic.paused) {
    globalMusic.play().catch(() => {
      // 自动播放失败，等待用户交互
      if (!hasUserInteracted) {
        document.addEventListener('click', handleFirstInteraction, { once: true })
      }
    })
  }
}

// 暂停全局音乐（但不重置进度）
function pauseGlobalMusic() {
  if (globalMusic && !globalMusic.paused) {
    globalMusic.pause()
  }
}

// 播放游戏音乐
function playGameMusic() {
  if (!configStore.musicEnabled) return
  
  initAudio()
  
  if (gameMusic.paused) {
    gameMusic.play().catch(() => {})
  }
}

// 停止游戏音乐
function stopGameMusic() {
  if (gameMusic) {
    gameMusic.pause()
    gameMusic.currentTime = 0
  }
}

// 首次用户交互处理
function handleFirstInteraction() {
  hasUserInteracted = true
  if (configStore.musicEnabled) {
    handleMusicSwitch()
  }
}

// 根据路由和游戏状态控制音乐
function handleMusicSwitch() {
  if (!configStore.musicEnabled) {
    pauseGlobalMusic()
    stopGameMusic()
    return
  }
  
  if (route.path === '/game' && gameStore.isPlaying) {
    // 游戏进行中：播放游戏音乐，暂停全局音乐
    pauseGlobalMusic()
    playGameMusic()
  } else {
    // 其他情况：播放全局音乐，停止游戏音乐
    stopGameMusic()
    playGlobalMusic()
  }
}

// 监听路由变化
watch(() => route.path, () => {
  handleMusicSwitch()
})

// 监听游戏状态变化
watch(() => gameStore.isPlaying, () => {
  handleMusicSwitch()
})

// 监听音乐开关状态
watch(() => configStore.musicEnabled, (enabled) => {
  if (!enabled) {
    pauseGlobalMusic()
    stopGameMusic()
  } else {
    handleMusicSwitch()
  }
})

onMounted(() => {
  // 应用启动时根据当前状态尝试播放音乐
  // 如果自动播放失败，监听用户首次交互后播放
  handleMusicSwitch()
  
  // 监听用户交互事件，以便在首次交互后可以播放音乐
  const events = ['click', 'touchstart', 'keydown']
  events.forEach(event => {
    document.addEventListener(event, handleFirstInteractionIfNotDone, { once: true })
  })
  
  // 如果用户已登录，加载头像
  if (userStore.isLoggedIn && userStore.userInfo) {
    userStore.loadAvatar()
  }
})

// 处理首次交互（仅当还未发生交互时）
function handleFirstInteractionIfNotDone() {
  if (!hasUserInteracted) {
    hasUserInteracted = true
    if (configStore.musicEnabled) {
      handleMusicSwitch()
    }
  }
}

onUnmounted(() => {
  // 清理音频资源
  if (globalMusic) {
    globalMusic.pause()
    globalMusic = null
  }
  if (gameMusic) {
    gameMusic.pause()
    gameMusic = null
  }
})

// 导出给子组件使用
defineExpose({
  playGlobalMusic,
  pauseGlobalMusic,
  playGameMusic,
  stopGameMusic
})
</script>

<template>
  <router-view />
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 浮动滚动条，防止模态框弹出时页面偏移 */
html {
  overflow-y: scroll;
  overflow-x: hidden;
  scrollbar-gutter: stable;
}

/* 让滚动条浮动在内容之上，不占据宽度 */
html,
body {
  overflow-y: overlay;
}

/* 防止 Element Plus Dialog 打开时 body 样式变化导致的偏移 */
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  margin: 0;
  padding: 0;
  width: 100%;
  padding-right: 0 !important;
}

/* 防止 Element Plus 锁定滚动时的样式影响 */
body.el-popup-parent--hidden {
  overflow: hidden !important;
  padding-right: 0 !important;
  width: 100% !important;
}

/* 防止所有 Element Plus 弹出层导致的偏移 */
html.el-popup-parent--hidden,
html.el-popup-parent--hidden body {
  overflow-y: hidden !important;
  padding-right: 0 !important;
  width: 100% !important;
  margin-right: 0 !important;
}

/* 确保弹出层遮罩层不影响布局 */
.el-overlay {
  overflow-y: auto !important;
}

#app {
  width: 100%;
  min-height: 100vh;
  padding-top: 60px;
  position: relative;
}

/* 滚动条浮动样式 - 不占据宽度 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: rgba(144, 147, 153, 0.5);
  border-radius: 3px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(96, 98, 102, 0.7);
}

::-webkit-scrollbar-corner {
  background: transparent;
}

/* Element Plus Message 组件层级 - 确保在模态框之上 */
.el-message {
  z-index: 9999 !important;
}

/* Element Plus MessageBox 层级 */
.el-message-box {
  z-index: 9999 !important;
}

/* Element Plus Notification 层级 */
.el-notification {
  z-index: 9999 !important;
}


</style>
