<template>
  <div class="login-page">
    <AuthCard
      :mode="mode"
      :loading="loading"
      @submit="handleSubmit"
      @switch="switchMode"
      @forgot="handleForgot"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthCard from '@/components/auth/AuthCard.vue'
import { login, register } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const mode = ref<'login' | 'register'>('login')
const loading = ref(false)

function switchMode(next: 'login' | 'register') {
  mode.value = next
}

function handleForgot() {
  ElMessage.info('忘记密码功能敬请期待')
}

async function handleSubmit(payload: { username: string; password: string; remember: boolean }) {
  loading.value = true
  try {
    const res =
      mode.value === 'login'
        ? await login(payload.username, payload.password)
        : await register(payload.username, payload.password)
    auth.setAuth(res.data.data.token, res.data.data.username, payload.remember)
    ElMessage.success(mode.value === 'login' ? '登录成功' : '注册成功')
    router.push('/chat')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-page-bg);
}
</style>
