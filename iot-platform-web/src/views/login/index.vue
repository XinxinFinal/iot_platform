<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Lock, User, Check } from '@element-plus/icons-vue'

const router = useRouter()
const { t } = useI18n()
const userStore = useUserStore()

const loginForm = reactive({
  username: '',
  password: ''
})

const loading = ref(false)
const formRef = ref(null)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    await userStore.login(loginForm.username, loginForm.password)

    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error) {
    console.error('Login failed:', error)
  } finally {
    loading.value = false
  }
}

const handleKeydown = (e) => {
  if (e.key === 'Enter') {
    handleLogin()
  }
}

onMounted(() => {
  loginForm.username = 'admin'
  loginForm.password = 'mysql8'
})
</script>

<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <div class="login-card__header">
          <div class="login-card__logo">
            <svg viewBox="0 0 48 48" width="40" height="40">
              <circle cx="24" cy="24" r="22" fill="#2563EB"/>
              <path d="M14 24 L20 30 L34 18" stroke="#fff" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <h1 class="login-card__title">IoT Platform</h1>
          <p class="login-card__subtitle">物联网设备管理平台</p>
        </div>

        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keydown.enter="handleKeydown"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              :loading="loading"
              class="login-form__submit"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-card__footer">
          <p>默认账号: admin / mysql8</p>
        </div>
      </div>

      <div class="login-info">
        <h2>IoT Platform</h2>
        <p>专业的物联网设备管理解决方案</p>
        <ul>
          <li>
            <el-icon><Check /></el-icon>
            设备管理
          </li>
          <li>
            <el-icon><Check /></el-icon>
            实时数据监控
          </li>
          <li>
            <el-icon><Check /></el-icon>
            规则引擎
          </li>
          <li>
            <el-icon><Check /></el-icon>
            消息通知
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-page);
}

.login-container {
  display: flex;
  gap: 80px;
  align-items: center;
  padding: 40px;
}

.login-card {
  width: 360px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 32px;

  &__header {
    text-align: center;
    margin-bottom: 24px;
  }

  &__logo {
    margin-bottom: 12px;
  }

  &__title {
    font-size: 20px;
    font-weight: 600;
    color: var(--text-primary);
    margin: 0 0 6px;
  }

  &__subtitle {
    font-size: 13px;
    color: var(--text-secondary);
    margin: 0;
  }

  &__footer {
    text-align: center;
    margin-top: 16px;
    font-size: 12px;
    color: var(--text-disabled);
  }
}

.login-form {
  &__submit {
    width: 100%;
    height: 40px;
    font-size: 14px;
  }
}

.login-info {
  color: var(--text-primary);
  max-width: 280px;

  h2 {
    font-size: 28px;
    font-weight: 700;
    margin: 0 0 8px;
  }

  p {
    font-size: 14px;
    color: var(--text-secondary);
    margin: 0 0 24px;
  }

  ul {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 14px;
      color: var(--text-regular);
      margin-bottom: 12px;

      .el-icon {
        font-size: 16px;
        color: var(--success);
      }
    }
  }
}

@media (max-width: 900px) {
  .login-info {
    display: none;
  }
}
</style>