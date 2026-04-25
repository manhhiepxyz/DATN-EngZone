/**
 * Centralized text formatting utility for English Zone
 */

/**
 * Strips redundant numbering from the start of question text
 * e.g. "1. My cat" -> "My cat"
 * e.g. "2) She goes" -> "She goes"
 * @param {string} text - The raw text from backend
 * @param {number|string} index - The optional index to specifically match
 * @returns {string} - Cleaned text
 */
export const cleanQuestionText = (text, index) => {
  if (!text) return ''
  
  // 1. Remove common HTML tags if any (basic cleaning)
  let cleaned = text.trim()
  
  // 2. Build regex to match leading numbers: "1. ", "1) ", or just "1 "
  // If index is provided, we try to match it specifically. Otherwise match any digits.
  const pattern = index ? `^(${index})[.\\)]\\s*` : '^(\\d+)[.\\)]\\s*'
  const regex = new RegExp(pattern, 'i')
  
  cleaned = cleaned.replace(regex, '')
  
  // 3. Capitalize first letter if it was lowercased by stripping
  if (cleaned.length > 0) {
    cleaned = cleaned.charAt(0).toUpperCase() + cleaned.slice(1)
  }
  
  return cleaned
}

/**
 * Formats a sentence with blanks for better display
 * @param {string} sentence 
 * @returns {string}
 */
export const formatBlankSentence = (sentence) => {
  if (!sentence) return ''
  return sentence.replace(/_{3,}/g, '<span class="px-4 border-b-2 border-primary mx-1"></span>')
}

/**
 * Formats a date string into a readable Vietnamese format
 * @param {string|Date} dateString 
 * @returns {string}
 */
export const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  if (isNaN(date.getTime())) return 'N/A'
  
  return new Intl.DateTimeFormat('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}
