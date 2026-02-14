import React, { useState } from 'react'
import { Sidebar } from './components/sidebar/Sidebar'
import { ChatWindow } from './components/chat/ChatWindow'
import { Card } from './components/ui/Card'
import { cn } from './lib/utils'
import './index.css'

function App() {
  const [activeConversationId, setActiveConversationId] = useState<string>()
  const [sidebarOpen, setSidebarOpen] = useState(true)

  const handleConversationSelect = (id: string) => {
    setActiveConversationId(id || undefined)
  }

  return (
    <div className="h-screen w-screen flex flex-col bg-background">
      <header className="h-14 border-b flex items-center px-6 bg-background">
        <div className="flex items-center gap-3">
          <div className="flex items-center gap-2">
            <span className="text-2xl">🤖</span>
            <h1 className="text-xl font-semibold">ReAct Agent</h1>
          </div>
        </div>
        <div className="flex-1" />
        <div
          className="text-xs text-muted-foreground"
          title="Status indicator"
        >
          <span className="inline-flex items-center gap-1.5 px-2 py-1 rounded-full bg-green-100 dark:bg-green-900 text-green-700 dark:text-green-300">
            <span className="relative flex h-2 w-2">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-green-400 opacity-75"></span>
              <span className="relative inline-flex rounded-full h-2 w-2 bg-green-500"></span>
            </span>
            Online
          </span>
        </div>
      </header>

      <main className="flex-1 flex overflow-hidden">
        {sidebarOpen && (
          <div className="w-80 border-r">
            <Sidebar
              activeConversationId={activeConversationId}
              onConversationSelect={handleConversationSelect}
            />
          </div>
        )}

        <div className="flex-1">
          <ChatWindow
            conversationId={activeConversationId}
            onConversationChange={handleConversationSelect}
          />
        </div>
      </main>
    </div>
  )
}

export default App
