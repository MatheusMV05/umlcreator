'use client'

import { useEffect, useState, useCallback } from 'react'
import { useUMLStore } from '@/lib/stores/uml-store'
import { getPlantUMLUrl } from '@/lib/utils/plantuml-encoder'
import { diagramApi } from '@/lib/api/diagram-api'
import { Skeleton } from '@/components/ui/skeleton'
import { AlertCircle, ZoomIn, ZoomOut, RotateCcw, Download } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { cn } from '@/lib/utils'

export function UMLPreview() {
  const { getCurrentDiagram } = useUMLStore()
  const diagram = getCurrentDiagram()
  const [imageUrl, setImageUrl] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [zoom, setZoom] = useState(100)

  useEffect(() => {
    if (!diagram?.content) {
      setImageUrl(null)
      return
    }

    const debounceTimer = setTimeout(() => {
      setLoading(true)
      setError(null)
      try {
        const url = getPlantUMLUrl(diagram.content, 'svg')
        setImageUrl(url)
        setLoading(false)
      } catch (err) {
        setError('Failed to generate diagram')
        setLoading(false)
      }
    }, 500)

    return () => clearTimeout(debounceTimer)
  }, [diagram?.content])

  const handleZoomIn = useCallback(() => {
    setZoom((prev) => Math.min(prev + 25, 200))
  }, [])

  const handleZoomOut = useCallback(() => {
    setZoom((prev) => Math.max(prev - 25, 25))
  }, [])

  const handleResetZoom = useCallback(() => {
    setZoom(100)
  }, [])

  const handleDownload = useCallback(async () => {
    if (!diagram) return

    try {
      const exportUrl = diagramApi.exportUrl(diagram.id, 'PNG')
      const response = await fetch(exportUrl)
      if (!response.ok) throw new Error(`HTTP ${response.status}`)
      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `${diagram.name || 'diagram'}.png`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } catch (err) {
      setError('Failed to download diagram')
    }
  }, [diagram])

  if (!diagram) {
    return (
      <div className="flex h-full items-center justify-center text-muted-foreground">
        <p>No diagram selected</p>
      </div>
    )
  }

  return (
    <div className="flex h-full flex-col">
      <div className="flex items-center justify-between border-b border-border bg-muted/30 px-4 py-2">
        <span className="text-sm font-medium text-foreground">Preview</span>
        <div className="flex items-center gap-1">
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={handleZoomOut}
            disabled={zoom <= 25}
          >
            <ZoomOut className="h-4 w-4" />
          </Button>
          <span className="min-w-[3rem] text-center text-xs text-muted-foreground">
            {zoom}%
          </span>
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={handleZoomIn}
            disabled={zoom >= 200}
          >
            <ZoomIn className="h-4 w-4" />
          </Button>
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={handleResetZoom}
          >
            <RotateCcw className="h-4 w-4" />
          </Button>
          <div className="mx-2 h-4 w-px bg-border" />
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={handleDownload}
          >
            <Download className="h-4 w-4" />
          </Button>
        </div>
      </div>

      <div className="flex-1 overflow-auto bg-background p-4">
        {loading && (
          <div className="flex h-full items-center justify-center">
            <Skeleton className="h-64 w-64" />
          </div>
        )}

        {error && (
          <div className="flex h-full flex-col items-center justify-center gap-2 text-destructive">
            <AlertCircle className="h-8 w-8" />
            <p className="text-sm">{error}</p>
          </div>
        )}

        {!loading && !error && imageUrl && (
          <div className="flex min-h-full items-center justify-center">
            <img
              src={imageUrl}
              alt="UML Diagram"
              className={cn(
                'max-w-full transition-transform duration-200',
                'rounded-lg border border-border bg-card shadow-sm'
              )}
              style={{ transform: `scale(${zoom / 100})`, transformOrigin: 'center' }}
              onError={() => setError('Failed to load diagram. Check your PlantUML syntax.')}
            />
          </div>
        )}

        {!loading && !error && !imageUrl && (
          <div className="flex h-full items-center justify-center text-muted-foreground">
            <p>Start typing to see your diagram</p>
          </div>
        )}
      </div>
    </div>
  )
}
