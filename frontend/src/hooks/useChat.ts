import { useState, useCallback, useRef } from 'react'
import { chatApi } from '../services/api'
import sseService, { SseCallback } from '../services/sse'
import type { ChatRequest, StreamResponse, Message } from '../types'

export interface UseChatOptions {
  onStreamMessage?: (response: StreamResponse) => void
  onComplete?: () => void
  onError?: (error: Error) => void
}

export function useChat(options: UseChatOptions = {}) {
  const [loading, setLoading] = useState(false)
  const [messages, setMessages] = useState<Message[]>([])
  const [currentResponse, setCurrentResponse] = useState<string>('')
  const [currentSteps, setCurrentSteps] = useState<StreamResponse[]>([])
  const abortControllerRef = useRef<AbortController | null>(null)

  const sendMessage = useCallback(async (
    content: string,
    conversationId?: string,
    useStream: boolean = true
  ) => {
    setLoading(true)
    setCurrentResponse('')
    setCurrentSteps([])

    const userMessage: Message = {
      id: Date.now().toString(),
      conversationId: conversationId || '',
      role: 'user',
      content,
      createdAt: new Date().toISOString(),
    }

    setMessages(prev => [...prev, userMessage])

    try {
      if (useStream) {
        const callbacks: SseCallback = {
          onMessage: (response) => {
            options.onStreamMessage?.(response)

            if (response.type === 'thought') {
              setCurrentSteps(prev => [...prev, response])
            } else if (response.type === 'action') {
              setCurrentSteps(prev => [...prev, response])
            } else if (response.type === 'observation') {
              setCurrentSteps(prev => [...prev, response])
            } else if (response.type === 'message_content') {
              setCurrentResponse(response.content || '')
            } else if (response.type === 'message_end') {
              setMessages(prev => [...prev, {
                id: response.messageId || Date.now().toString(),
                conversationId: response.conversationId || '',
                role: 'assistant',
                content: response.content || '',
                createdAt: new Date().toISOString(),
              }])
            }
          },
          onComplete: () => {
            setLoading(false)
            options.onComplete?.()
          },
          onError: (error) => {
            setLoading(false)
            options.onError?.(error)
          },
        }

        await sseService.sendChatStream(content, conversationId, callbacks)
      } else {
        const request: ChatRequest = {
          message: content,
          conversationId,
          userId: 'default',
          enableStream: false,
        }

        const response = await chatApi.send(request)

        const assistantMessage: Message = {
          id: response.messageId,
          conversationId: response.conversationId,
          role: 'assistant',
          content: response.content,
          createdAt: new Date().toISOString(),
        }

        setMessages(prev => [...prev, assistantMessage])
        setCurrentResponse(response.content)
        setLoading(false)
        options.onComplete?.()
      }
    } catch (error) {
      setLoading(false)
      options.onError?.(error as Error)
    }
  }, [options])

  const clearMessages = useCallback(() => {
    setMessages([])
    setCurrentResponse('')
    setCurrentSteps([])
  }, [])

  return {
    messages,
    currentResponse,
    currentSteps,
    loading,
    sendMessage,
    clearMessages,
  }
}
