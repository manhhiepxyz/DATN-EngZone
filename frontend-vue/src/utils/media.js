/**
 * Robustly resolves media URLs (audio, images, avatars)
 * Handles:
 * 1. Relative paths (/media/...) -> Prepends backend base URL
 * 2. Absolute URLs from OUR system -> Extracts relative part and re-prepends current backend URL (fixes host/port changes)
 * 3. External URLs -> Returns as is
 */
export function resolveMediaUrl(url) {
  if (!url) return ''

  const trimmedUrl = url.trim()
  let path = trimmedUrl

  // 1. If it's an absolute URL from OUR system (containing /media/), 
  // extract the relative part to make it portable across different environments/ports
  if (trimmedUrl.startsWith('http') && trimmedUrl.includes('/media/')) {
    path = trimmedUrl.substring(trimmedUrl.indexOf('/media/'))
  }

  // 2. If it's a relative path (doesn't start with http), prepend current backend base URL
  if (!path.startsWith('http')) {
    const backendBaseUrl = import.meta.env.VITE_API_BASE_URL || ''
    const cleanPath = path.startsWith('/') ? path : `/${path}`
    return `${backendBaseUrl}${cleanPath}`
  }

  // 3. Otherwise return as is (external URL like Dicebear or CDN)
  return trimmedUrl
}
