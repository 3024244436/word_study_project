import { reactive } from 'vue'

const KEY = 'vocab-theme'

export const themes = [
  { key: 'light', name: 'Light', icon: '☀️' },
  { key: 'dark', name: 'Dark', icon: '🌙' }
]

function initialKey() {
  const saved = localStorage.getItem(KEY)
  return saved === 'dark' || saved === 'light' ? saved : 'light'
}

export const themeState = reactive({ key: initialKey() })

function apply() {
  document.documentElement.setAttribute('data-theme', themeState.key)
}

export function initTheme() { apply() }

export function setTheme(key) {
  themeState.key = key
  localStorage.setItem(KEY, key)
  apply()
}

export function cycleTheme() {
  const i = themes.findIndex(t => t.key === themeState.key)
  setTheme(themes[(i + 1) % themes.length].key)
}
