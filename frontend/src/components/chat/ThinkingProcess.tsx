import React, { useState } from 'react'
import { ChevronDown, ChevronRight, Brain, Play, Eye, CheckCircle } from 'lucide-react'
import { cn } from '../../lib/utils'
import type { StreamResponse } from '../../types'

interface ThinkingProcessProps {
  steps: StreamResponse[]
  className?: string
}

export function ThinkingProcess({ steps, className }: ThinkingProcessProps) {
  const [isExpanded, setIsExpanded] = useState(true)

  const getIconForStep = (type: StreamResponse['type']) => {
    switch (type) {
      case 'thought':
        return <Brain size={16} />
      case 'action':
        return <Play size={16} />
      case 'observation':
        return <Eye size={16} />
      default:
        return null
    }
  }

  const getTypeLabel = (type: StreamResponse['type']) => {
    switch (type) {
      case 'thought':
        return 'Thinking'
      case 'action':
        return 'Action'
      case 'observation':
        return 'Observation'
      default:
        return type
    }
  }

  const getTypeColor = (type: StreamResponse['type']) => {
    switch (type) {
      case 'thought':
        return 'text-blue-500'
      case 'action':
        return 'text-orange-500'
      case 'observation':
        return 'text-green-500'
      default:
        return 'text-muted-foreground'
    }
  }

  if (steps.length === 0) {
    return null
  }

  return (
    <div className={cn('border rounded-lg bg-muted/30', className)}>
      <button
        onClick={() => setIsExpanded(!isExpanded)}
        className="w-full flex items-center justify-between px-4 py-3 hover:bg-muted/50 transition-colors"
      >
        <div className="flex items-center gap-2 text-sm font-medium">
          <Brain size={16} className="text-blue-500" />
          <span>Thinking Process</span>
          <span className="text-xs text-muted-foreground">
            ({steps.length} steps)
          </span>
        </div>
        {isExpanded ? (
          <ChevronDown size={16} />
        ) : (
          <ChevronRight size={16} />
        )}
      </button>

      {isExpanded && (
        <div className="border-t px-4 py-3 space-y-3 max-h-96 overflow-y-auto">
          {steps.map((step, index) => (
            <div key={index} className="flex gap-3">
              <div className={cn('flex-shrink-0 mt-0.5', getTypeColor(step.type))}>
                {getIconForStep(step.type)}
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className="text-xs font-medium capitalize">
                    {getTypeLabel(step.type)}
                  </span>
                  {step.iteration && (
                    <span className="text-xs text-muted-foreground">
                      Step {step.iteration}
                    </span>
                  )}
                </div>

                {step.content && (
                  <p className="text-sm text-muted-foreground whitespace-pre-wrap">
                    {step.content}
                  </p>
                )}

                {step.toolName && (
                  <div className="mt-2 p-3 bg-background rounded-md border">
                    <div className="text-xs font-medium text-primary mb-1">
                      Tool: {step.toolName}
                    </div>
                    {step.toolParams && (
                      <pre className="text-xs text-muted-foreground overflow-x-auto">
                        {JSON.stringify(step.toolParams, null, 2)}
                      </pre>
                    )}
                  </div>
                )}

                {step.toolResult && (
                  <div className="mt-2 p-3 bg-background rounded-md border border-green-200 dark:border-green-900">
                    <div className="text-xs font-medium text-green-600 dark:text-green-400 mb-1">
                      <CheckCircle size={12} className="inline mr-1" />
                      Result
                    </div>
                    <p className="text-sm text-muted-foreground">
                      {typeof step.toolResult === 'string'
                        ? step.toolResult
                        : JSON.stringify(step.toolResult, null, 2)}
                    </p>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
