import { useState, useEffect, useCallback } from 'react'
import { conversationApi } from '../services/api'
import type { Conversation } from '../types'

export function useConversations(userId: string = 'default') {
  const [conversations, setConversations] = useState<Conversation[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)

  const loadConversations = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const data = await conversationApi.list(userId)
      setConversations(data)
    } catch (err) {
      setError(err as Error)
    } finally {
      setLoading(false)
    }
  }, [userId])

  const createConversation = useCallback(async (title: string = 'New Conversation') => {
    setLoading(true)
    setError(null)
    try {
      const newConversation = await conversationApi.create(userId, title)
      setConversations(prev => [newConversation, ...prev])
      return newConversation
    } catch (err) {
      setError(err as Error)
      throw err
    } finally {
      setLoading(false)
    }
  }, [userId])

  const deleteConversation = useCallback(async (id: string) => {
    setLoading(true)
    setError(null)
    try {
      await conversationApi.delete(id, userId)
      setConversations(prev => prev.filter(c => c.id !== id))
    } catch (err) {
      setError(err as Error)
      throw err
    } finally {
      setLoading(false)
    }
  }, [userId])

  const updateConversationTitle = useCallback(async (id: string, title: string) => {
    setLoading(true)
    setError(null)
    try {
      const updated = await conversationApi.updateTitle(id, title, userId)
      setConversations(prev =>
        prev.map(c => (c.id === id ? updated : c))
      )
    } catch (err) {
      setError(err as Error)
      throw err
    } finally {
      setLoading(false)
    }
  }, [userId])

  useEffect(() => {
    loadConversations()
  }, [loadConversations])

  return {
    conversations,
    loading,
    error,
    loadConversations,
    createConversation,
    deleteConversation,
    updateConversationTitle,
  }
}
