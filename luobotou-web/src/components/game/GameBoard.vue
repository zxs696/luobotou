<template>
  <div class="game-board" :class="{ 'paused': isPaused }">
    <div
      v-for="(hole, index) in holes"
      :key="index"
      class="hole"
    >
      <Mole
        v-if="activeMole === index"
        :visible="true"
        :duration="moleDuration"
        @hit="handleHit"
      />
      <div v-else class="hole-empty"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import Mole from './Mole.vue'
import { useConfigStore } from '../../stores/config'

const props = defineProps({
  isPaused: Boolean
})

const emit = defineEmits(['hit', 'miss'])

const configStore = useConfigStore()
const holes = ref(Array(9).fill(null))
const activeMole = ref(-1)
let moleTimer = null

// 使用computed确保响应式更新
const moleDuration = computed(() => configStore.moleDuration)
const moleInterval = computed(() => configStore.moleInterval)

function showRandomMole() {
  if (props.isPaused) return

  activeMole.value = Math.floor(Math.random() * 9)

  moleTimer = setTimeout(() => {
    if (activeMole.value !== -1) {
      emit('miss')
      playMissSound() // 播放未命中音效
      activeMole.value = -1
    }
  }, moleDuration.value)
}

function handleHit() {
  clearTimeout(moleTimer)
  emit('hit')
  activeMole.value = -1
}

function playMissSound() {
  if (configStore.soundEnabled) {
    const audio = new Audio('/src/assets/unhit.mp3')
    audio.volume = 0.5
    audio.play().catch(() => {})
  }
}

let interval = null

function start() {
  interval = setInterval(() => {
    if (props.isPaused) return
    showRandomMole()
  }, moleInterval.value)
}

onUnmounted(() => {
  if (interval) {
    clearInterval(interval)
  }
  if (moleTimer) {
    clearTimeout(moleTimer)
  }
})

onMounted(() => {
  start()
})
</script>

<style scoped>
.game-board {
  display: grid;
  grid-template-columns: repeat(3, 150px);
  grid-template-rows: repeat(3, 150px);
  gap: 20px;
  justify-content: center;
}

.game-board.paused {
  opacity: 0.4;
  pointer-events: none;
  filter: grayscale(0.5);
}

.hole {
  width: 150px;
  height: 150px;
  background: linear-gradient(145deg, #8b4513, #654321);
  border-radius: 50%;
  position: relative;
  cursor: pointer;
  box-shadow: inset 0 10px 20px rgba(0, 0, 0, 0.6),
              inset 0 -3px 10px rgba(139, 69, 19, 0.3),
              0 8px 20px rgba(0, 0, 0, 0.4);
  transition: transform 0.2s ease;
}

.hole:hover {
  transform: scale(1.05);
}

.hole:active {
  transform: scale(0.95);
}

.hole-empty {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: radial-gradient(circle at 35% 35%, #5c3317 0%, #3d2211 50%, #2a1810 100%);
  box-shadow: inset 0 10px 20px rgba(0, 0, 0, 0.8);
}

@media (max-width: 768px) {
  .game-board {
    grid-template-columns: repeat(3, 120px);
    grid-template-rows: repeat(3, 120px);
    gap: 15px;
  }

  .hole {
    width: 120px;
    height: 120px;
  }
}

@media (max-width: 480px) {
  .game-board {
    grid-template-columns: repeat(3, 90px);
    grid-template-rows: repeat(3, 90px);
    gap: 10px;
  }

  .hole {
    width: 90px;
    height: 90px;
  }
}
</style>
