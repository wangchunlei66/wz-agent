<template>
  <div class="auth-card">
    <h1 class="title">智效Agent工作台</h1>
    <p class="subtitle">企业级智能体协作平台</p>

    <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent>
      <el-form-item prop="username">
        <el-input v-model="form.username" placeholder="用户名" size="large">
          <template #prefix>
            <el-icon><User /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="form.password"
          type="password"
          placeholder="密码"
          size="large"
          show-password
        >
          <template #prefix>
            <el-icon><Lock /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item v-if="mode === 'register'" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          placeholder="确认密码"
          size="large"
          show-password
        >
          <template #prefix>
            <el-icon><Lock /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <div v-if="mode === 'login'" class="options-row">
        <el-checkbox v-model="remember">记住我</el-checkbox>
        <a href="#" class="forgot-link" @click.prevent="emit('forgot')">忘记密码?</a>
      </div>

      <el-button
        type="primary"
        size="large"
        class="submit-btn"
        :loading="loading"
        @click="submit"
      >
        {{ mode === 'login' ? '登录' : '注册' }}
      </el-button>
    </el-form>

    <p class="switch-text">
      <template v-if="mode === 'login'">
        还没有账号？
        <a href="#" @click.prevent="emit('switch', 'register')">立即注册</a>
      </template>
      <template v-else>
        已有账号？
        <a href="#" @click.prevent="emit('switch', 'login')">立即登录</a>
      </template>
    </p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'

defineProps<{
  mode: 'login' | 'register'
  loading: boolean
}>()

const emit = defineEmits<{
  submit: [payload: { username: string; password: string; remember: boolean }]
  switch: [mode: 'login' | 'register']
  forgot: []
}>()

const formRef = ref<FormInstance>()
const remember = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 64, message: '用户名长度需在3-64之间', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 64, message: '密码长度需在6-64之间', trigger: 'blur' },
  ],
  confirmPassword: [
    {
      validator: (_rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

async function submit() {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (!valid) return
    emit('submit', {
      username: form.username,
      password: form.password,
      remember: remember.value,
    })
  })
}
</script>

<style scoped>
.auth-card {
  width: 420px;
  padding: 40px 36px 32px;
  background: var(--color-card-bg);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.title {
  margin: 0;
  text-align: center;
  font-size: 24px;
  font-weight: 700;
}

.subtitle {
  margin: 8px 0 28px;
  text-align: center;
  color: var(--color-text-muted);
  font-size: 14px;
}

.options-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.forgot-link {
  color: var(--color-text-muted);
  font-size: 14px;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  background: var(--color-primary);
  border-color: var(--color-primary);
}

.switch-text {
  margin: 20px 0 0;
  text-align: center;
  color: var(--color-text-muted);
  font-size: 14px;
}

.switch-text a {
  color: var(--color-primary);
  font-weight: 500;
}

:deep(.el-input__wrapper) {
  border-radius: var(--radius-input);
}
</style>
