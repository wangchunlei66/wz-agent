<template>
  <div class="bubble" :class="role">
    <div v-if="role === 'assistant'" class="assistant-meta">
      <div class="bot-icon">🤖</div>
      <span class="bot-name">智效分析助手</span>
    </div>
    <div class="content">{{ content }}</div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  role: 'user' | 'assistant'
  content: string
}>()
</script>

<style scoped>
.bubble {
  max-width: 72%;
}

.bubble.user {
  margin-left: auto;
}

.bubble.user .content {
  background: var(--color-bubble);
  border-radius: 12px;
  padding: 12px 16px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.bubble.assistant .assistant-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.bot-icon {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #eef2ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.bot-name {
  font-size: 14px;
  font-weight: 600;
}

.bubble.assistant .content {
  background: var(--color-bubble);
  border-radius: 12px;
  padding: 12px 16px;
  line-height: 1.6;
  white-space: pre-wrap;
}
</style>
