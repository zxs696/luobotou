<template>
  <div class="mole-container" :class="{ 'visible': visible }">
    <div class="mole" @click="handleClick">
      <img :src="moleImage" alt="地鼠" class="mole-image" />
      <div v-if="hitEffect" class="hit-effect">+{{ score }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed, onMounted } from 'vue'
import { useConfigStore } from '../../stores/config'
import { useGameStore } from '../../stores/game'

const props = defineProps({
  visible: Boolean,
  duration: {
    type: Number,
    default: 2000
  }
})

const emit = defineEmits(['hit'])

const configStore = useConfigStore()
const gameStore = useGameStore()
const hitEffect = ref(false)
const moleImage = ref('')

// 随机选择地鼠图片
function randomMoleImage() {
  const moleImages = [
    '/src/assets/s1.png',
    '/src/assets/s2.png',
    '/src/assets/s3.png',
    '/src/assets/s4.png'
  ]
  const randomIndex = Math.floor(Math.random() * moleImages.length)
  return moleImages[randomIndex]
}

// 根据当前连击数计算得分（与 game.js 中的 addHit 保持一致）
const score = computed(() => {
  const baseScore = 10
  const comboBonus = Math.floor(gameStore.combo / 5) * 5
  return baseScore + comboBonus
})

watch(() => props.visible, (newVal) => {
  if (newVal) {
    hitEffect.value = false
    moleImage.value = randomMoleImage() // 每次出现时随机选择图片
  }
})

onMounted(() => {
  moleImage.value = randomMoleImage()
})

function handleClick(e) {
  e.stopPropagation()
  if (hitEffect.value) return

  hitEffect.value = true

  if (configStore.soundEnabled) {
    playHitSound()
  }

  setTimeout(() => {
    emit('hit')
  }, 100)
}

function playHitSound() {
  const audio = new Audio('/src/assets/hit.mp3')
  audio.volume = 0.5
  audio.play().catch(() => {})
}
</script>

<style scoped>
.mole-container {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%) translateY(100%);
  transition: transform 0.3s ease-out;
  width: 80%;
  height: 80%;
}

.mole-container.visible {
  transform: translateX(-50%) translateY(0);
}

.mole {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: url('/src/assets/s1.png') 16 16, pointer; /* 锤子光标，16 16 是热点位置 */
  transition: transform 0.1s;
}

.mole:hover {
  transform: scale(1.1);
}

.mole:active {
  transform: scale(0.9);
}

.mole-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  animation: bounce 0.5s ease-in-out infinite alternate;
}

@keyframes bounce {
  0% {
    transform: translateY(0);
  }
  100% {
    transform: translateY(-10px);
  }
}

.hit-effect {
  position: absolute;
  top: -30px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 24px;
  font-weight: bold;
  color: #ffd700;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  animation: floatUp 0.5s ease-out forwards;
  pointer-events: none;
}

@keyframes floatUp {
  0% {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
  100% {
    opacity: 0;
    transform: translateX(-50%) translateY(-30px);
  }
}
</style>
