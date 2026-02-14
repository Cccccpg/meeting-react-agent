import React from 'react'
import ReactMarkdown from 'react-markdown'
import { Message } from '../../types'
import { cn, formatTimestamp } from '../../lib/utils'
import { User, Bot } from 'lucide-react'

interface MessageItemProps {
  message: Message
  showAvatar?: boolean
}

export function MessageItem({ message, showAvatar = true }: MessageItemProps) {
  const isUser = message.role === 'user'

  return (
    <div
      className={cn(
        'flex gap-3 message-enter',
        isUser ? 'flex-row-reverse' : 'flex-row'
      )}
    >
      {showAvatar && (
        <div
          className={cn(
            'flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center',
            isUser
              ? 'bg-primary text-primary-foreground'
              : 'bg-secondary text-secondary-foreground'
          )}
        >
          {isUser ? <User size={18} /> : <Bot size={18} />}
        </div>
      )}

      <div
        className={cn(
          'flex flex-col gap-1 max-w-[80%]',
          isUser ? 'items-end' : 'items-start'
        )}
      >
        <div
          className={cn(
            'px-4 py-3 rounded-2xl',
            isUser
              ? 'bg-primary text-primary-foreground rounded-br-sm'
              : 'bg-muted text-muted-foreground rounded-bl-sm'
          )}
        >
          {message.role === 'assistant' ? (
            <div className="markdown prose prose-sm dark:prose-invert max-w-none">
              <ReactMarkdown>{message.content}</ReactMarkdown>
            </div>
          ) : (
            <p className="whitespace-pre-wrap">{message.content}</p>
          )}
        </div>
        <span className="text-xs text-muted-foreground">
          {formatTimestamp(message.createdAt)}
        </span>
      </div>
    </div>
  )
}
