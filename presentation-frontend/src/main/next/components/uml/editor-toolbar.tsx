'use client'

import { useUMLStore } from '@/lib/stores/uml-store'
import { Button } from '@/components/ui/button'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import { Switch } from '@/components/ui/switch'
import { Settings, Type, Map, WrapText, FileDown } from 'lucide-react'

function countWords(text: string): number {
  return text.trim() === '' ? 0 : text.trim().split(/\s+/).length
}

export function EditorToolbar() {
  const { getCurrentDiagram, editorSettings, updateEditorSettings } = useUMLStore()
  const diagram = getCurrentDiagram()
  const content = diagram?.content ?? ''
  const charCount = content.length
  const wordCount = countWords(content)

  return (
    <div className="flex items-center justify-between border-b border-border bg-muted/30 px-4 py-2">
      <div className="flex items-center gap-3">
        <span className="text-sm font-medium text-foreground">
          {diagram?.name || 'No diagram selected'}
        </span>
        {diagram && (
          <span className="text-xs text-muted-foreground">
            {charCount} chars · {wordCount} words
          </span>
        )}
      </div>

      <div className="flex items-center gap-2">
        {diagram && (
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            title="Export .puml"
            onClick={() => {
              const blob = new Blob([diagram.content], { type: 'text/plain' })
              const url = URL.createObjectURL(blob)
              const a = document.createElement('a')
              a.href = url
              a.download = `${diagram.name || 'diagram'}.puml`
              document.body.appendChild(a)
              a.click()
              document.body.removeChild(a)
              URL.revokeObjectURL(url)
            }}
          >
            <FileDown className="h-4 w-4" />
          </Button>
        )}
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <Settings className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="w-64">
            <DropdownMenuLabel>Editor Settings</DropdownMenuLabel>
            <DropdownMenuSeparator />

            <div className="px-2 py-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Type className="h-4 w-4" />
                  <span className="text-sm">Font Size</span>
                </div>
                <Select
                  value={String(editorSettings.fontSize)}
                  onValueChange={(value) =>
                    updateEditorSettings({ fontSize: Number(value) })
                  }
                >
                  <SelectTrigger className="h-8 w-20">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {[12, 14, 16, 18, 20].map((size) => (
                      <SelectItem key={size} value={String(size)}>
                        {size}px
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>

            <DropdownMenuSeparator />

            <div className="px-2 py-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Map className="h-4 w-4" />
                  <span className="text-sm">Minimap</span>
                </div>
                <Switch
                  checked={editorSettings.minimap}
                  onCheckedChange={(checked) =>
                    updateEditorSettings({ minimap: checked })
                  }
                />
              </div>
            </div>

            <DropdownMenuSeparator />

            <div className="px-2 py-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <WrapText className="h-4 w-4" />
                  <span className="text-sm">Word Wrap</span>
                </div>
                <Switch
                  checked={editorSettings.wordWrap === 'on'}
                  onCheckedChange={(checked) =>
                    updateEditorSettings({ wordWrap: checked ? 'on' : 'off' })
                  }
                />
              </div>
            </div>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
    </div>
  )
}
