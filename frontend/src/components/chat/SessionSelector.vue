<template>
  <div class="session-selector">
    <el-select
      :model-value="chat.currentConversationId ?? undefined"
      placeholder="选择会话"
      style="width: 220px"
      @change="handleChange"
    >
      <el-option
        v-for="item in chat.conversations"
        :key="item.id"
        :label="item.title"
        :value="item.id"
      />
    </el-select>
    <el-button type="primary" plain @click="handleNew">+ 新对话</el-button>
    <el-button
      :disabled="!chat.currentConversationId"
      type="danger"
      plain
      @click="handleDelete"
    >
      删除
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useChatStore } from '@/stores/chat'

const chat = useChatStore()

onMounted(() => {
  chat.fetchConversations()
})

async function handleChange(id: number) {
  await chat.selectConversation(id)
}

async function handleNew() {
  await chat.newConversation()
  ElMessage.success('已创建新对话')
}

async function handleDelete() {
  if (!chat.currentConversationId) return
  await ElMessageBox.confirm('确定删除当前会话吗？', '提示', { type: 'warning' })
  await chat.removeConversation(chat.currentConversationId)
  ElMessage.success('会话已删除')
}
</script>

<style scoped>
.session-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
