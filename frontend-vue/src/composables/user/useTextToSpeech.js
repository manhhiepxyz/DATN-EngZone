import { ref, onUnmounted } from 'vue'

export function useTextToSpeech() {
  const isSpeaking = ref(false)
  const isSupported = ref(typeof window !== 'undefined' && 'speechSynthesis' in window)
  let currentUtterance = null

  if (isSupported.value && window.speechSynthesis.getVoices().length === 0) {
    window.speechSynthesis.getVoices()
  }

  function speak(text, options = {}) {
    if (!isSupported.value || !text) return

    window.speechSynthesis.cancel()

    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = options.lang || 'en-US'
    utterance.rate = options.rate ?? 0.9
    utterance.pitch = options.pitch ?? 1

    const voices = window.speechSynthesis.getVoices()
    const preferred = voices.find(v => v.lang.startsWith('en') && v.name.includes('Google'))
      || voices.find(v => v.lang.startsWith('en-US'))
      || voices.find(v => v.lang.startsWith('en'))
    if (preferred) utterance.voice = preferred

    utterance.onstart = () => { isSpeaking.value = true }
    utterance.onend = () => { isSpeaking.value = false }
    utterance.onerror = () => { isSpeaking.value = false }

    currentUtterance = utterance
    window.speechSynthesis.speak(utterance)
  }

  function stop() {
    window.speechSynthesis.cancel()
    isSpeaking.value = false
    currentUtterance = null
  }

  onUnmounted(() => stop())

  return { speak, stop, isSpeaking, isSupported }
}
