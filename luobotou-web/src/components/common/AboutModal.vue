<template>
  <Teleport to="body">
    <el-dialog
      v-model="visible"
      title="关于"
      width="500px"
      :close-on-click-modal="true"
      :show-close="true"
      :z-index="3000"
      class="about-modal"
      align-center
    >
      <div class="about-content">
        <!-- 顶部大图 -->
        <div class="about-banner">
          <img src="/src/assets/guanyu.jpg" alt="关于" />
        </div>

        <!-- 软件信息 -->
        <div class="about-info">
          <h2 class="app-name">🐹 鼠出没</h2>
          
          <div class="info-list">
            <div class="info-item">
              <span class="label">版本</span>
              <span class="value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="label">类型</span>
              <el-tag type="primary" size="medium">Web</el-tag>
            </div>
            <div class="info-item">
              <span class="label">贡献者</span>
              <div class="contributors">
                <el-tag type="primary" size="medium">余彬彬</el-tag>
                <el-tag type="primary" size="medium">骆杰</el-tag>
              </div>
            </div>
          </div>

          <div class="about-footer">
            <p>一款经典休闲打地鼠游戏，挑战你的反应速度！</p>
            <p class="copyright">© 2026 鼠出没 All Rights Reserved</p>
          </div>
        </div>
      </div>
    </el-dialog>
  </Teleport>
</template>

<script setup>
import { ref } from 'vue'

const visible = ref(false)

function show() {
  visible.value = true
}

defineExpose({
  show
})
</script>

<style scoped>
:deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  padding: 16px 20px;
  margin: 0;
  border-bottom: 1px solid #e8e8e8;
}

:deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 18px;
}

:deep(.el-dialog__body) {
  padding: 0;
}

.about-content {
  display: flex;
  flex-direction: column;
}

.about-banner {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.about-banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.about-info {
  padding: 24px;
  text-align: center;
}

.app-name {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 24px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.info-item .label {
  color: #666;
  font-size: 20px;
  min-width: 50px;
  text-align: right;
}

.info-item .value {
  color: #333;
  font-size: 20px;
  font-weight: 500;
}

.contributors {
  display: flex;
  gap: 8px;
}

.about-footer {
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.about-footer p {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.about-footer .copyright {
  color: #999;
  font-size: 12px;
  margin-bottom: 0;
}
</style>
