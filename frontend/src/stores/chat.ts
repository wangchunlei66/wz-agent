import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Conversation, Message } from '@/api/conversation'
import {
  createConversation,
  deleteConversation,
  listConversations,
  listMessages,
} from '@/api/conversation'
import { streamChat } from '@/api/chat'
import { useAuthStore } from '@/stores/auth'

export const useChatStore = defineStore('chat', () => {
  const conversations = ref<Conversation[]>([])
  const currentConversationId = ref<number | null>(null)
  const messages = ref<Message[]>([])
  const modelProvider = ref<'deepseek' | 'dashscope'>('deepseek')
  const streaming = ref(false)
  let eventSource: EventSource | null = null

  async function fetchConversations() {
    const res = await listConversations()
    conversations.value = res.data.data
    if (!currentConversationId.value && conversations.value.length > 0) {
      currentConversationId.value = conversations.value[0].id
      await fetchMessages(currentConversationId.value)
    }
  }

  async function newConversation() {
    const res = await createConversation('新对话', modelProvider.value)
    const conversation = res.data.data
    conversations.value.unshift(conversation)
    currentConversationId.value = conversation.id
    messages.value = []
    return conversation
  }

  async function selectConversation(id: number) {
    currentConversationId.value = id
    const conversation = conversations.value.find((item) => item.id === id)
    if (conversation) {
      modelProvider.value = conversation.modelProvider as 'deepseek' | 'dashscope'
    }
    await fetchMessages(id)
  }

  async function fetchMessages(conversationId: number) {
    const res = await listMessages(conversationId)
    messages.value = res.data.data
  }

  async function removeConversation(id: number) {
    await deleteConversation(id)
    conversations.value = conversations.value.filter((item) => item.id !== id)
    if (currentConversationId.value === id) {
      currentConversationId.value = conversations.value[0]?.id ?? null
      if (currentConversationId.value) {
        await fetchMessages(currentConversationId.value)
      } else {
        messages.value = []
      }
    }
  }

  function stopStream() {
    eventSource?.close()
    eventSource = null
    streaming.value = false
  }

  async function sendMessage(content: string) {
    if (!content.trim() || streaming.value) return

    const auth = useAuthStore()
    if (!auth.token) return

    let conversationId = currentConversationId.value
    if (!conversationId) {
      const conversation = await newConversation()
      conversationId = conversation.id
    }

    const userMessage: Message = {
      id: Date.now(),
      conversationId,
      role: 'user',
      content: content.trim(),
      createdAt: new Date().toISOString(),
    }
    messages.value.push(userMessage)

    const assistantMessage: Message = {
      id: Date.now() + 1,
      conversationId,
      role: 'assistant',
      content: '',
      createdAt: new Date().toISOString(),
    }
    messages.value.push(assistantMessage)
    streaming.value = true

    eventSource = streamChat(
      conversationId,
      content.trim(),
      auth.token,
      modelProvider.value,
      {
        onMessage: (chunk) => {
          assistantMessage.content += chunk
        },
        onDone: (messageId) => {
          assistantMessage.id = messageId
          streaming.value = false
          eventSource = null
          fetchConversations()
        },
        onError: () => {
          if (!assistantMessage.content) {
            assistantMessage.content = '抱歉，回复生成失败，请稍后重试。'
          }
          streaming.value = false
          eventSource = null
        },
      },
    )
  }

  return {
    conversations,
    currentConversationId,
    messages,
    modelProvider,
    streaming,
    fetchConversations,
    newConversation,
    selectConversation,
    removeConversation,
    sendMessage,
    stopStream,
  }
})
