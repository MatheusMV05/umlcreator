'use client'

import { useEffect, useRef, useState, useCallback } from 'react'
import { useUMLStore } from '@/lib/stores/uml-store'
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
  const prevBlobUrl = useRef<string | null>(null)

  useEffect(() => {
    if (!diagram?.content) {
      setImageUrl(null)
      return
    }

    const debounceTimer = setTimeout(async () => {
      setLoading(true)
      setError(null)
      try {
        const blobUrl = await diagramApi.preview(diagram.content)
        // Revoke previous blob URL to avoid memory leaks
        if (prevBlobUrl.current) URL.revokeObjectURL(prevBlobUrl.current)
        prevBlobUrl.current = blobUrl
        setImageUrl(blobUrl)
      } catch (err) {
        setError('Failed to render diagram. Check your PlantUML syntax.')
      } finally {
        setLoading(false)
      }
    }, 600)

    return () => clearTimeout(debounceTimer)
  }, [diagram?.content])

  // Revoke blob URL on unmount
  useEffect(() => {
    return () => {
      if (prevBlobUrl.current) URL.revokeObjectURL(prevBlobUrl.current)
    }
  }, [])

  const handleZoomIn = useCallback(() => setZoom((z) => Math.min(z + 25, 200)), [])
  const handleZoomOut = useCallback(() => setZoom((z) => Math.max(z - 25, 25)), [])
  const handleResetZoom = useCallback(() => setZoom(100), [])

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
    } catch {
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
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleZoomOut} disabled={zoom <= 25}>
            <ZoomOut className="h-4 w-4" />
          </Button>
          <span className="min-w-[3rem] text-center text-xs text-muted-foreground">{zoom}%</span>
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleZoomIn} disabled={zoom >= 200}>
            <ZoomIn className="h-4 w-4" />
          </Button>
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleResetZoom}>
            <RotateCcw className="h-4 w-4" />
          </Button>
          <div className="mx-2 h-4 w-px bg-border" />
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleDownload}>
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

        {!loading && error && (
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
              className={cn('max-w-full transition-transform duration-200', 'rounded-lg border border-border bg-card shadow-sm')}
              style={{ transform: `scale(${zoom / 100})`, transformOrigin: 'center' }}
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
