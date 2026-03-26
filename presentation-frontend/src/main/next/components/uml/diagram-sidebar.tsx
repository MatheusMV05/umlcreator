'use client'

import { useState, useRef } from 'react'
import { useUMLStore } from '@/lib/stores/uml-store'
import { DIAGRAM_TEMPLATES, type DiagramType } from '@/lib/types/uml'
// DIAGRAM_TEMPLATES used only for type selection UI (list of available types)
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { ScrollArea } from '@/components/ui/scroll-area'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog'
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog'
import { cn } from '@/lib/utils'
import {
  Plus,
  FileCode,
  MoreHorizontal,
  Pencil,
  Trash2,
  ChevronDown,
  Network,
  GitBranch,
  Users,
  Activity,
  Layers,
  Circle,
  Upload,
  FileDown,
} from 'lucide-react'

const DIAGRAM_TYPE_ICONS: Record<DiagramType, React.ComponentType<{ className?: string }>> = {
  class: Network,
  sequence: GitBranch,
  usecase: Users,
  activity: Activity,
  component: Layers,
  state: Circle,
}

const DIAGRAM_TYPE_LABELS: Record<DiagramType, string> = {
  class: 'Class Diagram',
  sequence: 'Sequence Diagram',
  usecase: 'Use Case Diagram',
  activity: 'Activity Diagram',
  component: 'Component Diagram',
  state: 'State Diagram',
}

