export interface StreamHandlers {
  onMessage: (content: string) => void
  onDone: (messageId: number) => void
  onError: (error: Error) => void
}

export function streamChat(
  conversationId: number,
  message: string,
  token: string,
  provider: string,
  handlers: StreamHandlers,
) {
  const params = new URLSearchParams({
    conversationId: String(conversationId),
    message,
    provider,
    token,
  })
  const source = new EventSource(`/api/chat/stream?${params.toString()}`)

  source.addEventListener('message', (event) => {
    try {
      const data = JSON.parse(event.data)
      handlers.onMessage(data.content ?? '')
    } catch {
      handlers.onError(new Error('解析流式消息失败'))
    }
  })

  source.addEventListener('done', (event) => {
    try {
      const data = JSON.parse(event.data)
      handlers.onDone(data.messageId)
    } finally {
      source.close()
    }
  })

  source.onerror = () => {
    handlers.onError(new Error('流式连接中断'))
    source.close()
  }

  return source
}
