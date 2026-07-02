<template>
  <header class="chat-header">
    <h2>对话</h2>
    <div class="actions">
      <SessionSelector />
      <el-select v-model="chat.modelProvider" size="default" style="width: 140px">
        <el-option label="DeepSeek" value="deepseek" />
        <el-option label="通义千问" value="dashscope" />
      </el-select>
    </div>
  </header>
</template>

<script setup lang="ts">
import SessionSelector from '@/components/chat/SessionSelector.vue'
import { useChatStore } from '@/stores/chat'

const chat = useChatStore()
</script>

<style scoped>
.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 28px 12px;
  border-bottom: 1px solid var(--color-border);
}

.chat-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
