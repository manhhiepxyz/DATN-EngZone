import { ref, onUnmounted } from 'vue'

function formatChatError(raw) {
  if (!raw) return 'Không thể nhận phản hồi từ AI. Vui lòng thử lại.'
  const lower = raw.toLowerCase()
  if (lower.includes('503') || lower.includes('unavailable') || lower.includes('high demand')) {
    return 'Dịch vụ AI đang quá tải. Vui lòng đợi vài giây rồi gửi lại câu hỏi.'
  }
  if (lower.includes('429') || lower.includes('rate limit')) {
    return 'Đã vượt giới hạn gọi AI. Vui lòng thử lại sau.'
  }
  if (raw.length < 200 && !raw.includes('{')) return raw
  return 'Không thể nhận phản hồi từ AI. Vui lòng thử lại.'
}

export function useAIChat() {
  const messages = ref([])
  const isStreaming = ref(false)
  const error = ref(null)

  let abortController = null

  onUnmounted(() => {
    stopStreaming()
  })

  async function sendMessage(text, lessonId, moduleType) {
    if (isStreaming.value || !text.trim()) return

    error.value = null
    isStreaming.value = true

    const userMsg = { role: 'user', content: text.trim() }
    messages.value.push(userMsg)

    const assistantIndex = messages.value.length
    messages.value.push({ role: 'assistant', content: '' })

    abortController = new AbortController()

    try {
      const token = localStorage.getItem('userToken')
      const response = await fetch('/api/user/ai/chat', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
        body: JSON.stringify({
          message: userMsg.content,
          lessonId,
          moduleType,
        }),
        signal: abortController.signal,
      })

      if (!response.ok) {
        const errText = await response.text().catch(() => 'Unknown error')
        throw new Error(`Lỗi máy chủ (${response.status}): ${errText}`)
      }

      const reader = response.body.getReader()
      const decoder = new TextDecoder()
      let buffer = ''

      while (true) {
        const { done, value } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const parts = buffer.split('\n\n')
        buffer = parts.pop() || ''

        for (const part of parts) {
          const lines = part.split('\n')
          let eventType = ''
          let dataLines = []

          for (const line of lines) {
            if (line.startsWith('event:')) {
              eventType = line.slice(6).trim()
            } else if (line.startsWith('data:')) {
              dataLines.push(line.slice(5))
            }
          }

          if (eventType === 'chunk') {
            messages.value[assistantIndex].content += dataLines.join('\n')
            messages.value = [...messages.value]
          } else if (eventType === 'done') {
            break
          } else if (eventType === 'error') {
            const errMsg = formatChatError(dataLines.join('\n'))
            error.value = errMsg
            messages.value[assistantIndex].content = `❌ ${errMsg}`
            messages.value = [...messages.value]
          }
        }
      }
    } catch (err) {
      if (err.name !== 'AbortError') {
        error.value = formatChatError(err.message)
        const last = messages.value.length - 1
        if (messages.value[last]?.role === 'assistant' && !messages.value[last].content) {
          messages.value[last].content = `❌ ${error.value}`
        } else {
          messages.value.push({ role: 'assistant', content: `❌ ${error.value}` })
        }
        messages.value = [...messages.value]
      }
    } finally {
      isStreaming.value = false
      abortController = null
    }
  }

  function stopStreaming() {
    if (abortController) {
      abortController.abort()
      abortController = null
    }
    isStreaming.value = false
  }

  function clearMessages() {
    stopStreaming()
    messages.value = []
    error.value = null
  }

  return {
    messages,
    isStreaming,
    error,
    sendMessage,
    stopStreaming,
    clearMessages,
  }
}
