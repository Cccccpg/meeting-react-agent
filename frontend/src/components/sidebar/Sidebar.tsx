import React, { useState } from 'react'
import { ConversationList } from './ConversationList'
import { useConversations } from '../../hooks/useConversations'
import type { Conversation } from '../../types'

interface SidebarProps {
  activeConversationId?: string
  onConversationSelect: (id: string) => void
  className?: string
}

export function Sidebar({ activeConversationId, onConversationSelect, className }: SidebarProps) {
  const userId = 'default'
  const {
    conversations,
    loading,
    createConversation,
    deleteConversation,
    loadConversations,
  } = useConversations(userId)

  const handleCreateConversation = async () => {
    try {
      const newConv = await createConversation()
      onConversationSelect(newConv.id)
    } catch (error) {
      console.error('Failed to create conversation:', error)
    }
  }

  const handleDeleteConversation = async (id: string) => {
    try {
      await deleteConversation(id)
      if (activeConversationId === id) {
        onConversationSelect('')
      }
    } catch (error) {
      console.error('Failed to delete conversation:', error)
    }
  }

  return (
    <aside className={className}>
      <ConversationList
        conversations={loading ? [] : conversations}
        activeConversationId={activeConversationId}
        onSelectConversation={onConversationSelect}
        onCreateConversation={handleCreateConversation}
        onDeleteConversation={handleDeleteConversation}
      />
    </aside>
  )
}
