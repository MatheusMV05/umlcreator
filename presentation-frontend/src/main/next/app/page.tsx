'use client'

import { useEffect, useState } from 'react'
import { useTheme } from 'next-themes'
import { Sun, Moon } from 'lucide-react'
import { ResizableHandle, ResizablePanel, ResizablePanelGroup } from '@/components/ui/resizable'
import { DiagramSidebar } from '@/components/uml/diagram-sidebar'
import { UMLEditor } from '@/components/uml/uml-editor'
import { UMLPreview } from '@/components/uml/uml-preview'
import { EditorToolbar } from '@/components/uml/editor-toolbar'
import { Button } from '@/components/ui/button'
import { useUMLStore } from '@/lib/stores/uml-store'

function ThemeToggle() {
  const { resolvedTheme, setTheme } = useTheme()
  const [mounted, setMounted] = useState(false)
  useEffect(() => setMounted(true), [])

  // Render a placeholder with identical dimensions until the theme is known
  // to avoid server/client HTML mismatch during hydration.
  if (!mounted) {
    return <div className="h-8 w-8" />
  }

  return (
    <Button
      variant="ghost"
      size="icon"
      className="h-8 w-8"
      onClick={() => setTheme(resolvedTheme === 'dark' ? 'light' : 'dark')}
    >
      {resolvedTheme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
    </Button>
  )
}

export default function Home() {
  const loadDiagrams = useUMLStore((s) => s.loadDiagrams)
  useEffect(() => { void loadDiagrams() }, [loadDiagrams])
  return (
    <div className="flex h-screen flex-col bg-background">
      <header className="flex h-14 items-center justify-between border-b border-border px-6">
        <div className="flex items-center gap-3">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary">
            <svg
              viewBox="0 0 24 24"
              fill="none"
              className="h-5 w-5 text-primary-foreground"
              stroke="currentColor"
              strokeWidth="2"
            >
              <rect x="3" y="3" width="7" height="7" rx="1" />
              <rect x="14" y="3" width="7" height="7" rx="1" />
              <rect x="8" y="14" width="8" height="7" rx="1" />
              <line x1="6.5" y1="10" x2="6.5" y2="14" />
              <line x1="17.5" y1="10" x2="17.5" y2="14" />
              <line x1="6.5" y1="14" x2="12" y2="14" />
              <line x1="17.5" y1="14" x2="12" y2="14" />
            </svg>
          </div>
          <h1 className="text-lg font-semibold text-foreground">UMLCreator</h1>
        </div>
        <ThemeToggle />
      </header>

      <div className="flex-1 overflow-hidden">
        <ResizablePanelGroup direction="horizontal">
          <ResizablePanel defaultSize={20} minSize={15} maxSize={30}>
            <DiagramSidebar />
          </ResizablePanel>
          
          <ResizableHandle withHandle />
          
          <ResizablePanel defaultSize={40} minSize={30}>
            <div className="flex h-full flex-col">
              <EditorToolbar />
              <div className="flex-1 overflow-hidden">
                <UMLEditor />
              </div>
            </div>
          </ResizablePanel>
          
          <ResizableHandle withHandle />
          
          <ResizablePanel defaultSize={40} minSize={30}>
            <UMLPreview />
          </ResizablePanel>
        </ResizablePanelGroup>
      </div>
    </div>
  )
}
