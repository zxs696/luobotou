<template>
  <div class="timer" :class="{ 'warning': timeLeft <= 10 && timeLeft > 5, 'danger': timeLeft <= 5 }">
    <div class="timer-circle">
      <svg class="timer-svg" viewBox="0 0 100 100">
        <circle
          class="timer-bg"
          cx="50"
          cy="50"
          r="45"
        />
        <circle
          class="timer-progress"
          cx="50"
          cy="50"
          r="45"
          :style="{ strokeDashoffset: getStrokeDashoffset() }"
        />
      </svg>
      <div class="timer-content">
        <div class="timer-icon">⏱️</div>
        <div class="timer-value">{{ formatTime(timeLeft) }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  timeLeft: {
    type: Number,
    default: 60
  },
  totalTime: {
    type: Number,
    default: 60
  }
})

function formatTime(seconds) {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

function getStrokeDashoffset() {
  const circumference = 2 * Math.PI * 45
  const progress = props.timeLeft / (props.totalTime || 60)
  return circumference * (1 - progress)
}
</script>

<style scoped>
.timer {
  display: flex;
  align-items: center;
  justify-content: center;
}

.timer-circle {
  position: relative;
  width: 120px;
  height: 120px;
}

.timer-svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.timer-bg {
  fill: none;
  stroke: rgba(255, 255, 255, 0.1);
  stroke-width: 8;
}

.timer-progress {
  fill: none;
  stroke: url(#gradient);
  stroke-width: 8;
  stroke-linecap: round;
  stroke-dasharray: 283;
  transition: stroke-dashoffset 1s linear, stroke 0.3s ease;
}

.timer-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.timer-icon {
  font-size: 28px;
  margin-bottom: 5px;
  filter: drop-shadow(0 2px 8px rgba(102, 126, 234, 0.5));
}

.timer-value {
  font-size: 24px;
  font-weight: 800;
  color: white;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  font-family: 'Courier New', monospace;
}

/* 警告状态 */
.timer.warning .timer-progress {
  stroke: #fbbf24;
  animation: pulse-warning 1s ease-in-out infinite;
}

.timer.warning .timer-circle {
  animation: shake 0.5s ease-in-out infinite;
}

/* 危险状态 */
.timer.danger .timer-progress {
  stroke: #ef4444;
  animation: pulse-danger 0.5s ease-in-out infinite;
}

.timer.danger .timer-circle {
  animation: shake 0.3s ease-in-out infinite;
}

.timer.danger .timer-value {
  color: #ef4444;
  animation: blink 0.5s ease-in-out infinite;
}

@keyframes pulse-warning {
  0%, 100% {
    filter: drop-shadow(0 0 5px #fbbf24);
  }
  50% {
    filter: drop-shadow(0 0 15px #fbbf24);
  }
}

@keyframes pulse-danger {
  0%, 100% {
    filter: drop-shadow(0 0 5px #ef4444);
  }
  50% {
    filter: drop-shadow(0 0 20px #ef4444);
  }
}

@keyframes shake {
  0%, 100% {
    transform: translateX(0);
  }
  25% {
    transform: translateX(-3px);
  }
  75% {
    transform: translateX(3px);
  }
}

@keyframes blink {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

@media (max-width: 768px) {
  .timer-circle {
    width: 100px;
    height: 100px;
  }

  .timer-icon {
    font-size: 24px;
  }

  .timer-value {
    font-size: 20px;
  }
}
</style>
