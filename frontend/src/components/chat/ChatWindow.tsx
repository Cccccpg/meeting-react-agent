import React from 'react'
import { MessageList } from './MessageList'
import { ChatInput } from './ChatInput'
import { ThinkingProcess } from './ThinkingProcess'
import { useChat } from '../../hooks/useChat'
import type { Message } from '../../types'

interface ChatWindowProps {
  conversationId?: string
  onConversationChange?: (id: string) => void
  className?: string
}

export function ChatWindow({ conversationId, onConversationChange, className }: ChatWindowProps) {
  const { messages, currentResponse, currentSteps, loading, sendMessage, clearMessages } = useChat({
    onComplete: () => {
      if (currentSteps.length > 0) {
      }
    },
    onError: (error) => {
      console.error('Chat error:', error)
    },
  })

  const handleSend = (content: string) => {
    sendMessage(content, conversationId, true)
  }

  return (
    <div className={cn('flex flex-col h-full', className)}>
      <div className="flex-1 overflow-hidden flex flex-col">
        <MessageList
          messages={messages}
          currentResponse={currentResponse}
          currentSteps={currentSteps}
        />

        {(currentSteps.length > 0 || loading) && (
          <div className="border-t bg-background p-4">
            <ThinkingProcess steps={currentSteps} />
          </div>
        )}
      </div>

      <ChatInput onSend={handleSend} disabled={loading} />
    </div>
  )
}

function cn(...classes: (string | boolean | undefined)[]) {
  return classes.filter(Boolean).join(' ')
}
