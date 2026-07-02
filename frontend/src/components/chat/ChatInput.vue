<template>
  <div class="chat-input-bar">
    <div class="input-wrap">
      <el-input
        v-model="text"
        type="textarea"
        :autosize="{ minRows: 1, maxRows: 4 }"
        placeholder="输入消息..."
        :disabled="disabled"
        @keydown.enter.exact.prevent="send"
      />
      <button class="send-btn" :disabled="disabled || !text.trim()" @click="send">
        <el-icon><Promotion /></el-icon>
      </button>
    </div>
    <button class="mic-btn" disabled title="即将上线">
      <el-icon><Microphone /></el-icon>
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Microphone, Promotion } from '@element-plus/icons-vue'

defineProps<{
  disabled?: boolean
}>()

const emit = defineEmits<{
  send: [content: string]
}>()

const text = ref('')

function send() {
  if (!text.value.trim()) return
  emit('send', text.value)
  text.value = ''
}
</script>

<style scoped>
.chat-input-bar {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  padding: 16px 28px 24px;
  border-top: 1px solid var(--color-border);
}

.input-wrap {
  flex: 1;
  display: flex;
  align-items: flex-end;
  gap: 8px;
  border: 1px solid var(--color-primary);
  border-radius: 12px;
  padding: 8px 12px;
}

.send-btn,
.mic-btn {
  border: none;
  background: transparent;
  color: var(--color-primary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4px;
}

.send-btn:disabled,
.mic-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.mic-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 1px solid var(--color-border);
}
</style>
