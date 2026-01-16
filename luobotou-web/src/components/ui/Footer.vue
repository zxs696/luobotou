<template>
  <div class="footer">
    <div class="footer-content">
      <p>&copy; 2024 鼠出没游戏. All rights reserved.</p>
      <p>基于 Vue 3 + Spring Boot 构建</p>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #2c3e50;
  color: white;
  padding: 30px 0;
  margin-top: auto;
  /* 确保底部宽度稳定 */
  width: 100%;
  /* 防止布局偏移 */
  transform: translateZ(0);
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  padding: 0 20px;
  /* 确保内容宽度稳定 */
  box-sizing: border-box;
}

.footer-content p {
  margin: 5px 0;
  font-size: 14px;
  color: #bdc3c7;
}
</style>
