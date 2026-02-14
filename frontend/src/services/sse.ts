import type { StreamResponse } from '../types'

export interface SseCallback {
  onStart?: () => void
  onMessage?: (response: StreamResponse) => void
  onError?: (error: Error) => void
  onComplete?: () => void
}

export const sseService = {
  async sendStream(
    request: RequestInit,
    callbacks: SseCallback
  ): Promise<void> {
    try {
      const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'
      const response = await fetch(`${API_BASE_URL}/chat/stream`, request)

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }

      const reader = response.body?.getReader()
      const decoder = new TextDecoder()

      if (!reader) {
        throw new Error('Response body is not readable')
      }

      callbacks.onStart?.()

      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()

        if (done) {
          callbacks.onComplete?.()
          break
        }

        const chunk = decoder.decode(value, { stream: true })
        buffer += chunk

        const lines = buffer.split('\n')
        buffer = lines.pop() || ''

        for (const line of lines) {
          if (line.startsWith('data: ')) {
            const data = line.substring(6)

            if (data === '[DONE]') {
              callbacks.onComplete?.()
              return
            }

            try {
              const parsed = JSON.parse(data) as StreamResponse
              callbacks.onMessage?.(parsed)
            } catch (error) {
              console.error('Failed to parse SSE data:', data, error)
            }
          }
        }
      }
    } catch (error) {
      console.error('SSE error:', error)
      callbacks.onError?.(error as Error)
    }
  },

  async sendChatStream(
    message: string,
    conversationId?: string,
    callbacks: SseCallback
  ): Promise<void> {
    const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'

    const request: RequestInit = {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        message,
        conversationId,
        userId: 'default',
        maxIterations: 10,
      }),
    }

    await this.sendStream(request, callbacks)
  },
}

export default sseService
