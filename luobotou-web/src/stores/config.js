import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useConfigStore = defineStore('config', () => {
  const difficulty = ref(2)
  const moleDuration = ref(2000)
  const moleInterval = ref(1500)
  const gameDuration = ref(60)
  const soundEnabled = ref(true)
  const musicEnabled = ref(false)

  function updateConfig(config) {
    if (config.difficulty !== undefined) difficulty.value = config.difficulty
    if (config.moleDuration !== undefined) moleDuration.value = config.moleDuration
    if (config.moleInterval !== undefined) moleInterval.value = config.moleInterval
    if (config.gameDuration !== undefined) gameDuration.value = config.gameDuration
    if (config.soundEnabled !== undefined) soundEnabled.value = config.soundEnabled
    if (config.hitsoundEnabled !== undefined) soundEnabled.value = config.hitsoundEnabled === 1
    if (config.musicEnabled !== undefined) musicEnabled.value = config.musicEnabled
    if (config.bgmEnabled !== undefined) musicEnabled.value = config.bgmEnabled === 1
  }

  function toggleSound() {
    soundEnabled.value = !soundEnabled.value
  }

  function toggleMusic() {
    musicEnabled.value = !musicEnabled.value
  }

  return {
    difficulty,
    moleDuration,
    moleInterval,
    gameDuration,
    soundEnabled,
    musicEnabled,
    updateConfig,
    toggleSound,
    toggleMusic
  }
}, {
  persist: {
    key: 'config-store',
    storage: localStorage
  }
})
