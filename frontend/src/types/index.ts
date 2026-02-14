export interface Conversation {
  id: string
  userId: string
  title: string
  createdAt: string
  updatedAt: string
  messages?: Message[]
}

export interface Message {
  id: string
  conversationId: string
  role: 'user' | 'assistant' | 'system' | 'tool'
  content: string
  toolCalls?: Record<string, any>
  createdAt: string
}

export interface ChatRequest {
  conversationId?: string
  userId?: string
  message: string
  enableStream?: boolean
  maxIterations?: number
}

export interface ChatResponse {
  conversationId: string
  messageId: string
  content: string
  done: boolean
  nextThought?: string
}

export interface StreamResponse {
  type: 'start' | 'end' | 'message' | 'thought' | 'action' | 'observation' | 'done' | 'error'
  content?: string
  toolName?: string
  toolParams?: Record<string, any>
  toolResult?: Record<string, any>
  conversationId?: string
  messageId?: string
  done?: boolean
  iteration?: number
}

export interface ToolInfo {
  name: string
  description: string
  inputSchema?: Record<string, any>
}

export interface AgentStep {
  iteration: number
  type: 'thought' | 'action' | 'observation' | 'final_answer'
  content?: string
  toolName?: string
  toolParams?: Record<string, any>
}
