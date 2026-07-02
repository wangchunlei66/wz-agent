<template>
  <div class="chat-view">
    <ChatHeader />
    <MessageList :messages="chat.messages" />
    <ChatInput :disabled="chat.streaming" @send="chat.sendMessage" />
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted } from 'vue'
import ChatHeader from '@/components/layout/ChatHeader.vue'
import MessageList from '@/components/chat/MessageList.vue'
import ChatInput from '@/components/chat/ChatInput.vue'
import { useChatStore } from '@/stores/chat'

const chat = useChatStore()

onMounted(async () => {
  await chat.fetchConversations()
  if (!chat.currentConversationId) {
    await chat.newConversation()
  }
})

onBeforeUnmount(() => {
  chat.stopStream()
})
</script>

<style scoped>
.chat-view {
  display: flex;
  flex-direction: column;
  height: 100%;
}
</style>
