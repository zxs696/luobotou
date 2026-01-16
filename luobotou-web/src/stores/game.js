import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useGameStore = defineStore('game', () => {
  const score = ref(0)
  const timeLeft = ref(60)
  const initialTime = ref(60)
  const isPlaying = ref(false)
  const isPaused = ref(false)
  const hitCount = ref(0)
  const missCount = ref(0)
  const combo = ref(0)
  const maxCombo = ref(0)
  const difficulty = ref(2)
  const actualStartTime = ref(null)
  const actualEndTime = ref(null)
  const totalPausedTime = ref(0)
  let pauseStartTime = null

  function startGame() {
    score.value = 0
    isPlaying.value = true
    isPaused.value = false
    hitCount.value = 0
    missCount.value = 0
    combo.value = 0
    maxCombo.value = 0
    actualStartTime.value = new Date().toISOString()
    actualEndTime.value = null
    totalPausedTime.value = 0
    pauseStartTime = null
  }

  function pauseGame() {
    isPaused.value = true
    pauseStartTime = Date.now()
  }

  function resumeGame() {
    isPaused.value = false
    if (pauseStartTime) {
      totalPausedTime.value += Math.floor((Date.now() - pauseStartTime) / 1000)
      pauseStartTime = null
    }
  }

  function endGame() {
    isPlaying.value = false
    isPaused.value = false
    actualEndTime.value = new Date().toISOString()
    timeLeft.value = initialTime.value
  }

  function getActualDuration() {
    if (!actualStartTime.value) return 0
    const endTime = actualEndTime.value ? new Date(actualEndTime.value) : new Date()
    const startTime = new Date(actualStartTime.value)
    const actualDuration = Math.floor((endTime - startTime) / 1000) - totalPausedTime.value
    return Math.max(0, actualDuration)
  }

  function addHit() {
    hitCount.value++
    combo.value++
    if (combo.value > maxCombo.value) {
      maxCombo.value = combo.value
    }
    const baseScore = 10
    const comboBonus = Math.floor(combo.value / 5) * 5
    score.value += baseScore + comboBonus
  }

  function addMiss() {
    missCount.value++
    combo.value = 0
  }

  function updateTime() {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      endGame()
    }
  }

  function setDifficulty(level) {
    difficulty.value = level
  }

  function setInitialTime(time) {
    initialTime.value = time
    timeLeft.value = time
  }

  return {
    score,
    timeLeft,
    initialTime,
    isPlaying,
    isPaused,
    hitCount,
    missCount,
    combo,
    maxCombo,
    difficulty,
    actualStartTime,
    actualEndTime,
    totalPausedTime,
    startGame,
    pauseGame,
    resumeGame,
    endGame,
    getActualDuration,
    addHit,
    addMiss,
    updateTime,
    setDifficulty,
    setInitialTime
  }
})
