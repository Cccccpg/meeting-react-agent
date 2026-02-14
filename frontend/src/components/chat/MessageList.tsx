import React from 'react'
import { ScrollArea } from '../ui/ScrollArea'
import { MessageItem } from './MessageItem'
import { ThinkingProcess } from './ThinkingProcess'
import { cn } from '../../lib/utils'
import type { Message as MessageType, StreamResponse } from '../../types'

interface MessageListProps {
  messages: MessageType[]
  currentResponse: string
  currentSteps: StreamResponse[]
  className?: string
  showThinking?: boolean
  showAvatar?: boolean
}

export function MessageList({
  messages,
  currentResponse,
  currentSteps,
  className,
  showThinking = true,
  showAvatar = true
}: MessageListProps) {
  const scrollRef = React.useRef<HTMLDivElement>(null)

  React.useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight
    }
  }, [messages, currentResponse, currentSteps])

  return (
    <ScrollArea className={cn('flex-1', className)} ref={scrollRef}>
      <div className="p-4 space-y-6 max-w-4xl mx-auto">
        {messages.length === 0 && !currentResponse && (
          <div className="flex flex-col items-center justify-center h-full text-center py-12">
            <div className="text-6xl mb-4">🤖</div>
            <h2 className="text-2xl font-semibold mb-2">Welcome to ReAct Agent!</h2>
            <p className="text-muted-foreground max-w-md">
              I can help you with various tasks by thinking through problems step by step
              and using available tools to get things done.
            </p>
          </div>
        )}

        {messages.map((message) => (
          <MessageItem key={message.id} message={message} showAvatar={showAvatar} />
        ))}

        {currentResponse && (
          <div className="flex gap-3 message-enter">
            <div className="flex-shrink-0 w-8 h-8 rounded-full bg-secondary text-secondary-foreground flex items-center justify-center">
              <span className="text-xs">AI</span>
            </div>
            <div className="flex-1 min-w-0">
              <div className="markdown prose prose-sm dark:prose-invert max-w-none px-4 py-3 bg-muted rounded-2xl rounded-bl-sm">
                <ReactMarkdown>{currentResponse}</ReactMarkdown>
              </div>
            </div>
          </div>
        )}
      </div>
    </ScrollArea>
  )
}

import ReactMarkdown from 'react-markdown'
