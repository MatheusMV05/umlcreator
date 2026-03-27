'use client'

import { useEffect, useRef, useState, useCallback } from 'react'
import { useUMLStore } from '@/lib/stores/uml-store'
import { diagramApi } from '@/lib/api/diagram-api'
import { Skeleton } from '@/components/ui/skeleton'
import { AlertCircle, ZoomIn, ZoomOut, Maximize2, Download } from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu'

export function UMLPreview() {
  const { getCurrentDiagram } = useUMLStore()
  const diagram = getCurrentDiagram()

  const [imageUrl, setImageUrl] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [zoom, setZoom] = useState(1)
  const [pan, setPan] = useState({ x: 0, y: 0 })
  const [isDragging, setIsDragging] = useState(false)

  const containerRef = useRef<HTMLDivElement>(null)
  const imgRef = useRef<HTMLImageElement>(null)
  const prevBlobUrl = useRef<string | null>(null)
  const dragOrigin = useRef({ mouseX: 0, mouseY: 0, panX: 0, panY: 0 })
  // Fit to screen on first load of each diagram, keep view on re-renders (typing)
  const shouldFitRef = useRef(true)

  // Reset fit flag when the selected diagram changes
  useEffect(() => {
    shouldFitRef.current = true
  }, [diagram?.id])

  // Fetch SVG from backend with 600ms debounce
  useEffect(() => {
    if (!diagram?.content) {
      setImageUrl(null)
      return
    }

    const timer = setTimeout(async () => {
      setLoading(true)
      setError(null)
      try {
        const blobUrl = await diagramApi.preview(diagram.content)
        if (prevBlobUrl.current) URL.revokeObjectURL(prevBlobUrl.current)
        prevBlobUrl.current = blobUrl
        setImageUrl(blobUrl)
      } catch {
        setError('Failed to render diagram. Check your PlantUML syntax.')
      } finally {
        setLoading(false)
      }
    }, 600)

    return () => clearTimeout(timer)
  }, [diagram?.content])

  // Revoke blob URL on unmount
  useEffect(() => {
    return () => {
      if (prevBlobUrl.current) URL.revokeObjectURL(prevBlobUrl.current)
    }
  }, [])

  // Non-passive wheel listener (passive: false required to call preventDefault)
  useEffect(() => {
    const container = containerRef.current
    if (!container) return

    const onWheel = (e: WheelEvent) => {
      e.preventDefault()
      setZoom((z) => Math.min(Math.max(z * (e.deltaY < 0 ? 1.1 : 0.9), 0.05), 20))
    }

    container.addEventListener('wheel', onWheel, { passive: false })
    return () => container.removeEventListener('wheel', onWheel)
  }, [])

  // Document-level drag listeners (keeps drag working when mouse leaves container)
  useEffect(() => {
    if (!isDragging) return

    const onMove = (e: MouseEvent) => {
      setPan({
        x: dragOrigin.current.panX + (e.clientX - dragOrigin.current.mouseX),
        y: dragOrigin.current.panY + (e.clientY - dragOrigin.current.mouseY),
      })
    }
    const onUp = () => setIsDragging(false)

    document.addEventListener('mousemove', onMove)
    document.addEventListener('mouseup', onUp)
    return () => {
      document.removeEventListener('mousemove', onMove)
      document.removeEventListener('mouseup', onUp)
    }
  }, [isDragging])

  const handleMouseDown = useCallback(
    (e: React.MouseEvent) => {
      if (e.button !== 0 || !imageUrl) return
      e.preventDefault()
      dragOrigin.current = { mouseX: e.clientX, mouseY: e.clientY, panX: pan.x, panY: pan.y }
      setIsDragging(true)
    },
    [pan, imageUrl]
  )

  const fitToContainer = useCallback(() => {
    const container = containerRef.current
    const img = imgRef.current
    if (!container || !img || !img.naturalWidth || !img.naturalHeight) return
    const { width: cw, height: ch } = container.getBoundingClientRect()
    const fitZoom = Math.min((cw - 48) / img.naturalWidth, (ch - 48) / img.naturalHeight)
    setZoom(Math.min(fitZoom, 1))
    setPan({ x: 0, y: 0 })
  }, [])

  const handleImageLoad = useCallback(() => {
    if (shouldFitRef.current) {
      fitToContainer()
      shouldFitRef.current = false
    }
  }, [fitToContainer])

  const handleZoomIn = useCallback(() => setZoom((z) => Math.min(z * 1.25, 20)), [])
  const handleZoomOut = useCallback(() => setZoom((z) => Math.max(z / 1.25, 0.05)), [])

  const handleDownload = useCallback(
    async (format: 'SVG' | 'PNG') => {
      if (!diagram) return
      try {
        const res = await fetch(diagramApi.exportUrl(diagram.id, format))
        if (!res.ok) {
          setError(`Failed to download diagram as ${format}`)
          return
        }
        const blob = await res.blob()
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `${diagram.name || 'diagram'}.${format.toLowerCase()}`
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)
      } catch {
        setError(`Failed to download diagram as ${format}`)
      }
    },
    [diagram]
  )

  if (!diagram) {
    return (
      <div className="flex h-full items-center justify-center text-muted-foreground">
        <p>No diagram selected</p>
      </div>
    )
  }

  return (
    <div className="flex h-full flex-col">
      {/* Toolbar */}
      <div className="flex items-center justify-between border-b border-border bg-muted/30 px-4 py-2">
        <span className="text-sm font-medium text-foreground">Preview</span>
        <div className="flex items-center gap-1">
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleZoomOut}>
            <ZoomOut className="h-4 w-4" />
          </Button>
          <span className="min-w-14 text-center text-xs text-muted-foreground">
            {Math.round(zoom * 100)}%
          </span>
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={handleZoomIn}>
            <ZoomIn className="h-4 w-4" />
          </Button>
          <Button variant="ghost" size="icon" className="h-8 w-8" onClick={fitToContainer} title="Fit to screen">
            <Maximize2 className="h-4 w-4" />
          </Button>
          <div className="mx-2 h-4 w-px bg-border" />
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8" title="Download">
                <Download className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => handleDownload('PNG')}>Download PNG</DropdownMenuItem>
              <DropdownMenuItem onClick={() => handleDownload('SVG')}>Download SVG</DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Canvas */}
      <div
        ref={containerRef}
        className="relative flex-1 select-none overflow-hidden bg-background"
        style={{ cursor: isDragging ? 'grabbing' : imageUrl ? 'grab' : 'default' }}
        onMouseDown={handleMouseDown}
      >
        {loading && (
          <div className="absolute inset-0 flex items-center justify-center">
            <Skeleton className="h-64 w-64" />
          </div>
        )}

        {!loading && error && (
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 text-destructive">
            <AlertCircle className="h-8 w-8" />
            <p className="text-sm">{error}</p>
          </div>
        )}

        {!loading && !error && imageUrl && (
          <div className="absolute inset-0 flex items-center justify-center">
            <img
              ref={imgRef}
              src={imageUrl}
              alt="UML Diagram"
              onLoad={handleImageLoad}
              draggable={false}
              style={{
                transform: `translate(${pan.x}px, ${pan.y}px) scale(${zoom})`,
                transformOrigin: 'center center',
                maxWidth: 'none',
                userSelect: 'none',
                // Smooth transition for button zoom only; disable during drag/scroll for responsiveness
                transition: isDragging ? 'none' : 'transform 0.08s ease-out',
              }}
            />
          </div>
        )}

        {!loading && !error && !imageUrl && (
          <div className="absolute inset-0 flex items-center justify-center text-muted-foreground">
            <p>Start typing to see your diagram</p>
          </div>
        )}
      </div>
    </div>
  )
}
