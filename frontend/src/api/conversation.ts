import request from '@/utils/request'

export interface Conversation {
  id: number
  userId: number
  title: string
  modelProvider: string
  createdAt: string
  updatedAt: string
}

export interface Message {
  id: number
  conversationId: number
  role: 'user' | 'assistant'
  content: string
  createdAt: string
}

export function listConversations() {
  return request.get<{ data: Conversation[] }>('/conversations')
}

export function createConversation(title?: string, modelProvider?: string) {
  return request.post<{ data: Conversation }>('/conversations', { title, modelProvider })
}

export function listMessages(conversationId: number) {
  return request.get<{ data: Message[] }>(`/conversations/${conversationId}/messages`)
}

export function deleteConversation(conversationId: number) {
  return request.delete(`/conversations/${conversationId}`)
}
