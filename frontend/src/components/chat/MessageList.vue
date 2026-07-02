<template>
  <div ref="containerRef" class="message-list">
    <div v-if="messages.length === 0" class="empty">开始与智效分析助手对话吧</div>
    <div
      v-for="message in messages"
      :key="message.id"
      class="message-row"
      :class="message.role"
    >
      <MessageBubble :role="message.role" :content="message.content" />
      <div v-if="message.role === 'user'" class="user-avatar">{{ avatarText }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import MessageBubble from '@/components/chat/MessageBubble.vue'
import type { Message } from '@/api/conversation'
import { useAuthStore } from '@/stores/auth'

const props = defineProps<{
  messages: Message[]
}>()

const auth = useAuthStore()
const containerRef = ref<HTMLElement>()
const avatarText = computed(() => (auth.username?.[0] ?? 'U').toUpperCase())

watch(
  () => props.messages,
  async () => {
    await nextTick()
    if (containerRef.value) {
      containerRef.value.scrollTop = containerRef.value.scrollHeight
    }
  },
  { deep: true },
)
</script>

<style scoped>
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 24px 28px;
}

.empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-muted);
}

.message-row {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.message-row.user {
  justify-content: flex-end;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #dbeafe;
  color: #1d4ed8;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}
</style>
