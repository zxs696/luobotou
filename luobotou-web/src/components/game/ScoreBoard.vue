<template>
  <div class="score-board">
    <div class="score-item">
      <div class="score-icon">🎯</div>
      <div class="score-info">
        <div class="score-label">分数</div>
        <div class="score-value">{{ score }}</div>
      </div>
    </div>
    <div class="score-item">
      <div class="score-icon">✨</div>
      <div class="score-info">
        <div class="score-label">命中</div>
        <div class="score-value">{{ hitCount }}</div>
      </div>
    </div>
    <div class="score-item combo-item" :class="{ 'active': combo > 0 }">
      <div class="score-icon">🔥</div>
      <div class="score-info">
        <div class="score-label">连击</div>
        <div class="score-value combo">{{ combo }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  score: {
    type: Number,
    default: 0
  },
  hitCount: {
    type: Number,
    default: 0
  },
  combo: {
    type: Number,
    default: 0
  },
  maxCombo: {
    type: Number,
    default: 0
  }
})
</script>

<style scoped>
.score-board {
  display: flex;
  gap: 12px;
  align-items: center;
}

.score-item {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  padding: 12px 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  gap: 12px;
  transition: all 0.3s ease;
  min-width: 100px;
}

.score-item:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
  border-color: rgba(255, 255, 255, 0.3);
}

.score-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 8px rgba(102, 126, 234, 0.5));
}

.score-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.score-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.7);
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 2px;
}

.score-value {
  font-size: 24px;
  font-weight: 800;
  color: white;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  font-family: 'Courier New', monospace;
}

.combo-item.active {
  background: linear-gradient(135deg, rgba(255, 215, 0, 0.2) 0%, rgba(255, 107, 107, 0.2) 100%);
  border-color: rgba(255, 215, 0, 0.5);
  animation: pulse 0.6s ease-in-out;
}

.score-value.combo {
  background: linear-gradient(135deg, #ffd700 0%, #ff6b6b 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(255, 215, 0, 0.7);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 10px rgba(255, 215, 0, 0);
  }
}

@media (max-width: 768px) {
  .score-board {
    flex-direction: column;
    gap: 8px;
  }

  .score-item {
    width: 100%;
    padding: 10px 16px;
  }

  .score-value {
    font-size: 20px;
  }

  .score-icon {
    font-size: 24px;
  }
}
</style>
