import axios from 'axios'
import type { Conversation, Message, ChatRequest, ChatResponse } from '../types'

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

export const conversationApi = {
  async list(userId: string = 'default'): Promise<Conversation[]> {
    const response = await api.get('/conversations', { params: { userId } })
    return response.data
  },

  async create(userId: string = 'default', title: string = 'New Conversation'): Promise<Conversation> {
    const response = await api.post('/conversations', null, { params: { userId, title } })
    return response.data
  },

  async get(id: string): Promise<Conversation> {
    const response = await api.get(`/conversations/${id}`)
    return response.data
  },

  async getMessages(id: string, userId: string = 'default'): Promise<Message[]> {
    const response = await api.get(`/conversations/${id}/messages`, { params: { userId } })
    return response.data
  },

  async updateTitle(id: string, title: string, userId: string = 'default'): Promise<Conversation> {
    const response = await api.put(`/conversations/${id}`, { title }, { params: { userId } })
    return response.data
  },

  async delete(id: string, userId: string = 'default'): Promise<void> {
    await api.delete(`/conversations/${id}`, { params: { userId } })
  },
}

export const chatApi = {
  async send(request: ChatRequest): Promise<ChatResponse> {
    const response = await api.post('/chat', {
      ...request,
      userId: request.userId || 'default',
      enableStream: false,
    })
    return response.data
  },
}

export const statusApi = {
  async getStatus() {
    const response = await api.get('/conversations/status')
    return response.data
  },
}

export default api
