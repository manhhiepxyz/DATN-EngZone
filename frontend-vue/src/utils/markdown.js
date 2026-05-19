import { marked } from 'marked'
import DOMPurify from 'dompurify'

marked.setOptions({
  gfm: true,
  breaks: true,
})

const ALLOWED_TAGS = [
  'h1', 'h2', 'h3', 'h4', 'p', 'br', 'hr',
  'ul', 'ol', 'li',
  'strong', 'em', 'code', 'pre', 'blockquote',
  'table', 'thead', 'tbody', 'tr', 'th', 'td',
  'a', 'span',
]

const ALLOWED_ATTR = ['href', 'target', 'rel', 'class']

/**
 * Chuyển Markdown từ AI sang HTML an toàn cho chat.
 */
export function renderMarkdownToHtml(content) {
  if (!content) return ''

  let normalized = content
    .replace(/\$\s*\\rightarrow\s*\$/g, '→')
    .replace(/\$\s*→\s*\$/g, '→')
    .replace(/\$([^$]+)\$/g, '$1')
    .replace(/\*Ví dụ trong bài:\*/gi, 'Trong bài:')
    .replace(/\*Ví dụ thêm:\*/gi, 'Thêm:')
    .replace(/\*([^*\n]+):\*/g, '$1:')

  let rawHtml
  try {
    rawHtml = marked.parse(normalized)
  } catch {
    return DOMPurify.sanitize(
      normalized.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/\n/g, '<br>'),
      { ALLOWED_TAGS: ['br'], ALLOWED_ATTR: [] }
    )
  }

  if (typeof rawHtml !== 'string') {
    rawHtml = String(rawHtml ?? '')
  }

  return DOMPurify.sanitize(rawHtml, {
    ALLOWED_TAGS,
    ALLOWED_ATTR,
  })
}
