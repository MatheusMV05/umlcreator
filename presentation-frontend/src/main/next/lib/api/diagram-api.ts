const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL ?? 'http://localhost:8080'

export interface DiagramSummary {
  id: string
  name: string
  type: string
  updatedAt: string
}

export interface DiagramDetail {
  id: string
  name: string
  code: string
  type: string
  createdAt: string
  updatedAt: string
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (!res.ok) {
    const body = await res.text()
    throw new Error(body || `HTTP ${res.status}`)
  }
  if (res.status === 204) return undefined as T
  return res.json()
}

export const diagramApi = {
  list(): Promise<DiagramSummary[]> {
    return fetch(`${API_BASE}/api/diagrams`).then((r) => handleResponse(r))
  },

  get(id: string): Promise<DiagramDetail> {
    return fetch(`${API_BASE}/api/diagrams/${id}`).then((r) => handleResponse(r))
  },

  create(name: string, type: string): Promise<DiagramDetail> {
    return fetch(`${API_BASE}/api/diagrams`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, type }),
    }).then((r) => handleResponse(r))
  },

  updateCode(id: string, code: string): Promise<void> {
    return fetch(`${API_BASE}/api/diagrams/${id}/code`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ code }),
    }).then((r) => handleResponse(r))
  },

  rename(id: string, name: string): Promise<void> {
    return fetch(`${API_BASE}/api/diagrams/${id}/name`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name }),
    }).then((r) => handleResponse(r))
  },

  delete(id: string): Promise<void> {
    return fetch(`${API_BASE}/api/diagrams/${id}`, {
      method: 'DELETE',
    }).then((r) => handleResponse(r))
  },

  exportUrl(id: string, format: 'PNG' | 'SVG'): string {
    return `${API_BASE}/api/diagrams/${id}/export?format=${format}`
  },

  async preview(code: string): Promise<string> {
    const res = await fetch(`${API_BASE}/api/diagrams/preview`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ code }),
    })
    if (!res.ok) throw new Error(`Preview failed: HTTP ${res.status}`)
    const blob = await res.blob()
    return URL.createObjectURL(blob)
  },
}
