<template>
  <aside class="sidebar">
    <div class="brand">
      <div class="logo"></div>
      <span class="brand-text">智效Agent工作台</span>
    </div>

    <nav class="menu">
      <div
        v-for="item in menuItems"
        :key="item.key"
        class="menu-item"
        :class="{ active: item.key === 'chat', disabled: item.key !== 'chat' }"
        @click="handleClick(item)"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </div>
    </nav>

    <div class="user-panel" @click="handleLogout">
      <div class="avatar">{{ avatarText }}</div>
      <span class="username">{{ auth.username || '用户' }}</span>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatDotRound,
  Collection,
  Cpu,
  HomeFilled,
  Setting,
  Timer,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

const menuItems = [
  { key: 'home', label: '首页', icon: HomeFilled },
  { key: 'knowledge', label: '知识库', icon: Collection },
  { key: 'agent', label: 'Agent管理', icon: Cpu },
  { key: 'history', label: '任务历史', icon: Timer },
  { key: 'settings', label: '设置', icon: Setting },
  { key: 'chat', label: '对话', icon: ChatDotRound },
]

const avatarText = computed(() => (auth.username?.[0] ?? 'U').toUpperCase())

function handleClick(item: (typeof menuItems)[number]) {
  if (item.key !== 'chat') {
    ElMessage.info('即将上线')
  }
}

async function handleLogout() {
  await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: 220px;
  background: var(--color-sidebar-bg);
  color: var(--color-sidebar-text);
  display: flex;
  flex-direction: column;
  padding: 20px 14px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 8px 24px;
}

.logo {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  background: var(--color-primary);
}

.brand-text {
  font-size: 14px;
  font-weight: 600;
}

.menu {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  color: var(--color-sidebar-text);
}

.menu-item.active {
  background: var(--color-sidebar-active);
}

.menu-item.disabled {
  opacity: 0.55;
}

.user-panel {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 8px 4px;
  cursor: pointer;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #4b5563;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.username {
  font-size: 14px;
}
</style>
