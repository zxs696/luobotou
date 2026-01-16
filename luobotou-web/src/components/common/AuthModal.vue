<template>
  <Teleport to="body">
    <el-dialog
      v-model="visible"
      width="900px"
      :close-on-click-modal="false"
      :show-close="true"
      :z-index="3000"
      class="auth-modal"
      align-center
    >
    <div class="auth-container">
      <!-- Left: Introduction -->
      <div class="auth-left">
        <div class="auth-intro">
          <h1 class="intro-title">🐹 鼠出没</h1>
          <p class="intro-desc">经典休闲打地鼠游戏</p>
          
          <div class="intro-features">
            <div class="feature-item">
              <span class="feature-icon">🎮</span>
              <div class="feature-text">
                <h3>简单易玩</h3>
                <p>点击出现的地鼠获得分数</p>
              </div>
            </div>
            
            <div class="feature-item">
              <span class="feature-icon">⚡</span>
              <div class="feature-text">
                <h3>多种难度</h3>
                <p>简单、中等、困难任你选择</p>
              </div>
            </div>
            
            <div class="feature-item">
              <span class="feature-icon">🏆</span>
              <div class="feature-text">
                <h3>排行榜竞技</h3>
                <p>与全球玩家一较高下</p>
              </div>
            </div>
          </div>
          
          <div class="intro-footer">
            <p>加入我们，开启打地鼠之旅</p>
          </div>
        </div>
      </div>

      <!-- Right: Login/Register Form -->
      <div class="auth-right">
        <div class="auth-form-wrapper">
          <div class="form-header">
            <h2>{{ isLogin ? '欢迎回来' : '欢迎注册' }}</h2>
          </div>

          <!-- Login Form -->
          <div v-show="isLogin" class="form-content">
            <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="0">
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  size="large"
                  prefix-icon="User"
                  clearable
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="submit-btn"
                  @click="handleLogin"
                  :loading="loading"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- Register Form -->
          <div v-show="!isLogin" class="form-content">
            <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="0">
              <el-form-item prop="username">
                <el-input
                  v-model="registerForm.username"
                  placeholder="用户名（4-20位字母、数字或下划线）"
                  size="large"
                  prefix-icon="User"
                  clearable
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="密码（6-20位字母、数字或下划线）"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>
              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="确认密码"
                  size="large"
                  prefix-icon="Lock"
                  show-password
                />
              </el-form-item>
              <el-form-item prop="nickname">
                <el-input
                  v-model="registerForm.nickname"
                  placeholder="昵称（可选）"
                  size="large"
                  prefix-icon="UserFilled"
                  clearable
                />
              </el-form-item>
              <el-form-item prop="email">
                <el-input
                  v-model="registerForm.email"
                  placeholder="邮箱（可选）"
                  size="large"
                  prefix-icon="Message"
                  clearable
                />
              </el-form-item>
              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="submit-btn"
                  @click="handleRegister"
                  :loading="loading"
                >
                  注册
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <!-- Toggle Login/Register -->
          <div class="form-footer">
            <span v-if="isLogin">
              还没有账号？
              <el-button link type="primary" @click="toggleMode">立即注册</el-button>
            </span>
            <span v-else>
              已有账号？
              <el-button link type="primary" @click="toggleMode">立即登录</el-button>
            </span>
          </div>
        </div>
      </div>
    </div>
    </el-dialog>
  </Teleport>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useUserStore } from '../../stores/user'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const visible = ref(false)
const isLogin = ref(true)
const loading = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)
const userStore = useUserStore()
const authStore = useAuthStore()

// Watch authStore to control modal visibility
watch(() => authStore.showAuthModal, (show) => {
  visible.value = show
  if (show) {
    isLogin.value = authStore.authMode === 'login'
  }
})

// Watch visible to update authStore
watch(visible, (show) => {
  if (!show) {
    authStore.closeAuthModal()
  }
})

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度在 4 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '用户名必须是4-20位的字母、数字或下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{6,20}$/, message: '密码必须是6-20位的字母、数字或下划线', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

function show(mode = 'login') {
  isLogin.value = mode === 'login'
  visible.value = true
}

function toggleMode() {
  isLogin.value = !isLogin.value
  // Reset forms
  if (loginFormRef.value) loginFormRef.value.resetFields()
  if (registerFormRef.value) registerFormRef.value.resetFields()
}

async function handleLogin() {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await userStore.login(loginForm.username, loginForm.password)
        const nickname = response.nickname || loginForm.username
        ElMessage.success(`欢迎回来，${nickname}！`)
        visible.value = false
        emit('success')
      } catch (error) {
        ElMessage.error(error.message || '登录失败，请检查用户名和密码')
      } finally {
        loading.value = false
      }
    }
  })
}

async function handleRegister() {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.register({
          username: registerForm.username,
          password: registerForm.password,
          nickname: registerForm.nickname || registerForm.username,
          email: registerForm.email
        })
        ElMessage.success('🎉 注册成功！现在可以登录了')
        isLogin.value = true
        registerFormRef.value.resetFields()
      } catch (error) {
        ElMessage.error(error.message || '注册失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

defineExpose({
  show
})
</script>

<style scoped>
:deep(.el-overlay) {
  z-index: 3000 !important;
}

:deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  margin: auto !important;
  padding: 0;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.3);
  z-index: 3001 !important;
}

:deep(.el-dialog__header) {
  display: none;
}

:deep(.el-dialog__body) {
  padding: 0;
  margin: 0;
}

:deep(.el-overlay) {
  display: flex;
  align-items: center;
  justify-content: center;
}

.auth-container {
  display: flex;
  height: 600px;
}

/* Left Section - Introduction */
.auth-left {
  flex: 1;
  background: #f8f9fa;
  padding: 50px 40px;
  color: #333;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border-right: 1px solid #e8e8e8;
}

.intro-title {
  font-size: 42px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #333;
}

.intro-desc {
  font-size: 18px;
  color: #666;
  margin-bottom: 50px;
}

.intro-features {
  display: flex;
  flex-direction: column;
  gap: 30px;
  margin-bottom: 50px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.feature-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.feature-text h3 {
  font-size: 18px;
  margin-bottom: 5px;
  font-weight: 600;
}

.feature-text p {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

.intro-footer {
  text-align: center;
  color: #999;
  font-size: 14px;
}

/* Right Section - Form */
.auth-right {
  flex: 1;
  padding: 50px 40px;
  background: white;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.auth-form-wrapper {
  max-width: 360px;
  margin: 0 auto;
  width: 100%;
}

.form-header {
  margin-bottom: 30px;
  text-align: center;
}

.form-header h2 {
  font-size: 28px;
  color: #333;
  margin: 0;
}

.form-content {
  margin-bottom: 20px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
}

.form-footer {
  text-align: center;
  color: #666;
  font-size: 14px;
}

/* Mobile Responsive */
@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 95% !important;
    margin: 0 !important;
  }

  .auth-container {
    flex-direction: column;
    height: auto;
    max-height: 90vh;
    overflow-y: auto;
  }

  .auth-left {
    padding: 30px 20px;
  }

  .intro-title {
    font-size: 32px;
  }

  .intro-desc {
    font-size: 16px;
    margin-bottom: 30px;
  }

  .intro-features {
    gap: 20px;
    margin-bottom: 30px;
  }

  .feature-icon {
    font-size: 28px;
  }

  .feature-text h3 {
    font-size: 16px;
  }

  .auth-right {
    padding: 30px 20px;
  }

  .form-header h2 {
    font-size: 24px;
  }
}
</style>
