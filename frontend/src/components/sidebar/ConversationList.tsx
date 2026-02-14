import React, { useState } from 'react'
import { Plus, MessageSquare, Trash2, MoreVertical } from 'lucide-react'
import { Button } from '../ui/Button'
import { ScrollArea } from '../ui/ScrollArea'
import { Separator } from '../ui/Separator'
import { cn, truncate, formatDate } from '../../lib/utils'
import type { Conversation } from '../../types'

interface ConversationListProps {
  conversations: Conversation[]
  activeConversationId?: string
  onSelectConversation: (id: string) => void
  onCreateConversation: () => void
  onDeleteConversation: (id: string) => void
  className?: string
}

export function ConversationList({
  conversations,
  activeConversationId,
  onSelectConversation,
  onCreateConversation,
  onDeleteConversation,
  className
}: ConversationListProps) {
  const [hoveredConversation, setHoveredConversation] = useState<string | null>(null)

  const groupedConversations = conversations.reduce((acc, conv) => {
    const date = formatDate(conv.createdAt)
    if (!acc[date]) {
      acc[date] = []
    }
    acc[date].push(conv)
    return acc
  }, {} as Record<string, Conversation[]>)

  return (
    <div className={cn('flex flex-col h-full bg-muted/30', className)}>
      <div className="p-4">
        <Button
          onClick={onCreateConversation}
          className="w-full justify-start gap-2"
          variant="outline"
        >
          <Plus size={16} />
          New Conversation
        </Button>
      </div>

      <Separator />

      <ScrollArea className="flex-1">
        <div className="p-2 space-y-4">
          {Object.entries(groupedConversations).map(([date, convs]) => (
            <div key={date}>
              <div className="px-3 py-2 text-xs font-medium text-muted-foreground">
                {date}
              </div>
              {convs.map((conv) => (
                <div
                  key={conv.id}
                  className={cn(
                    'group flex items-center gap-3 px-3 py-2.5 rounded-lg cursor-pointer transition-colors',
                    activeConversationId === conv.id
                      ? 'bg-primary text-primary-foreground'
                      : 'hover:bg-muted-foreground/10',
                    conv.id === hoveredConversation && 'hover:bg-muted-foreground/10'
                  )}
                  onClick={() => onSelectConversation(conv.id)}
                  onMouseEnter={() => setHoveredConversation(conv.id)}
                  onMouseLeave={() => setHoveredConversation(null)}
                >
                  <MessageSquare size={16} />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">
                      {conv.title || 'New Conversation'}
                    </p>
                    {conv.messages && conv.messages.length > 0 && (
                      <p className="text-xs opacity-70 truncate">
                        {truncate(conv.messages[conv.messages.length - 1].content, 50)}
                      </p>
                    )}
                  </div>

                  <Button
                    size="icon"
                    variant="ghost"
                    className={cn(
                      'opacity-0 group-hover:opacity-100 transition-opacity h-7 w-7',
                      activeConversationId === conv.id && 'opacity-100'
                    )}
                    onClick={(e) => {
                      e.stopPropagation()
                      if (confirm('Delete this conversation?')) {
                        onDeleteConversation(conv.id)
                      }
                    }}
                  >
                    <Trash2 size={14} />
                  </Button>
                </div>
              ))}
            </div>
          ))}

          {conversations.length === 0 && (
            <div className="px-3 py-8 text-center text-sm text-muted-foreground">
              No conversations yet.<br />
              Create one to get started!
            </div>
          )}
        </div>
      </ScrollArea>
    </div>
  )
}
