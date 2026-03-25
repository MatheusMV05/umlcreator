import pako from 'pako'

function encode64(data: Uint8Array): string {
  let result = ''
  const encode6bit = (b: number): string => {
    if (b < 10) return String.fromCharCode(48 + b)
    b -= 10
    if (b < 26) return String.fromCharCode(65 + b)
    b -= 26
    if (b < 26) return String.fromCharCode(97 + b)
    b -= 26
    if (b === 0) return '-'
    if (b === 1) return '_'
    return '?'
  }

  for (let i = 0; i < data.length; i += 3) {
    if (i + 2 === data.length) {
      result += encode6bit((data[i] >> 2) & 0x3f)
      result += encode6bit(((data[i] & 0x3) << 4) | ((data[i + 1] >> 4) & 0xf))
      result += encode6bit((data[i + 1] & 0xf) << 2)
    } else if (i + 1 === data.length) {
      result += encode6bit((data[i] >> 2) & 0x3f)
      result += encode6bit((data[i] & 0x3) << 4)
    } else {
      result += encode6bit((data[i] >> 2) & 0x3f)
      result += encode6bit(((data[i] & 0x3) << 4) | ((data[i + 1] >> 4) & 0xf))
      result += encode6bit(((data[i + 1] & 0xf) << 2) | ((data[i + 2] >> 6) & 0x3))
      result += encode6bit(data[i + 2] & 0x3f)
    }
  }
  return result
}

export function encodePlantUML(uml: string): string {
  const encoder = new TextEncoder()
  const data = encoder.encode(uml)
  const compressed = pako.deflate(data, { level: 9 })
  return encode64(compressed)
}

export function getPlantUMLUrl(uml: string, format: 'svg' | 'png' = 'svg'): string {
  const encoded = encodePlantUML(uml)
  return `https://www.plantuml.com/plantuml/${format}/~1${encoded}`
}