export function DiagramSidebar() {
  const { diagrams, currentDiagramId, createDiagram, deleteDiagram, renameDiagram, setCurrentDiagram, updateDiagram } = useUMLStore()
  const [newDiagramName, setNewDiagramName] = useState('')
  const [selectedType, setSelectedType] = useState<DiagramType>('class')
  const [isCreateOpen, setIsCreateOpen] = useState(false)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editingName, setEditingName] = useState('')
  const [deleteId, setDeleteId] = useState<string | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)

  const handleImport = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!fileInputRef.current) return
    fileInputRef.current.value = ''
    if (!file) return
    const content = await file.text()
    const name = file.name.replace(/\.puml$/i, '')
    const id = await createDiagram(name, 'class')
    updateDiagram(id, content)
  }

  const handleCreate = () => {
    if (newDiagramName.trim()) {
      createDiagram(newDiagramName.trim(), selectedType)
        .then(() => {
          setNewDiagramName('')
          setSelectedType('class')
          setIsCreateOpen(false)
        })
        .catch(() => {/* error shown via store.error if needed */})
    }
  }

  const handleRename = (id: string) => {
    if (editingName.trim()) {
      renameDiagram(id, editingName.trim())
        .then(() => {
          setEditingId(null)
          setEditingName('')
        })
        .catch(() => {
          setEditingId(null)
          setEditingName('')
        })
    }
  }

  const handleDelete = () => {
    if (deleteId) {
      deleteDiagram(deleteId).finally(() => setDeleteId(null))
    }
  }

  const startEditing = (id: string, name: string) => {
    setEditingId(id)
    setEditingName(name)
  }

  return (
    <div className="flex h-full flex-col border-r border-border bg-muted/20">
      <div className="flex items-center justify-between border-b border-border p-4">
        <h2 className="text-sm font-semibold text-foreground">Diagrams</h2>
        <div className="flex items-center gap-1">
          <input
            ref={fileInputRef}
            type="file"
            accept=".puml,.txt"
            className="hidden"
            onChange={handleImport}
          />
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            title="Import .puml"
            onClick={() => fileInputRef.current?.click()}
          >
            <Upload className="h-4 w-4" />
          </Button>
        <Dialog open={isCreateOpen} onOpenChange={setIsCreateOpen}>
          <DialogTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <Plus className="h-4 w-4" />
            </Button>
          </DialogTrigger>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Create New Diagram</DialogTitle>
              <DialogDescription>
                Choose a diagram type and give it a name.
              </DialogDescription>
            </DialogHeader>
            <div className="grid gap-4 py-4">
              <div className="grid gap-2">
                <label className="text-sm font-medium text-foreground">Diagram Type</label>
                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <Button variant="outline" className="w-full justify-between">
                      <span className="flex items-center gap-2">
                        {(() => {
                          const Icon = DIAGRAM_TYPE_ICONS[selectedType]
                          return <Icon className="h-4 w-4" />
                        })()}
                        {DIAGRAM_TYPE_LABELS[selectedType]}
                      </span>
                      <ChevronDown className="h-4 w-4 opacity-50" />
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent className="w-full">
                    {(Object.keys(DIAGRAM_TEMPLATES) as DiagramType[]).map((type) => {
                      const Icon = DIAGRAM_TYPE_ICONS[type]
                      return (
                        <DropdownMenuItem
                          key={type}
                          onClick={() => setSelectedType(type)}
                        >
                          <Icon className="mr-2 h-4 w-4" />
                          {DIAGRAM_TYPE_LABELS[type]}
                        </DropdownMenuItem>
                      )
                    })}
                  </DropdownMenuContent>
                </DropdownMenu>
              </div>
              <div className="grid gap-2">
                <label className="text-sm font-medium text-foreground">Name</label>
                <Input
                  placeholder="My Diagram"
                  value={newDiagramName}
                  onChange={(e) => setNewDiagramName(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && handleCreate()}
                />
              </div>
            </div>
            <DialogFooter>
              <Button variant="outline" onClick={() => setIsCreateOpen(false)}>
                Cancel
              </Button>
              <Button onClick={handleCreate} disabled={!newDiagramName.trim()}>
                Create
              </Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
        </div>
      </div>

      <ScrollArea className="flex-1">
        <div className="p-2">
          {diagrams.length === 0 ? (
            <div className="flex flex-col items-center justify-center py-8 text-center">
              <FileCode className="mb-2 h-8 w-8 text-muted-foreground/50" />
              <p className="text-sm text-muted-foreground">No diagrams yet</p>
              <p className="text-xs text-muted-foreground/70">
                Click + to create one
              </p>
            </div>
          ) : (
            <div className="space-y-1">
              {diagrams.map((diagram) => (
                <div
                  key={diagram.id}
                  className={cn(
                    'group flex items-center gap-2 rounded-md px-3 py-2 text-sm transition-colors',
                    'hover:bg-accent hover:text-accent-foreground',
                    currentDiagramId === diagram.id && 'bg-accent text-accent-foreground'
                  )}
                >
                  {editingId === diagram.id ? (
                    <Input
                      value={editingName}
                      onChange={(e) => setEditingName(e.target.value)}
                      onBlur={() => handleRename(diagram.id)}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') handleRename(diagram.id)
                        if (e.key === 'Escape') {
                          setEditingId(null)
                          setEditingName('')
                        }
                      }}
                      className="h-6 py-0 text-sm"
                      autoFocus
                    />
                  ) : (
                    <>
                      <button
                        className="flex flex-1 items-center gap-2 text-left"
                        onClick={() => void setCurrentDiagram(diagram.id)}
                      >
                        <FileCode className="h-4 w-4 shrink-0 text-muted-foreground" />
                        <span className="truncate">{diagram.name}</span>
                      </button>
                      <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                          <Button
                            variant="ghost"
                            size="icon"
                            className="h-6 w-6 opacity-0 group-hover:opacity-100"
                          >
                            <MoreHorizontal className="h-4 w-4" />
                          </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                          <DropdownMenuItem
                            onClick={() => startEditing(diagram.id, diagram.name)}
                          >
                            <Pencil className="mr-2 h-4 w-4" />
                            Rename
                          </DropdownMenuItem>
                          <DropdownMenuItem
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
                            <FileDown className="mr-2 h-4 w-4" />
                            Export .puml
                          </DropdownMenuItem>
                          <DropdownMenuSeparator />
                          <DropdownMenuItem
                            className="text-destructive focus:text-destructive"
                            onClick={() => setDeleteId(diagram.id)}
                          >
                            <Trash2 className="mr-2 h-4 w-4" />
                            Delete
                          </DropdownMenuItem>
                        </DropdownMenuContent>
                      </DropdownMenu>
                    </>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </ScrollArea>

      <AlertDialog open={!!deleteId} onOpenChange={(open) => !open && setDeleteId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Diagram</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this diagram? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction onClick={handleDelete} className="bg-destructive text-destructive-foreground hover:bg-destructive/90">
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  )
}
