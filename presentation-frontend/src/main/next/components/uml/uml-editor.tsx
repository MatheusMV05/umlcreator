'use client'

import { useCallback, useEffect, useState } from 'react'
import Editor, { OnMount } from '@monaco-editor/react'
import { useTheme } from 'next-themes'
import { useUMLStore } from '@/lib/stores/uml-store'
import { Skeleton } from '@/components/ui/skeleton'

export function UMLEditor() {
  const { getCurrentDiagram, updateDiagram, editorSettings } = useUMLStore()
  const diagram = getCurrentDiagram()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const handleEditorMount: OnMount = useCallback((editor) => {
    editor.focus()
  }, [])

  const handleChange = useCallback(
    (value: string | undefined) => {
      if (diagram && value !== undefined) {
        updateDiagram(diagram.id, value)
      }
    },
    [diagram, updateDiagram]
  )

  if (!mounted) {
    return (
      <div className="h-full w-full p-4">
        <Skeleton className="h-full w-full" />
      </div>
    )
  }

  if (!diagram) {
    return (
      <div className="flex h-full items-center justify-center text-muted-foreground">
        <p>Select or create a diagram to start editing</p>
      </div>
    )
  }

  return (
    <div className="h-full w-full">
      <Editor
        height="100%"
        defaultLanguage="plaintext"
        value={diagram.content}
        onChange={handleChange}
        onMount={handleEditorMount}
        theme={resolvedTheme === 'dark' ? 'vs-dark' : 'light'}
        options={{
          fontSize: editorSettings.fontSize,
          minimap: { enabled: editorSettings.minimap },
          wordWrap: editorSettings.wordWrap,
          lineNumbers: 'on',
          scrollBeyondLastLine: false,
          automaticLayout: true,
          padding: { top: 16 },
          folding: true,
          renderLineHighlight: 'all',
          cursorBlinking: 'smooth',
          smoothScrolling: true,
          tabSize: 2,
        }}
      />
    </div>
  )
}
