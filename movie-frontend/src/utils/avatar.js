export function normalizeAvatarSrc(url) {
  const raw = url == null ? '' : String(url).trim()
  if (!raw) return ''
  if (raw.startsWith('data:') || raw.startsWith('blob:')) return raw
  if (raw.startsWith('http://') || raw.startsWith('https://')) return raw
  if (raw.startsWith('/api/uploads/')) return raw
  if (raw.startsWith('/uploads/')) return `/api${raw}`
  if (raw.startsWith('uploads/')) return `/api/${raw}`
  if (raw.startsWith('/')) return raw
  return raw
}
