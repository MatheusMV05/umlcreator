'use client'

import { create } from 'zustand'
import { persist } from 'zustand/middleware'
import type { UMLDiagram, EditorSettings } from '@/lib/types/uml'
import { DIAGRAM_TEMPLATES, type DiagramType } from '@/lib/types/uml'
import { diagramApi } from '@/lib/api/diagram-api'

// Module-level timer so rapid keystrokes collapse into a single backend call.
let saveTimer: ReturnType<typeof setTimeout> | null = null

interface UMLState {
  diagrams: UMLDiagram[]
  currentDiagramId: string | null
  editorSettings: EditorSettings
  loading: boolean
  error: string | null

  // Actions
  loadDiagrams: () => Promise<void>
  createDiagram: (name: string, type: DiagramType) => Promise<string>
  updateDiagram: (id: string, content: string) => void
  deleteDiagram: (id: string) => Promise<void>
  renameDiagram: (id: string, name: string) => Promise<void>
  setCurrentDiagram: (id: string | null) => Promise<void>
  updateEditorSettings: (settings: Partial<EditorSettings>) => void
  getCurrentDiagram: () => UMLDiagram | null
}

export const useUMLStore = create<UMLState>()(
  persist(
    (set, get) => ({
      diagrams: [],
      currentDiagramId: null,
      loading: false,
      error: null,
      editorSettings: {
        fontSize: 14,
        minimap: false,
        wordWrap: 'on',
      },

      loadDiagrams: async () => {
        set({ loading: true, error: null })
        try {
          const summaries = await diagramApi.list()
          let resolvedCurrentId: string | null = null
          set((state) => {
            const serverIds = new Set(summaries.map((s) => s.id))
            const existing = new Map(state.diagrams.map((d) => [d.id, d]))
            const merged = summaries.map((s) => {
              const local = existing.get(s.id)
              return local ?? {
                id: s.id,
                name: s.name,
                content: '',
                createdAt: new Date(s.updatedAt),
                updatedAt: new Date(s.updatedAt),
              }
            })
            resolvedCurrentId = serverIds.has(state.currentDiagramId ?? '')
              ? state.currentDiagramId
              : merged[0]?.id ?? null
            return { diagrams: merged, currentDiagramId: resolvedCurrentId, loading: false }
          })
          // Fetch content for the active diagram so the editor is populated on reload.
          if (resolvedCurrentId) {
            const existing = get().diagrams.find((d) => d.id === resolvedCurrentId)
            if (!existing?.content) {
              const detail = await diagramApi.get(resolvedCurrentId).catch(() => null)
              if (detail) {
                set((state) => ({
                  diagrams: state.diagrams.map((d) =>
                    d.id === resolvedCurrentId
                      ? { ...d, content: detail.code, name: detail.name, updatedAt: new Date(detail.updatedAt) }
                      : d
                  ),
                }))
              }
            }
          }
        } catch (err) {
          set({ error: String(err), loading: false })
        }
      },

      createDiagram: async (name: string, type: DiagramType) => {
        const detail = await diagramApi.create(name, type.toUpperCase())
        const newDiagram: UMLDiagram = {
          id: detail.id,
          name: detail.name,
          content: detail.code || DIAGRAM_TEMPLATES[type],
          createdAt: new Date(detail.createdAt),
          updatedAt: new Date(detail.updatedAt),
        }
        set((state) => ({
          diagrams: [newDiagram, ...state.diagrams],
          currentDiagramId: newDiagram.id,
        }))
        return newDiagram.id
      },

      updateDiagram: (id: string, content: string) => {
        // Update local state immediately so the editor stays responsive.
        set((state) => ({
          diagrams: state.diagrams.map((d) =>
            d.id === id ? { ...d, content, updatedAt: new Date() } : d
          ),
        }))
        // Persist to backend 600 ms after the last keystroke.
        if (saveTimer) clearTimeout(saveTimer)
        saveTimer = setTimeout(() => {
          diagramApi.updateCode(id, content).catch((err) => {
            set({ error: `Failed to save: ${err instanceof Error ? err.message : String(err)}` })
          })
        }, 600)
      },

      deleteDiagram: async (id: string) => {
        await diagramApi.delete(id)
        set((state) => {
          const newDiagrams = state.diagrams.filter((d) => d.id !== id)
          const newCurrentId =
            state.currentDiagramId === id
              ? newDiagrams[0]?.id ?? null
              : state.currentDiagramId
          return { diagrams: newDiagrams, currentDiagramId: newCurrentId }
        })
      },

      renameDiagram: async (id: string, name: string) => {
        await diagramApi.rename(id, name)
        set((state) => ({
          diagrams: state.diagrams.map((d) =>
            d.id === id ? { ...d, name, updatedAt: new Date() } : d
          ),
        }))
      },

      setCurrentDiagram: async (id: string | null) => {
        set({ currentDiagramId: id })
        if (!id) return
        const existing = get().diagrams.find((d) => d.id === id)
        // If we already have content loaded, no need to fetch again.
        if (existing?.content) return
        try {
          const detail = await diagramApi.get(id)
          set((state) => ({
            diagrams: state.diagrams.map((d) =>
              d.id === id
                ? {
                    ...d,
                    content: detail.code,
                    name: detail.name,
                    updatedAt: new Date(detail.updatedAt),
                  }
                : d
            ),
          }))
        } catch {
          // Keep empty content, not fatal.
        }
      },

      updateEditorSettings: (settings: Partial<EditorSettings>) => {
        set((state) => ({
          editorSettings: { ...state.editorSettings, ...settings },
        }))
      },

      getCurrentDiagram: () => {
        const state = get()
        return state.diagrams.find((d) => d.id === state.currentDiagramId) ?? null
      },
    }),
    {
      name: 'uml-creator-storage',
      partialize: (state) => ({
        currentDiagramId: state.currentDiagramId,
        editorSettings: state.editorSettings,
        // Do not persist diagrams list – always fresh from server on load.
      }),
    }
  )
)
